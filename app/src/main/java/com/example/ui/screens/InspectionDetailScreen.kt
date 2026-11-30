package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.storage.local.DamagePhotoEntity
import com.example.storage.local.InspectionCheckItemEntity
import com.example.domain.CheckItemStatus
import com.example.domain.DamageSeverity
import com.example.domain.InspectionStatus
import com.example.domain.MaterialType
import com.example.ui.RiggingViewModel
import com.example.ui.components.CategoryPill
import com.example.ui.components.FullScreenPhotoDialog
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatDateShort
import com.example.ui.components.formatDateTime
import com.example.ui.components.severityColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusApproved
import com.example.ui.theme.StatusApprovedDark
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.StatusRejectedDark
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InspectionDetailScreen(
    inspectionId: Long,
    viewModel: RiggingViewModel,
    onBack: () -> Unit,
    onOpenEquipment: (Long) -> Unit
) {
    val context = LocalContext.current
    val details by remember(inspectionId) {
        viewModel.observeInspectionDetails(inspectionId)
    }.collectAsStateWithLifecycle(initialValue = null)

    var zoomedPhoto by remember { mutableStateOf<DamagePhotoEntity?>(null) }
    var showCameraXCapture by remember { mutableStateOf(false) }

    val saveReportToDriveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { destUri: Uri? ->
        val current = details
        if (destUri != null && current != null) {
            viewModel.exportInspectionReportToDriveUri(current, destUri)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = details?.inspection?.trackingCode ?: "Dossiê da Inspeção",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("inspection_detail_back")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        val current = details
        if (current == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Carregando dossiê de rastreabilidade...")
            }
            return@Scaffold
        }

        val status = InspectionStatus.fromName(current.inspection.overallResult)
        val type = MaterialType.fromName(current.equipment.materialType)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Audit Summary Header
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(status = status)
                                if (current.inspection.driveReportSynced) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CloudDone,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Salvo no Drive",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onOpenEquipment(current.equipment.id) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = current.equipment.tagCode,
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                CategoryPill(category = type.category)
                            }

                            Text(
                                text = "${current.equipment.name} • ${current.equipment.capacityLabel}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "${type.displayName} • ${type.normReference}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                DetailField("Inspetor", current.inspection.inspectorName, Modifier.weight(1f))
                                DetailField("Local", current.inspection.location, Modifier.weight(1f))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                DetailField("Realizada em", formatDateTime(current.inspection.inspectedAt), Modifier.weight(1f))
                                DetailField("Próx. Inspeção", formatDateShort(current.inspection.nextDueAt), Modifier.weight(1f))
                            }

                            Text(
                                text = "Resultado: ${current.inspection.passedCount} Conformes • ${current.inspection.failedCount} Não Conformes (${current.inspection.criticalFailuresCount} Críticos) • ${current.inspection.naCount} N/A",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val suggested = "${current.inspection.trackingCode}_${current.equipment.tagCode}.txt"
                                        saveReportToDriveLauncher.launch(suggested)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("export_report_drive_button")
                                ) {
                                    Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Salvar no Drive")
                                }

                                OutlinedButton(
                                    onClick = {
                                        val report = viewModel.mediaHelper.generateInspectionReportFile(current)
                                        if (report != null) {
                                            val intent = viewModel.mediaHelper.createShareToGoogleDriveIntent(
                                                localPath = report.localPath,
                                                mimeType = report.mimeType,
                                                subject = "Relatório ${current.inspection.trackingCode} - ${current.equipment.tagCode}"
                                            )
                                            if (intent != null) {
                                                runCatching { context.startActivity(intent) }
                                                    .onSuccess {
                                                        viewModel.markInspectionReportShared(current.inspection.id)
                                                    }
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("share_report_drive_button")
                                ) {
                                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("App Drive")
                                }
                            }
                        }
                    }
                }

                // Damage Photos (with direct CameraX capture for saved inspections)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Fotos de Danos (${current.damagePhotos.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                        FilledTonalButton(
                            onClick = { showCameraXCapture = true },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("detail_add_photo_camerax_button")
                        ) {
                            Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_add_photo_camerax),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    if (current.damagePhotos.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(current.damagePhotos, key = { it.id }) { photo ->
                                val sev = DamageSeverity.fromName(photo.severity)
                                val (fg, bg) = severityColors(sev)
                                Surface(
                                    modifier = Modifier
                                        .width(150.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { zoomedPhoto = photo },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column {
                                        AsyncImage(
                                            model = File(photo.photoPath),
                                            contentDescription = stringResource(R.string.cd_damage_photo),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(110.dp)
                                        )
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Surface(shape = RoundedCornerShape(4.dp), color = bg) {
                                                Text(
                                                    text = sev.displayName.uppercase(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = fg,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                )
                                            }
                                            if (photo.caption.isNotBlank()) {
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    text = photo.caption,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    maxLines = 2
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Answered Checklist Items
                item {
                    Text(
                        text = "Critérios Verificados (${current.checkItems.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                itemsIndexed(current.checkItems, key = { _, it -> it.id }) { idx, item ->
                    AuditCheckItemRow(index = idx + 1, item = item)
                }

                if (current.inspection.generalNotes.isNotBlank()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Observações Gerais",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = current.inspection.generalNotes,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }

        zoomedPhoto?.let { photo ->
            FullScreenPhotoDialog(
                photoPath = photo.photoPath,
                caption = photo.caption,
                checkItemLabel = photo.checkItemLabel,
                severity = DamageSeverity.fromName(photo.severity),
                onDismiss = { zoomedPhoto = null }
            )
        }

        if (showCameraXCapture) {
            DamageCameraXDialog(
                targetLabel = "${current.equipment.tagCode} • ${current.inspection.trackingCode}",
                initialSeverity = DamageSeverity.MODERADO,
                initialCaption = "",
                mediaHelper = viewModel.mediaHelper,
                onPhotoCaptured = { tempFile, caption, severity ->
                    viewModel.addDamagePhotoToSavedInspectionFromCameraFile(
                        inspectionId = current.inspection.id,
                        equipmentId = current.equipment.id,
                        tempFile = tempFile,
                        checkItemId = null,
                        checkItemLabel = "Registro Adicional (${current.equipment.tagCode})",
                        caption = caption,
                        severity = severity
                    )
                    showCameraXCapture = false
                },
                onGalleryPhotoPicked = { uri, caption, severity ->
                    viewModel.addDamagePhotoToSavedInspectionFromUri(
                        inspectionId = current.inspection.id,
                        equipmentId = current.equipment.id,
                        sourceUri = uri,
                        checkItemId = null,
                        checkItemLabel = "Registro Adicional (${current.equipment.tagCode})",
                        caption = caption,
                        severity = severity
                    )
                    showCameraXCapture = false
                },
                onDismiss = { showCameraXCapture = false }
            )
        }
    }
}

@Composable
private fun AuditCheckItemRow(index: Int, item: InspectionCheckItemEntity) {
    val status = CheckItemStatus.fromName(item.status)
    val dark = isSystemInDarkTheme()
    val (icon, tint) = when (status) {
        CheckItemStatus.CONFORME -> Icons.Filled.CheckCircle to (if (dark) StatusApprovedDark else StatusApproved)
        CheckItemStatus.NAO_CONFORME -> Icons.Filled.Cancel to (if (dark) StatusRejectedDark else StatusRejected)
        CheckItemStatus.NAO_APLICAVEL -> Icons.Filled.RemoveCircleOutline to MaterialTheme.colorScheme.outline
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = status.displayName,
                tint = tint,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "${index.toString().padStart(2, '0')}. ${item.title}",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "${status.displayName}${if (item.isCritical) " • CRÍTICO" else ""}",
                    style = MaterialTheme.typography.labelSmall,
                    color = tint
                )
                if (item.measuredValue.isNotBlank()) {
                    Text(
                        text = "Medição: ${item.measuredValue} ${item.measurementUnit}".trim(),
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (item.observation.isNotBlank()) {
                    Text(
                        text = "Obs.: ${item.observation}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailField(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
        )
    }
}
