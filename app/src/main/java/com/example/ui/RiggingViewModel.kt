package com.example.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.storage.local.EquipmentEntity
import com.example.storage.local.EquipmentWithDetails
import com.example.storage.local.InspectionWithDetails
import com.example.storage.media.MediaAndDriveHelper
import com.example.storage.repository.RiggingRepository
import com.example.domain.CheckItemStatus
import com.example.domain.ChecklistItemDraft
import com.example.domain.ChecklistTemplates
import com.example.domain.DamagePhotoDraft
import com.example.domain.DamageSeverity
import com.example.domain.InspectionStatus
import com.example.domain.MaterialType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class DashboardSummary(
    val totalEquipment: Int = 0,
    val approvedCount: Int = 0,
    val attentionCount: Int = 0,
    val rejectedCount: Int = 0,
    val pendingCount: Int = 0,
    val totalInspections: Int = 0,
    val driveSyncedCerts: Int = 0,
    val countsByType: Map<MaterialType, Int> = emptyMap()
)

data class InspectionWizardState(
    val selectedEquipment: EquipmentEntity? = null,
    val previewMaterialType: MaterialType = MaterialType.CINTA_PLANA,
    val checklistItems: List<ChecklistItemDraft> = ChecklistTemplates.getTemplateFor(MaterialType.CINTA_PLANA)
        .map { ChecklistItemDraft(template = it) },
    val damagePhotos: List<DamagePhotoDraft> = emptyList(),
    val inspectorName: String = "",
    val location: String = "",
    val generalNotes: String = "",
    val nextIntervalDays: Int = MaterialType.CINTA_PLANA.defaultInspectionDays,
    val manualVerdictOverride: InspectionStatus? = null,
    val isSaving: Boolean = false,
    val validationError: String? = null
) {
    val answeredCount: Int
        get() = checklistItems.count { it.status != null }

    val totalCount: Int
        get() = checklistItems.size

    val criticalFailuresCount: Int
        get() = checklistItems.count {
            it.status == CheckItemStatus.NAO_CONFORME && it.template.isCritical
        }

    val nonCriticalFailuresCount: Int
        get() = checklistItems.count {
            it.status == CheckItemStatus.NAO_CONFORME && !it.template.isCritical
        }

    val computedVerdict: InspectionStatus
        get() = when {
            criticalFailuresCount > 0 -> InspectionStatus.REPROVADO
            nonCriticalFailuresCount > 0 -> InspectionStatus.ATENCAO
            answeredCount == totalCount && totalCount > 0 -> InspectionStatus.APROVADO
            else -> InspectionStatus.PENDENTE
        }

    val effectiveVerdict: InspectionStatus
        get() = when {
            criticalFailuresCount > 0 -> InspectionStatus.REPROVADO
            manualVerdictOverride != null && manualVerdictOverride != InspectionStatus.PENDENTE -> manualVerdictOverride
            computedVerdict != InspectionStatus.PENDENTE -> computedVerdict
            else -> InspectionStatus.APROVADO
        }
}

