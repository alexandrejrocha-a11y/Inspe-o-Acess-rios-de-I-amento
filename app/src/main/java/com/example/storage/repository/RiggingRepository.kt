package com.example.storage.repository

import com.example.domain.CheckItemStatus
import com.example.domain.ChecklistItemDraft
import com.example.domain.DamagePhotoDraft
import com.example.domain.DamageSeverity
import com.example.domain.DriveSyncStatus
import com.example.domain.InspectionStatus
import com.example.domain.MaterialType
import com.example.storage.local.CertificateUploadEntity
import com.example.storage.local.DamagePhotoEntity
import com.example.storage.local.EquipmentEntity
import com.example.storage.local.EquipmentWithDetails
import com.example.storage.local.InspectionCheckItemEntity
import com.example.storage.local.InspectionEntity
import com.example.storage.local.InspectionWithDetails
import com.example.storage.local.RiggingDao
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

class RiggingRepository(
    private val dao: RiggingDao
) {
    val allEquipment: Flow<List<EquipmentEntity>> = dao.observeAllEquipment()

    val allInspections: Flow<List<InspectionWithDetails>> = dao.observeAllInspectionsWithDetails()

    fun observeEquipmentDetails(equipmentId: Long): Flow<EquipmentWithDetails?> =
        dao.observeEquipmentWithDetails(equipmentId)

    fun observeInspectionDetails(inspectionId: Long): Flow<InspectionWithDetails?> =
        dao.observeInspectionWithDetails(inspectionId)

    fun observeInspectionsForEquipment(equipmentId: Long): Flow<List<InspectionWithDetails>> =
        dao.observeInspectionsForEquipment(equipmentId)

    suspend fun getEquipmentById(equipmentId: Long): EquipmentEntity? =
        dao.getEquipmentById(equipmentId)

    suspend fun createEquipment(
        tagCode: String,
        serialNumber: String,
        name: String,
        materialType: MaterialType,
        capacityLabel: String,
        manufacturer: String,
        location: String,
        certificateNumber: String
    ): Result<Long> = runCatching {
        val normalizedTag = tagCode.trim().uppercase(Locale.ROOT)
        require(normalizedTag.isNotBlank()) { "Informe o código TAG do material." }
        val normalizedCapacity = capacityLabel.trim()
        require(normalizedCapacity.isNotBlank()) { "Informe a capacidade nominal (CMT / WLL / LC)." }

        val existing = dao.getEquipmentByTagCode(normalizedTag)
        require(existing == null) { "Já existe um material cadastrado com a TAG $normalizedTag." }

        val now = System.currentTimeMillis()
        val entity = EquipmentEntity(
            tagCode = normalizedTag,
            serialNumber = serialNumber.trim(),
            name = name.trim().ifBlank { materialType.displayName },
            materialType = materialType.name,
            category = materialType.category.name,
            capacityLabel = normalizedCapacity,
            manufacturer = manufacturer.trim(),
            location = location.trim(),
            status = InspectionStatus.PENDENTE.name,
            certificateNumber = certificateNumber.trim(),
            createdAt = now,
            updatedAt = now
        )
        dao.insertEquipment(entity)
    }

    suspend fun updateEquipment(equipment: EquipmentEntity) {
        dao.updateEquipment(equipment.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteEquipment(equipmentId: Long): Result<Unit> = runCatching {
        dao.deleteEquipmentById(equipmentId)
    }

    suspend fun submitInspection(
        equipmentId: Long,
        inspectorName: String,
        location: String,
        overallResult: InspectionStatus,
        checklistDrafts: List<ChecklistItemDraft>,
        damagePhotos: List<DamagePhotoDraft>,
        generalNotes: String,
        nextIntervalDays: Int
    ): Result<Pair<Long, String>> = runCatching {
        val equipment = dao.getEquipmentById(equipmentId)
            ?: error("Equipamento não encontrado no inventário.")
        val cleanInspector = inspectorName.trim()
        require(cleanInspector.isNotBlank()) { "Informe o nome do inspetor responsável." }

        val now = System.currentTimeMillis()
        val safeDays = nextIntervalDays.coerceIn(7, 365)
        val nextDueAt = if (overallResult == InspectionStatus.REPROVADO) {
            null
        } else {
            now + TimeUnit.DAYS.toMillis(safeDays.toLong())
        }

        val passedCount = checklistDrafts.count { it.status == CheckItemStatus.CONFORME }
        val failedCount = checklistDrafts.count { it.status == CheckItemStatus.NAO_CONFORME }
        val criticalFailuresCount = checklistDrafts.count {
            it.status == CheckItemStatus.NAO_CONFORME && it.template.isCritical
        }
        val naCount = checklistDrafts.count { it.status == CheckItemStatus.NAO_APLICAVEL }

        val trackingCode = generateTrackingCode(now)

        val inspectionId = dao.insertInspection(
            InspectionEntity(
                equipmentId = equipmentId,
                trackingCode = trackingCode,
                inspectorName = cleanInspector,
                location = location.trim().ifBlank { equipment.location },
                inspectedAt = now,
                nextDueAt = nextDueAt,
                overallResult = overallResult.name,
                passedCount = passedCount,
                failedCount = failedCount,
                criticalFailuresCount = criticalFailuresCount,
                naCount = naCount,
                generalNotes = generalNotes.trim()
            )
        )

        val checkEntities = checklistDrafts.map { draft ->
            InspectionCheckItemEntity(
                inspectionId = inspectionId,
                templateId = draft.template.id,
                title = draft.template.title,
                criteria = draft.template.criteria,
                isCritical = draft.template.isCritical,
                fieldType = draft.template.fieldType.name,
                status = (draft.status ?: CheckItemStatus.NAO_APLICAVEL).name,
                measuredValue = draft.measuredValue.trim(),
                measurementUnit = draft.template.measurementUnit,
                observation = draft.observation.trim()
            )
        }
        if (checkEntities.isNotEmpty()) {
            dao.insertCheckItems(checkEntities)
        }

        val photoEntities = damagePhotos.map { photo ->
            DamagePhotoEntity(
                inspectionId = inspectionId,
                equipmentId = equipmentId,
                checkItemId = photo.checkItemId,
                checkItemLabel = photo.checkItemLabel.trim(),
                photoPath = photo.photoUri,
                caption = photo.caption.trim(),
                severity = photo.severity.name,
                capturedAt = now
            )
        }
        if (photoEntities.isNotEmpty()) {
            dao.insertDamagePhotos(photoEntities)
        }

        dao.updateEquipment(
            equipment.copy(
                status = overallResult.name,
                lastInspectionAt = now,
                nextInspectionDueAt = nextDueAt,
                location = location.trim().ifBlank { equipment.location },
                updatedAt = now
            )
        )

        inspectionId to trackingCode
    }

    suspend fun registerCertificateDocument(
        equipmentId: Long,
        documentNumber: String,
        fileName: String,
        mimeType: String,
        localFilePath: String,
        driveDestinationUri: String?,
        driveShareLink: String?,
        syncedToDrive: Boolean
    ): Result<Long> = runCatching {
        val equipment = dao.getEquipmentById(equipmentId)
            ?: error("Equipamento não encontrado.")
        val now = System.currentTimeMillis()
        val status = if (syncedToDrive) {
            DriveSyncStatus.ENVIADO_DRIVE.name
        } else {
            DriveSyncStatus.LOCAL_PENDENTE.name
        }
        val certId = dao.insertCertificate(
            CertificateUploadEntity(
                equipmentId = equipmentId,
                documentNumber = documentNumber.trim(),
                fileName = fileName,
                mimeType = mimeType,
                localFilePath = localFilePath,
                driveDestinationUri = driveDestinationUri,
                driveShareLink = driveShareLink,
                uploadStatus = status,
                uploadedAt = now
            )
        )

        dao.updateEquipment(
            equipment.copy(
                certificateNumber = documentNumber.trim().ifBlank { equipment.certificateNumber },
                certificateFileName = fileName,
                certificateLocalPath = localFilePath,
                certificateMimeType = mimeType,
                certificateDriveUri = driveDestinationUri ?: equipment.certificateDriveUri,
                certificateDriveLink = driveShareLink ?: equipment.certificateDriveLink,
                certificateDriveSynced = syncedToDrive || equipment.certificateDriveSynced,
                updatedAt = now
            )
        )

        certId
    }

    suspend fun markCertificateUploaded(
        equipmentId: Long,
        certificateId: Long,
        documentNumber: String,
        fileName: String,
        localPath: String,
        mimeType: String,
        driveUri: String?,
        driveLink: String?
    ) {
        val now = System.currentTimeMillis()
        dao.updateCertificateSync(
            certificateId = certificateId,
            documentNumber = documentNumber.trim(),
            fileName = fileName,
            localPath = localPath,
            mimeType = mimeType,
            driveUri = driveUri,
            driveLink = driveLink,
            uploadStatus = DriveSyncStatus.ENVIADO_DRIVE.name,
            uploadedAt = now
        )
        val equipment = dao.getEquipmentById(equipmentId) ?: return
        dao.updateEquipment(
            equipment.copy(
                certificateNumber = documentNumber.trim().ifBlank { equipment.certificateNumber },
                certificateFileName = fileName,
                certificateLocalPath = localPath,
                certificateMimeType = mimeType,
                certificateDriveUri = driveUri ?: equipment.certificateDriveUri,
                certificateDriveLink = driveLink ?: equipment.certificateDriveLink,
                certificateDriveSynced = true,
                updatedAt = now
            )
        )
    }

    suspend fun addDamagePhotoToInspection(
        inspectionId: Long,
        equipmentId: Long,
        checkItemId: String?,
        checkItemLabel: String,
        photoPath: String,
        caption: String,
        severity: DamageSeverity
    ): Result<Unit> = runCatching {
        require(photoPath.isNotBlank()) { "Caminho da foto inválido." }
        dao.insertDamagePhotos(
            listOf(
                DamagePhotoEntity(
                    inspectionId = inspectionId,
                    equipmentId = equipmentId,
                    checkItemId = checkItemId,
                    checkItemLabel = checkItemLabel.trim(),
                    photoPath = photoPath,
                    caption = caption.trim(),
                    severity = severity.name,
                    capturedAt = System.currentTimeMillis()
                )
            )
        )
    }

    suspend fun markInspectionReportSynced(inspectionId: Long, driveUri: String?) {
        dao.markInspectionReportSynced(inspectionId, driveUri)
    }

    private fun generateTrackingCode(timestampMillis: Long): String {
        val datePart = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(timestampMillis))
        val suffix = UUID.randomUUID().toString()
            .replace("-", "")
            .take(4)
            .uppercase(Locale.ROOT)
        return "INSP-$datePart-$suffix"
    }
}
