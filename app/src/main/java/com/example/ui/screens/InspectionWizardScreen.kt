package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.storage.local.EquipmentEntity
import com.example.domain.CheckItemStatus
import com.example.domain.ChecklistFieldType
import com.example.domain.ChecklistItemDraft
import com.example.domain.DamagePhotoDraft
import com.example.domain.DamageSeverity
import com.example.domain.InspectionStatus
import com.example.domain.MaterialCategory
import com.example.domain.MaterialType
import com.example.ui.InspectionWizardState
import com.example.ui.RiggingViewModel
import com.example.ui.components.CategoryPill
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.StatusBadge
import com.example.ui.components.materialIcon
import com.example.ui.components.severityColors
import com.example.ui.components.statusColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusApproved
import com.example.ui.theme.StatusApprovedContainer
import com.example.ui.theme.StatusApprovedContainerDark
import com.example.ui.theme.StatusApprovedDark
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.StatusRejectedContainer
import com.example.ui.theme.StatusRejectedContainerDark
import com.example.ui.theme.StatusRejectedDark
import java.io.File

@Composable
fun InspectionWizardScreen(
    wizardState: InspectionWizardState,
    allEquipment: List<EquipmentEntity>,
    viewModel: RiggingViewModel,
    onRequestAddEquipment: (MaterialType) -> Unit,
    onInspectionSaved: (Long) -> Unit
) {
    val activeType = wizardState.selectedEquipment?.let { MaterialType.fromName(it.materialType) }
        ?: wizardState.previewMaterialType

    val matchingEquipment = remember(allEquipment, activeType) {
        allEquipment.filter { it.materialType == activeType.name }
    }

    var photoTargetItem by remember { mutableStateOf<Pair<String?, String>?>(null) }
    var photoCaptionDraft by remember { mutableStateOf("") }
    var photoSeverityDraft by remember { mutableStateOf(DamageSeverity.MODERADO) }
    var zoomedPhoto by remember { mutableStateOf<DamagePhotoDraft?>(null) }

    val progress = if (wizardState.totalCount > 0) {
        wizardState.answeredCount.toFloat() / wizardState.totalCount.toFloat()
    } else 0f

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Checklist Dinâmico de Inspeção",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Os critérios de segurança se adaptam automaticamente ao tipo de material selecionado.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Step 1: Dynamic Material Type & Equipment Selector
            item {
                MaterialAndEquipmentSelectorCard(
                    activeType = activeType,
                    selectedEquipment = wizardState.selectedEquipment,
                    matchingEquipment = matchingEquipment,
                    onSelectType = { viewModel.selectPreviewMaterialType(it) },
                    onSelectEquipment = { viewModel.startInspectionForEquipment(it) },
                    onAddEquipmentForType = { onRequestAddEquipment(activeType) }
                )
            }

            // Progress & Live Safety Verdict Banner
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${activeType.displayName} • ${activeType.normReference}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "${wizardState.answeredCount} de ${wizardState.totalCount} critérios verificados",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusBadge(status = wizardState.computedVerdict, compact = true)
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(99.dp))
                        )

                        AnimatedVisibility(visible = wizardState.criticalFailuresCount > 0) {
                            val (rejFg, rejBg) = statusColors(InspectionStatus.REPROVADO)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = rejBg,
                                border = BorderStroke(1.dp, rejFg.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ErrorOutline,
                                        contentDescription = null,
                                        tint = rejFg,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "BLOQUEIO OBRIGATÓRIO: ${wizardState.criticalFailuresCount} critério(s) crítico(s) não conforme(s). Retire o material de uso e anexe foto do dano.",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = rejFg
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { viewModel.markAllRemainingConforming() },
                                modifier = Modifier.testTag("mark_all_conforming_button")
                            ) {
                                Icon(Icons.Filled.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Marcar pendentes Conforme")
                            }

                            OutlinedButton(
                                onClick = {
                                    photoSeverityDraft = DamageSeverity.MODERADO
                                    photoCaptionDraft = ""
                                    photoTargetItem = null to "Registro Geral do Equipamento"
                                },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("add_general_damage_photo_button")
                            ) {
                                Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Foto Geral", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Dynamic Safety Checklist Criteria Cards
            itemsIndexed(wizardState.checklistItems, key = { _, item -> item.template.id }) { index, itemDraft ->
                val linkedPhotos = remember(wizardState.damagePhotos, itemDraft.template.id) {
                    wizardState.damagePhotos.filter { it.checkItemId == itemDraft.template.id }
                }
                ChecklistCriterionCard(
                    index = index + 1,
                    draft = itemDraft,
                    linkedPhotos = linkedPhotos,
                    onStatusChange = { status ->
                        viewModel.updateCheckItemStatus(itemDraft.template.id, status)
                    },
                    onMeasurementChange = { value ->
                        viewModel.updateCheckItemMeasurement(itemDraft.template.id, value)
                    },
                    onObservationChange = { obs ->
                        viewModel.updateCheckItemObservation(itemDraft.template.id, obs)
                    },
                    onAddDamagePhoto = {
                        photoSeverityDraft = if (itemDraft.template.isCritical) {
                            DamageSeverity.CRITICO
                        } else {
                            DamageSeverity.MODERADO
                        }
                        photoCaptionDraft = itemDraft.observation
                        photoTargetItem = itemDraft.template.id to itemDraft.template.title
                    },
                    onRemovePhoto = { viewModel.removeDamagePhoto(it) },
                    onZoomPhoto = { zoomedPhoto = it }
                )
            }

            // Attached Damage Photos Overview (if any general or total photos exist)
            if (wizardState.damagePhotos.isNotEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Evidências Fotográficas de Danos (${wizardState.damagePhotos.size})",
                                style = MaterialTheme.typography.titleSmall
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(wizardState.damagePhotos, key = { it.tempId }) { photo ->
                                    DamagePhotoThumbnail(
                                        photo = photo,
                                        onClick = { zoomedPhoto = photo },
                                        onRemove = { viewModel.removeDamagePhoto(photo.tempId) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Step 3: Inspector, Verdict & Finalization Card
            item {
                InspectionFinalizationCard(
                    wizardState = wizardState,
                    onInspectorChange = viewModel::updateInspectorName,
                    onLocationChange = viewModel::updateInspectionLocation,
                    onNotesChange = viewModel::updateGeneralNotes,
                    onIntervalChange = viewModel::updateNextIntervalDays,
                    onManualVerdictChange = viewModel::updateManualVerdict,
                    onSubmit = {
                        viewModel.submitCurrentInspection { savedId, _ ->
                            onInspectionSaved(savedId)
                        }
                    }
                )
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    // In-app CameraX capture overlay (with tap-to-focus, flash, torch & Photo Picker fallback)
    photoTargetItem?.let { (itemId, label) ->
        DamageCameraXDialog(
            targetLabel = label,
            initialSeverity = photoSeverityDraft,
            initialCaption = photoCaptionDraft,
            mediaHelper = viewModel.mediaHelper,
            onPhotoCaptured = { tempFile, caption, severity ->
                viewModel.addDamagePhotoFromCameraFile(
                    tempFile = tempFile,
                    checkItemId = itemId,
                    checkItemLabel = label,
                    caption = caption,
                    severity = severity
                )
                photoTargetItem = null
                photoCaptionDraft = ""
            },
            onGalleryPhotoPicked = { uri, caption, severity ->
                viewModel.addDamagePhotoFromUri(
                    sourceUri = uri,
                    checkItemId = itemId,
                    checkItemLabel = label,
                    caption = caption,
                    severity = severity
                )
                photoTargetItem = null
                photoCaptionDraft = ""
            },
            onDismiss = { photoTargetItem = null }
        )
    }

    zoomedPhoto?.let { photo ->
        FullScreenPhotoDialog(
            photoPath = photo.photoUri,
            caption = photo.caption,
            checkItemLabel = photo.checkItemLabel,
            severity = photo.severity,
            onDismiss = { zoomedPhoto = null }
        )
    }
}

@Composable
private fun MaterialAndEquipmentSelectorCard(
    activeType: MaterialType,
    selectedEquipment: EquipmentEntity?,
    matchingEquipment: List<EquipmentEntity>,
    onSelectType: (MaterialType) -> Unit,
    onSelectEquipment: (EquipmentEntity) -> Unit,
    onAddEquipmentForType: () -> Unit
) {
    var selectedCategory by remember(activeType) { mutableStateOf(activeType.category) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "1. Tipo de Material e Ativo",
                    style = MaterialTheme.typography.titleMedium
                )
                CategoryPill(category = activeType.category)
            }

            // Category switch
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MaterialCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = {
                            selectedCategory = cat
                            if (activeType.category != cat) {
                                onSelectType(MaterialType.byCategory(cat).first())
                            }
                        },
                        label = { Text(cat.displayName) },
                        modifier = Modifier.testTag("wizard_cat_${cat.name.lowercase()}")
                    )
                }
            }

            // Horizontal 7 Lifting or 4 Lashing type chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MaterialType.byCategory(selectedCategory).forEach { type ->
                    FilterChip(
                        selected = activeType == type,
                        onClick = { onSelectType(type) },
                        leadingIcon = {
                            Icon(
                                imageVector = materialIcon(type),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(type.displayName) },
                        modifier = Modifier.testTag("wizard_type_${type.name.lowercase()}")
                    )
                }
            }

            // Equipment selector row for this material type
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ativo cadastrado (${matchingEquipment.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    onClick = onAddEquipmentForType,
                    modifier = Modifier.testTag("wizard_inline_add_equipment")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Cadastrar ${activeType.displayName}")
                }
            }

            if (matchingEquipment.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Nenhum(a) ${activeType.displayName} cadastrado(a). Você já pode preencher o checklist abaixo e cadastrar a TAG do material para salvar o rastreio.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    matchingEquipment.forEach { eq ->
                        val isSelected = selectedEquipment?.id == eq.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectEquipment(eq) },
                            label = {
                                Text(
                                    text = "${eq.tagCode} • ${eq.capacityLabel}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily)
                                )
                            },
                            modifier = Modifier.testTag("wizard_select_eq_${eq.tagCode}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChecklistCriterionCard(
    index: Int,
    draft: ChecklistItemDraft,
    linkedPhotos: List<DamagePhotoDraft>,
    onStatusChange: (CheckItemStatus) -> Unit,
    onMeasurementChange: (String) -> Unit,
    onObservationChange: (String) -> Unit,
    onAddDamagePhoto: () -> Unit,
    onRemovePhoto: (String) -> Unit,
    onZoomPhoto: (DamagePhotoDraft) -> Unit
) {
    val dark = isSystemInDarkTheme()
    val borderColor = when (draft.status) {
        CheckItemStatus.CONFORME -> if (dark) StatusApprovedDark.copy(alpha = 0.55f) else StatusApproved.copy(alpha = 0.45f)
        CheckItemStatus.NAO_CONFORME -> if (dark) StatusRejectedDark.copy(alpha = 0.7f) else StatusRejected.copy(alpha = 0.65f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    var showObsField by remember(draft.template.id, draft.status) {
        mutableStateOf(draft.status == CheckItemStatus.NAO_CONFORME || draft.observation.isNotBlank())
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("checklist_card_${draft.template.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(if (draft.status != null) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = index.toString().padStart(2, '0'),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = draft.template.title,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = draft.template.criteria,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (draft.template.isCritical) {
                        if (dark) StatusRejectedContainerDark else StatusRejectedContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    }
                ) {
                    Text(
                        text = if (draft.template.isCritical) "CRÍTICO" else "IMPORTANTE",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (draft.template.isCritical) {
                            if (dark) StatusRejectedDark else StatusRejected
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            // 3-State Tactile Status Buttons (48dp touch height)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CheckStatusButton(
                    label = "Conforme",
                    selected = draft.status == CheckItemStatus.CONFORME,
                    selectedBg = if (dark) StatusApprovedContainerDark else StatusApprovedContainer,
                    selectedFg = if (dark) StatusApprovedDark else StatusApproved,
                    icon = Icons.Filled.CheckCircle,
                    onClick = { onStatusChange(CheckItemStatus.CONFORME) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("check_ok_${draft.template.id}")
                )
                CheckStatusButton(
                    label = "Não Conf.",
                    selected = draft.status == CheckItemStatus.NAO_CONFORME,
                    selectedBg = if (dark) StatusRejectedContainerDark else StatusRejectedContainer,
                    selectedFg = if (dark) StatusRejectedDark else StatusRejected,
                    icon = Icons.Filled.Cancel,
                    onClick = {
                        onStatusChange(CheckItemStatus.NAO_CONFORME)
                        showObsField = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("check_fail_${draft.template.id}")
                )
                CheckStatusButton(
                    label = "N/A",
                    selected = draft.status == CheckItemStatus.NAO_APLICAVEL,
                    selectedBg = MaterialTheme.colorScheme.surfaceContainerHigh,
                    selectedFg = MaterialTheme.colorScheme.onSurface,
                    icon = Icons.Filled.RemoveCircleOutline,
                    onClick = { onStatusChange(CheckItemStatus.NAO_APLICAVEL) },
                    modifier = Modifier
                        .weight(0.75f)
                        .testTag("check_na_${draft.template.id}")
                )
            }

            // Dedicated Measurement Input for Dimensional Criteria (mm / un)
            if (draft.template.fieldType == ChecklistFieldType.MEASUREMENT) {
                OutlinedTextField(
                    value = draft.measuredValue,
                    onValueChange = onMeasurementChange,
                    label = {
                        Text(
                            draft.template.measurementHint.ifBlank { "Medição técnica" }
                        )
                    },
                    suffix = {
                        if (draft.template.measurementUnit.isNotBlank()) {
                            Text(
                                text = draft.template.measurementUnit,
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily)
                            )
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("measurement_input_${draft.template.id}")
                )
            }

            // Inline Observation & Damage Photo Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { showObsField = !showObsField },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (showObsField) "Ocultar observação" else "+ Observação",
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                val highlightPhoto = draft.status == CheckItemStatus.NAO_CONFORME
                if (highlightPhoto) {
                    Button(
                        onClick = onAddDamagePhoto,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("add_photo_${draft.template.id}")
                    ) {
                        Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Registrar Foto do Dano", style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    OutlinedButton(
                        onClick = onAddDamagePhoto,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("add_photo_${draft.template.id}")
                    ) {
                        Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_add_damage_photo), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            AnimatedVisibility(visible = showObsField) {
                OutlinedTextField(
                    value = draft.observation,
                    onValueChange = onObservationChange,
                    label = { Text("Observação do critério") },
                    placeholder = { Text("Descreva avaria, desgaste ou condição encontrada...") },
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (linkedPhotos.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(linkedPhotos, key = { it.tempId }) { photo ->
                        DamagePhotoThumbnail(
                            photo = photo,
                            onClick = { onZoomPhoto(photo) },
                            onRemove = { onRemovePhoto(photo.tempId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckStatusButton(
    label: String,
    selected: Boolean,
    selectedBg: Color,
    selectedFg: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) selectedBg else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) selectedFg else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) selectedFg else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) selectedFg else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DamagePhotoThumbnail(
    photo: DamagePhotoDraft,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    val (fg, bg) = severityColors(photo.severity)
    Box(
        modifier = Modifier
            .size(92.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = File(photo.photoUri),
            contentDescription = stringResource(R.string.cd_damage_photo),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Surface(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(4.dp),
            shape = RoundedCornerShape(5.dp),
            color = bg.copy(alpha = 0.92f)
        ) {
            Text(
                text = photo.severity.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
            )
        }
        IconButton(
            onClick = onRemove,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.65f))
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.cd_delete),
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun InspectionFinalizationCard(
    wizardState: InspectionWizardState,
    onInspectorChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onIntervalChange: (Int) -> Unit,
    onManualVerdictChange: (InspectionStatus) -> Unit,
    onSubmit: () -> Unit
) {
    val intervals = listOf(30, 90, 180, 365)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Finalização & Rastreabilidade",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            OutlinedTextField(
                value = wizardState.inspectorName,
                onValueChange = onInspectorChange,
                label = { Text("Inspetor Responsável / Matrícula *") },
                placeholder = { Text("Ex: Eng. Carlos Silva — CREA/TST") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_inspector_name")
            )

            OutlinedTextField(
                value = wizardState.location,
                onValueChange = onLocationChange,
                label = { Text("Local / Frente de Serviço") },
                placeholder = { Text("Ex: Pátio Guindaste 02 / Galpão Sul") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_inspection_location")
            )

            Text(
                text = "Próxima Inspeção Periódica",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                intervals.forEach { days ->
                    FilterChip(
                        selected = wizardState.nextIntervalDays == days,
                        onClick = { onIntervalChange(days) },
                        label = { Text("${days}d") }
                    )
                }
            }

            Text(
                text = "Veredito da Inspeção",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (wizardState.criticalFailuresCount > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusBadge(status = InspectionStatus.REPROVADO)
                    Text(
                        text = "Bloqueado automaticamente por falha crítica",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        InspectionStatus.APROVADO,
                        InspectionStatus.ATENCAO,
                        InspectionStatus.REPROVADO
                    ).forEach { st ->
                        FilterChip(
                            selected = wizardState.effectiveVerdict == st,
                            onClick = { onManualVerdictChange(st) },
                            label = { Text(st.shortLabel) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = wizardState.generalNotes,
                onValueChange = onNotesChange,
                label = { Text("Observações Gerais / Recomendações") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            if (wizardState.validationError != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = wizardState.validationError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Button(
                onClick = onSubmit,
                enabled = !wizardState.isSaving,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_inspection_button")
            ) {
                if (wizardState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Filled.Check, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_finish_inspection))
                }
            }
        }
    }
}
