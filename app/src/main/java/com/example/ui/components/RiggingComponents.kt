package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.DamageSeverity
import com.example.domain.InspectionStatus
import com.example.domain.MaterialCategory
import com.example.domain.MaterialType
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusApproved
import com.example.ui.theme.StatusApprovedContainer
import com.example.ui.theme.StatusApprovedContainerDark
import com.example.ui.theme.StatusApprovedDark
import com.example.ui.theme.StatusAttention
import com.example.ui.theme.StatusAttentionContainer
import com.example.ui.theme.StatusAttentionContainerDark
import com.example.ui.theme.StatusAttentionDark
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusPendingContainer
import com.example.ui.theme.StatusPendingContainerDark
import com.example.ui.theme.StatusPendingDark
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.StatusRejectedContainer
import com.example.ui.theme.StatusRejectedContainerDark
import com.example.ui.theme.StatusRejectedDark
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatDateShort(millis: Long?): String {
    if (millis == null || millis <= 0L) return "—"
    return SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-BR")).format(Date(millis))
}

fun formatDateTime(millis: Long?): String {
    if (millis == null || millis <= 0L) return "—"
    return SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale.forLanguageTag("pt-BR")).format(Date(millis))
}

@Composable
fun statusColors(status: InspectionStatus): Pair<Color, Color> {
    val dark = isSystemInDarkTheme()
    return when (status) {
        InspectionStatus.APROVADO -> if (dark) StatusApprovedDark to StatusApprovedContainerDark else StatusApproved to StatusApprovedContainer
        InspectionStatus.ATENCAO -> if (dark) StatusAttentionDark to StatusAttentionContainerDark else StatusAttention to StatusAttentionContainer
        InspectionStatus.REPROVADO -> if (dark) StatusRejectedDark to StatusRejectedContainerDark else StatusRejected to StatusRejectedContainer
        InspectionStatus.PENDENTE -> if (dark) StatusPendingDark to StatusPendingContainerDark else StatusPending to StatusPendingContainer
    }
}

@Composable
fun severityColors(severity: DamageSeverity): Pair<Color, Color> {
    val dark = isSystemInDarkTheme()
    return when (severity) {
        DamageSeverity.LEVE -> if (dark) StatusApprovedDark to StatusApprovedContainerDark else StatusApproved to StatusApprovedContainer
        DamageSeverity.MODERADO -> if (dark) StatusAttentionDark to StatusAttentionContainerDark else StatusAttention to StatusAttentionContainer
        DamageSeverity.CRITICO -> if (dark) StatusRejectedDark to StatusRejectedContainerDark else StatusRejected to StatusRejectedContainer
    }
}

fun materialIcon(type: MaterialType): ImageVector = when (type) {
    MaterialType.CINTA_PLANA -> Icons.Filled.Straighten
    MaterialType.CINTA_TUBULAR -> Icons.Filled.RadioButtonUnchecked
    MaterialType.MANILHA_CURVA -> Icons.Filled.Hardware
    MaterialType.MANILHA_RETA -> Icons.Filled.Build
    MaterialType.ANELAO -> Icons.Filled.RadioButtonUnchecked
    MaterialType.LINGA_CABO_ACO -> Icons.Filled.Engineering
    MaterialType.LINGA_CORRENTE -> Icons.Filled.Link
    MaterialType.CINTA_AMARRACAO -> Icons.Filled.LocalShipping
    MaterialType.TENSIONADOR_CINTA_AMARRACAO -> Icons.Filled.Settings
    MaterialType.CORRENTE_AMARRACAO -> Icons.Filled.Link
    MaterialType.TENSIONADOR_CORRENTE_AMARRACAO -> Icons.Filled.Construction
}