class RiggingViewModel(
    private val repository: RiggingRepository,
    val mediaHelper: MediaAndDriveHelper
) : ViewModel() {

    val allEquipment: StateFlow<List<EquipmentEntity>> = repository.allEquipment
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allInspections: StateFlow<List<InspectionWithDetails>> = repository.allInspections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val dashboardSummary: StateFlow<DashboardSummary> = combine(
        allEquipment,
        allInspections
    ) { equipment, inspections ->
        val countsByType = MaterialType.entries.associateWith { type ->
            equipment.count { it.materialType == type.name }
        }
        DashboardSummary(
            totalEquipment = equipment.size,
            approvedCount = equipment.count { it.status == InspectionStatus.APROVADO.name },
            attentionCount = equipment.count { it.status == InspectionStatus.ATENCAO.name },
            rejectedCount = equipment.count { it.status == InspectionStatus.REPROVADO.name },
            pendingCount = equipment.count { it.status == InspectionStatus.PENDENTE.name },
            totalInspections = inspections.size,
            driveSyncedCerts = equipment.count { it.certificateDriveSynced },
            countsByType = countsByType
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DashboardSummary())

    private val _wizardState = MutableStateFlow(InspectionWizardState())
    val wizardState: StateFlow<InspectionWizardState> = _wizardState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun observeEquipmentDetails(equipmentId: Long): Flow<EquipmentWithDetails?> =
        repository.observeEquipmentDetails(equipmentId)

    fun observeInspectionDetails(inspectionId: Long): Flow<InspectionWithDetails?> =
        repository.observeInspectionDetails(inspectionId)

    fun observeInspectionsForEquipment(equipmentId: Long): Flow<List<InspectionWithDetails>> =
        repository.observeInspectionsForEquipment(equipmentId)

    fun suggestNextTagCode(type: MaterialType): String {
        val count = allEquipment.value.count { it.materialType == type.name } + 1
        return "${type.tagPrefix}-${count.toString().padStart(3, '0')}"
    }

    fun createEquipment(
        tagCode: String,
        serialNumber: String,
        name: String,
        materialType: MaterialType,
        capacityLabel: String,
        manufacturer: String,
        location: String,
        certificateNumber: String,
        autoSelectInWizard: Boolean = false,
        onCreated: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.createEquipment(
                tagCode = tagCode,
                serialNumber = serialNumber,
                name = name,
                materialType = materialType,
                capacityLabel = capacityLabel,
                manufacturer = manufacturer,
                location = location,
                certificateNumber = certificateNumber
            )
            result.onSuccess { id ->
                if (autoSelectInWizard) {
                    repository.getEquipmentById(id)?.let { created ->
                        startInspectionForEquipment(created)
                    }
                }
                _snackbarMessage.value = "Material ${tagCode.trim().uppercase()} cadastrado com sucesso."
                onCreated(id)
            }.onFailure { err ->
                _snackbarMessage.value = err.message ?: "Erro ao cadastrar material."
            }
        }
    }

    fun deleteEquipment(equipmentId: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteEquipment(equipmentId)
                .onSuccess {
                    _snackbarMessage.value = "Material removido do inventário."
                    onDeleted()
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Falha ao remover material."
                }
        }
    }

    fun startInspectionForEquipment(equipment: EquipmentEntity) {
        val type = MaterialType.fromName(equipment.materialType)
        val template = ChecklistTemplates.getTemplateFor(type)
        _wizardState.value = InspectionWizardState(
            selectedEquipment = equipment,
            previewMaterialType = type,
            checklistItems = template.map { ChecklistItemDraft(template = it) },
            damagePhotos = emptyList(),
            inspectorName = _wizardState.value.inspectorName,
            location = equipment.location.ifBlank { _wizardState.value.location },
            nextIntervalDays = type.defaultInspectionDays
        )
    }

    fun selectPreviewMaterialType(type: MaterialType) {
        val template = ChecklistTemplates.getTemplateFor(type)
        _wizardState.update { state ->
            val keepEquipment = state.selectedEquipment?.takeIf { it.materialType == type.name }
            state.copy(
                selectedEquipment = keepEquipment,
                previewMaterialType = type,
                checklistItems = template.map { ChecklistItemDraft(template = it) },
                damagePhotos = emptyList(),
                nextIntervalDays = type.defaultInspectionDays,
                manualVerdictOverride = null,
                validationError = null
            )
        }
    }

    fun updateCheckItemStatus(templateId: String, status: CheckItemStatus) {
        _wizardState.update { state ->
            state.copy(
                checklistItems = state.checklistItems.map { item ->
                    if (item.template.id == templateId) item.copy(status = status) else item
                },
                validationError = null
            )
        }
    }

    fun updateCheckItemMeasurement(templateId: String, value: String) {
        _wizardState.update { state ->
            state.copy(
                checklistItems = state.checklistItems.map { item ->
                    if (item.template.id == templateId) item.copy(measuredValue = value) else item
                }
            )
        }
    }

    fun updateCheckItemObservation(templateId: String, observation: String) {
        _wizardState.update { state ->
            state.copy(
                checklistItems = state.checklistItems.map { item ->
                    if (item.template.id == templateId) item.copy(observation = observation) else item
                }
            )
        }
    }

    fun markAllRemainingConforming() {
        _wizardState.update { state ->
            state.copy(
                checklistItems = state.checklistItems.map { item ->
                    if (item.status == null) item.copy(status = CheckItemStatus.CONFORME) else item
                },
                validationError = null
            )
        }
    }

    fun updateInspectorName(name: String) {
        _wizardState.update { it.copy(inspectorName = name, validationError = null) }
    }

    fun updateInspectionLocation(location: String) {
        _wizardState.update { it.copy(location = location) }
    }

    fun updateGeneralNotes(notes: String) {
        _wizardState.update { it.copy(generalNotes = notes) }
    }

    fun updateNextIntervalDays(days: Int) {
        _wizardState.update { it.copy(nextIntervalDays = days) }
    }

    fun updateManualVerdict(status: InspectionStatus) {
        _wizardState.update { it.copy(manualVerdictOverride = status) }
    }

    fun addDamagePhotoFromUri(
        sourceUri: Uri,
        checkItemId: String?,
        checkItemLabel: String,
        caption: String,
        severity: DamageSeverity
    ) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                mediaHelper.copyPickedPhotoToInternal(sourceUri)
            }
            if (savedPath != null) {
                appendDamagePhoto(savedPath, checkItemId, checkItemLabel, caption, severity)
            } else {
                _snackbarMessage.value = "Não foi possível salvar a foto selecionada."
            }
        }
    }

    fun addDamagePhotoFromCameraFile(
        tempFile: File,
        checkItemId: String?,
        checkItemLabel: String,
        caption: String,
        severity: DamageSeverity
    ) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                mediaHelper.persistCapturedPhoto(tempFile)
            }
            if (savedPath != null) {
                appendDamagePhoto(savedPath, checkItemId, checkItemLabel, caption, severity)
            } else {
                _snackbarMessage.value = "Não foi possível salvar a foto capturada."
            }
        }
    }

    private fun appendDamagePhoto(
        savedPath: String,
        checkItemId: String?,
        checkItemLabel: String,
        caption: String,
        severity: DamageSeverity
    ) {
        _wizardState.update { state ->
            state.copy(
                damagePhotos = state.damagePhotos + DamagePhotoDraft(
                    tempId = UUID.randomUUID().toString(),
                    checkItemId = checkItemId,
                    checkItemLabel = checkItemLabel,
                    photoUri = savedPath,
                    caption = caption,
                    severity = severity
                )
            )
        }
        _snackbarMessage.value = "Foto de dano anexada ao checklist."
    }

    fun removeDamagePhoto(tempId: String) {
        _wizardState.update { state ->
            state.copy(damagePhotos = state.damagePhotos.filterNot { it.tempId == tempId })
        }
    }

    fun addDamagePhotoToSavedInspectionFromCameraFile(
        inspectionId: Long,
        equipmentId: Long,
        tempFile: File,
        checkItemId: String?,
        checkItemLabel: String,
        caption: String,
        severity: DamageSeverity
    ) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                mediaHelper.persistCapturedPhoto(tempFile)
            }
            if (savedPath == null) {
                _snackbarMessage.value = "Não foi possível salvar a foto capturada."
                return@launch
            }
            repository.addDamagePhotoToInspection(
                inspectionId = inspectionId,
                equipmentId = equipmentId,
                checkItemId = checkItemId,
                checkItemLabel = checkItemLabel,
                photoPath = savedPath,
                caption = caption,
                severity = severity
            ).onSuccess {
                _snackbarMessage.value = "Foto de dano salva e vinculada à inspeção."
            }.onFailure { err ->
                _snackbarMessage.value = err.message ?: "Erro ao vincular foto de dano."
            }
        }
    }

    fun addDamagePhotoToSavedInspectionFromUri(
        inspectionId: Long,
        equipmentId: Long,
        sourceUri: Uri,
        checkItemId: String?,
        checkItemLabel: String,
        caption: String,
        severity: DamageSeverity
    ) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                mediaHelper.copyPickedPhotoToInternal(sourceUri)
            }
            if (savedPath == null) {
                _snackbarMessage.value = "Não foi possível salvar a foto selecionada."
                return@launch
            }
            repository.addDamagePhotoToInspection(
                inspectionId = inspectionId,
                equipmentId = equipmentId,
                checkItemId = checkItemId,
                checkItemLabel = checkItemLabel,
                photoPath = savedPath,
                caption = caption,
                severity = severity
            ).onSuccess {
                _snackbarMessage.value = "Foto de dano salva e vinculada à inspeção."
            }.onFailure { err ->
                _snackbarMessage.value = err.message ?: "Erro ao vincular foto de dano."
            }
        }
    }

    fun submitCurrentInspection(onSuccess: (Long, String) -> Unit) {
        val state = _wizardState.value
        val equipment = state.selectedEquipment
        if (equipment == null) {
            _wizardState.update {
                it.copy(validationError = "Selecione ou cadastre um equipamento para vincular esta inspeção.")
            }
            return
        }
        if (state.answeredCount < state.totalCount) {
            _wizardState.update {
                it.copy(
                    validationError = "Faltam ${state.totalCount - state.answeredCount} critérios de segurança para verificar."
                )
            }
            return
        }
        if (state.inspectorName.trim().isBlank()) {
            _wizardState.update {
                it.copy(validationError = "Informe o nome do inspetor responsável.")
            }
            return
        }

        _wizardState.update { it.copy(isSaving = true, validationError = null) }
        viewModelScope.launch {
            val result = repository.submitInspection(
                equipmentId = equipment.id,
                inspectorName = state.inspectorName,
                location = state.location.ifBlank { equipment.location },
                overallResult = state.effectiveVerdict,
                checklistDrafts = state.checklistItems,
                damagePhotos = state.damagePhotos,
                generalNotes = state.generalNotes,
                nextIntervalDays = state.nextIntervalDays
            )
            result.onSuccess { (inspectionId, trackingCode) ->
                _wizardState.value = InspectionWizardState(inspectorName = state.inspectorName)
                _snackbarMessage.value = "Inspeção salva! Rastreio: $trackingCode"
                onSuccess(inspectionId, trackingCode)
            }.onFailure { err ->
                _wizardState.update {
                    it.copy(
                        isSaving = false,
                        validationError = err.message ?: "Erro ao salvar inspeção."
                    )
                }
            }
        }
    }

    fun attachCertificateFromUri(
        equipmentId: Long,
        sourceUri: Uri,
        documentNumber: String,
        driveShareLink: String?,
        onAttached: (Long, MediaAndDriveHelper.CopiedDocument) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val copied = withContext(Dispatchers.IO) {
                mediaHelper.copyCertificateToInternal(sourceUri)
            }
            if (copied == null) {
                _snackbarMessage.value = "Não foi possível importar o arquivo de certificação."
                return@launch
            }
            val cleanLink = driveShareLink?.trim()?.takeIf { it.isNotBlank() && mediaHelper.isSafeExternalUrl(it) }
            val result = repository.registerCertificateDocument(
                equipmentId = equipmentId,
                documentNumber = documentNumber,
                fileName = copied.fileName,
                mimeType = copied.mimeType,
                localFilePath = copied.localPath,
                driveDestinationUri = null,
                driveShareLink = cleanLink,
                syncedToDrive = cleanLink != null
            )
            result.onSuccess { certId ->
                _snackbarMessage.value = "Certificado '${copied.fileName}' anexado. Pronto para envio ao Google Drive."
                onAttached(certId, copied)
            }.onFailure {
                _snackbarMessage.value = it.message ?: "Erro ao registrar certificado."
            }
        }
    }

    fun uploadCertificateToDriveUri(
        equipmentId: Long,
        certificateId: Long,
        documentNumber: String,
        fileName: String,
        localPath: String,
        mimeType: String,
        destinationUri: Uri,
        driveLink: String? = null
    ) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                mediaHelper.writeLocalFileToUri(localPath, destinationUri)
            }
            if (ok) {
                repository.markCertificateUploaded(
                    equipmentId = equipmentId,
                    certificateId = certificateId,
                    documentNumber = documentNumber,
                    fileName = fileName,
                    localPath = localPath,
                    mimeType = mimeType,
                    driveUri = destinationUri.toString(),
                    driveLink = driveLink
                )
                _snackbarMessage.value = "Certificado enviado diretamente para o Google Drive!"
            } else {
                _snackbarMessage.value = "Falha ao gravar arquivo no destino selecionado."
            }
        }
    }

    fun saveCertificateDriveLink(
        equipment: EquipmentEntity,
        certificateId: Long?,
        driveLink: String
    ) {
        val trimmed = driveLink.trim()
        if (!mediaHelper.isSafeExternalUrl(trimmed)) {
            _snackbarMessage.value = "Informe um link HTTPS válido do Google Drive."
            return
        }
        viewModelScope.launch {
            if (certificateId != null && equipment.certificateLocalPath != null) {
                repository.markCertificateUploaded(
                    equipmentId = equipment.id,
                    certificateId = certificateId,
                    documentNumber = equipment.certificateNumber,
                    fileName = equipment.certificateFileName ?: "certificado",
                    localPath = equipment.certificateLocalPath,
                    mimeType = equipment.certificateMimeType ?: "application/pdf",
                    driveUri = equipment.certificateDriveUri,
                    driveLink = trimmed
                )
            } else {
                repository.updateEquipment(
                    equipment.copy(
                        certificateDriveLink = trimmed,
                        certificateDriveSynced = true
                    )
                )
            }
            _snackbarMessage.value = "Link do Google Drive vinculado ao material."
        }
    }

    fun exportInspectionReportToDriveUri(
        details: InspectionWithDetails,
        destinationUri: Uri
    ) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                val report = mediaHelper.generateInspectionReportFile(details) ?: return@withContext false
                mediaHelper.writeLocalFileToUri(report.localPath, destinationUri)
            }
            if (ok) {
                repository.markInspectionReportSynced(details.inspection.id, destinationUri.toString())
                _snackbarMessage.value = "Relatório ${details.inspection.trackingCode} salvo no Google Drive!"
            } else {
                _snackbarMessage.value = "Falha ao exportar relatório para o Google Drive."
            }
        }
    }

    fun markInspectionReportShared(inspectionId: Long) {
        viewModelScope.launch {
            repository.markInspectionReportSynced(inspectionId, null)
        }
    }

    class Factory(
        private val repository: RiggingRepository,
        private val mediaHelper: MediaAndDriveHelper
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RiggingViewModel(repository, mediaHelper) as T
        }
    }
}