@Composable
fun StatusBadge(
    status: InspectionStatus,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val (fg, bg) = statusColors(status)
    val icon = when (status) {
        InspectionStatus.APROVADO -> Icons.Filled.CheckCircle
        InspectionStatus.ATENCAO -> Icons.Filled.Warning
        InspectionStatus.REPROVADO -> Icons.Filled.Cancel
        InspectionStatus.PENDENTE -> Icons.Filled.Schedule
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = status.displayName,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (compact) status.shortLabel else status.displayName,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CategoryPill(
    category: MaterialCategory,
    modifier: Modifier = Modifier
) {
    val container = if (category == MaterialCategory.ICAMENTO) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.tertiaryContainer
    }
    val content = if (category == MaterialCategory.ICAMENTO) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onTertiaryContainer
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = container
    ) {
        Text(
            text = category.shortName.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = content,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EquipmentRegistrationDialog(
    initialType: MaterialType = MaterialType.CINTA_PLANA,
    suggestTag: (MaterialType) -> String,
    onDismiss: () -> Unit,
    onConfirm: (
        tagCode: String,
        serialNumber: String,
        name: String,
        materialType: MaterialType,
        capacityLabel: String,
        manufacturer: String,
        location: String,
        certificateNumber: String
    ) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(initialType.category) }
    var selectedType by remember { mutableStateOf(initialType) }
    var tagCode by remember { mutableStateOf(suggestTag(initialType)) }
    var serialNumber by remember { mutableStateOf("") }
    var name by remember { mutableStateOf(initialType.displayName) }
    var capacityLabel by remember { mutableStateOf("") }
    var manufacturer by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var certificateNumber by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "Cadastrar Material",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = selectedType.normReference,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Categoria",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MaterialCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                selectedCategory = cat
                                val firstInCat = MaterialType.byCategory(cat).first()
                                selectedType = firstInCat
                                tagCode = suggestTag(firstInCat)
                                name = firstInCat.displayName
                            },
                            label = { Text(cat.shortName) },
                            modifier = Modifier.testTag("dialog_cat_${cat.name.lowercase()}")
                        )
                    }
                }

                Text(
                    text = "Tipo de Material",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MaterialType.byCategory(selectedCategory).forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = {
                                selectedType = type
                                tagCode = suggestTag(type)
                                name = type.displayName
                            },
                            label = { Text(type.displayName, style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.testTag("dialog_type_${type.name.lowercase()}")
                        )
                    }
                }

                OutlinedTextField(
                    value = tagCode,
                    onValueChange = { tagCode = it.uppercase(); errorText = null },
                    label = { Text("TAG / Código de Rastreio *") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_tag_code")
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Descrição / Identificação") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_equipment_name")
                )

                OutlinedTextField(
                    value = capacityLabel,
                    onValueChange = { capacityLabel = it; errorText = null },
                    label = { Text("Capacidade (CMT / WLL / LC) *") },
                    placeholder = { Text(selectedType.capacityHint) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_capacity")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = serialNumber,
                        onValueChange = { serialNumber = it },
                        label = { Text("Nº Série / Lote") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = certificateNumber,
                        onValueChange = { certificateNumber = it },
                        label = { Text("Nº Certificado") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = manufacturer,
                        onValueChange = { manufacturer = it },
                        label = { Text("Fabricante") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Setor / Obra") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        tagCode.trim().isBlank() -> errorText = "Informe o código TAG."
                        capacityLabel.trim().isBlank() -> errorText = "Informe a capacidade nominal."
                        else -> onConfirm(
                            tagCode,
                            serialNumber,
                            name,
                            selectedType,
                            capacityLabel,
                            manufacturer,
                            location,
                            certificateNumber
                        )
                    }
                },
                modifier = Modifier.testTag("confirm_save_equipment_button")
            ) {
                Text("Salvar Material")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun FullScreenPhotoDialog(
    photoPath: String,
    caption: String,
    checkItemLabel: String,
    severity: DamageSeverity,
    onDismiss: () -> Unit
) {
    val (fg, bg) = severityColors(severity)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .clickable(onClick = onDismiss)
        ) {
            AsyncImage(
                model = File(photoPath),
                contentDescription = stringResource(R.string.cd_damage_photo),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.6f))
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.cd_close),
                    tint = Color.White
                )
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF141C28).copy(alpha = 0.92f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = bg
                        ) {
                            Text(
                                text = "DANO ${severity.displayName.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = fg,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (checkItemLabel.isNotBlank()) {
                            Text(
                                text = checkItemLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (caption.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = caption,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }
        }
    }
}
