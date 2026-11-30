package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.storage.local.InspectionWithDetails
import com.example.domain.ChecklistTemplates
import com.example.domain.InspectionStatus
import com.example.domain.MaterialCategory
import com.example.domain.MaterialType
import com.example.ui.DashboardSummary
import com.example.ui.components.CategoryPill
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatDateTime
import com.example.ui.components.materialIcon
import com.example.ui.components.statusColors
import com.example.ui.theme.HeroNavyDark
import com.example.ui.theme.MonoFontFamily

@Composable
fun DashboardScreen(
    summary: DashboardSummary,
    recentInspections: List<InspectionWithDetails>,
    onStartInspection: () -> Unit,
    onInspectMaterialType: (MaterialType) -> Unit,
    onAddEquipment: () -> Unit,
    onOpenInspectionDetail: (Long) -> Unit,
    onOpenHistory: () -> Unit
) {
    var selectedCategoryFilter by remember { mutableStateOf<MaterialCategory?>(null) }

    val displayedTypes = remember(selectedCategoryFilter) {
        if (selectedCategoryFilter == null) {
            MaterialType.entries
        } else {
            MaterialType.byCategory(selectedCategoryFilter!!)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Banner Card
            item {
                HeroBannerCard(
                    totalInspections = summary.totalInspections,
                    driveSyncedCerts = summary.driveSyncedCerts,
                    onStartInspection = onStartInspection,
                    onAddEquipment = onAddEquipment
                )
            }

            // KPI Metrics Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val (okFg, okBg) = statusColors(InspectionStatus.APROVADO)
                    val (warnFg, warnBg) = statusColors(InspectionStatus.ATENCAO)
                    val (rejFg, rejBg) = statusColors(InspectionStatus.REPROVADO)

                    KpiTile(
                        title = "Ativos",
                        value = summary.totalEquipment.toString(),
                        icon = Icons.Filled.Inventory2,
                        accent = MaterialTheme.colorScheme.secondary,
                        container = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.weight(1f)
                    )
                    KpiTile(
                        title = "Aprovados",
                        value = summary.approvedCount.toString(),
                        icon = Icons.Filled.CheckCircle,
                        accent = okFg,
                        container = okBg,
                        modifier = Modifier.weight(1f)
                    )
                    KpiTile(
                        title = "Atenção",
                        value = summary.attentionCount.toString(),
                        icon = Icons.Filled.Warning,
                        accent = warnFg,
                        container = warnBg,
                        modifier = Modifier.weight(1f)
                    )
                    KpiTile(
                        title = "Bloqueados",
                        value = summary.rejectedCount.toString(),
                        icon = Icons.Filled.Cancel,
                        accent = rejFg,
                        container = rejBg,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Section Header: 11 Dynamic Safety Checklists
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Checklists Dinâmicos por Material",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Toque em qualquer equipamento para abrir seus critérios normativos de inspeção.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategoryFilter == null,
                            onClick = { selectedCategoryFilter = null },
                            label = { Text("Todos (11)") },
                            modifier = Modifier.testTag("dashboard_filter_all")
                        )
                        FilterChip(
                            selected = selectedCategoryFilter == MaterialCategory.ICAMENTO,
                            onClick = { selectedCategoryFilter = MaterialCategory.ICAMENTO },
                            label = { Text("Içamento (7)") },
                            modifier = Modifier.testTag("dashboard_filter_lifting")
                        )
                        FilterChip(
                            selected = selectedCategoryFilter == MaterialCategory.AMARRACAO,
                            onClick = { selectedCategoryFilter = MaterialCategory.AMARRACAO },
                            label = { Text("Amarração (4)") },
                            modifier = Modifier.testTag("dashboard_filter_lashing")
                        )
                    }
                }
            }

            // 11 Material Types Matrix
            items(displayedTypes, key = { it.name }) { type ->
                val criteriaList = remember(type) { ChecklistTemplates.getTemplateFor(type) }
                val criticalCount = remember(criteriaList) { criteriaList.count { it.isCritical } }
                val assetCount = summary.countsByType[type] ?: 0
                MaterialChecklistOverviewCard(
                    type = type,
                    totalCriteria = criteriaList.size,
                    criticalCriteria = criticalCount,
                    registeredAssets = assetCount,
                    onClick = { onInspectMaterialType(type) }
                )
            }

            // Recent Traceability Section
            if (recentInspections.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Últimas Inspeções Rastreadas",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Ver todas",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenHistory)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
                items(recentInspections.take(4), key = { it.inspection.id }) { item ->
                    RecentInspectionRow(
                        details = item,
                        onClick = { onOpenInspectionDetail(item.inspection.id) }
                    )
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun HeroBannerCard(
    totalInspections: Int,
    driveSyncedCerts: Int,
    onStartInspection: () -> Unit,
    onAddEquipment: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = HeroNavyDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_rigging_hero_1795991818713),
                contentDescription = stringResource(R.string.cd_hero_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to HeroNavyDark.copy(alpha = 0.96f),
                            0.58f to HeroNavyDark.copy(alpha = 0.88f),
                            1.0f to HeroNavyDark.copy(alpha = 0.35f)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FactCheck,
                                contentDescription = null,
                                tint = Color(0xFFFFB68D),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "$totalInspections inspeções",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudDone,
                                contentDescription = null,
                                tint = Color(0xFF7CE8BE),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "$driveSyncedCerts no Drive",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.hero_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth(0.76f)
                )

                Text(
                    text = stringResource(R.string.hero_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.84f),
                    modifier = Modifier.fillMaxWidth(0.76f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onStartInspection,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE86A10),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("hero_new_inspection_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FactCheck,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_new_inspection))
                    }

                    OutlinedButton(
                        onClick = onAddEquipment,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("hero_add_equipment_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Material")
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiTile(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    container: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(container),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = MonoFontFamily),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MaterialChecklistOverviewCard(
    type: MaterialType,
    totalCriteria: Int,
    criticalCriteria: Int,
    registeredAssets: Int,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("material_type_card_${type.name.lowercase()}"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (type.category == MaterialCategory.ICAMENTO) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = materialIcon(type),
                    contentDescription = type.displayName,
                    tint = if (type.category == MaterialCategory.ICAMENTO) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    },
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = type.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    CategoryPill(category = type.category)
                }
                Text(
                    text = "${type.normReference} • $totalCriteria itens ($criticalCriteria críticos)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (registeredAssets == 0) {
                        "Nenhum ativo cadastrado • Toque para abrir o checklist"
                    } else {
                        "$registeredAssets ativo(s) cadastrado(s) • Ciclo ${type.defaultInspectionDays}d"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Abrir checklist",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun RecentInspectionRow(
    details: InspectionWithDetails,
    onClick: () -> Unit
) {
    val status = InspectionStatus.fromName(details.inspection.overallResult)
    val type = MaterialType.fromName(details.equipment.materialType)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = details.inspection.trackingCode,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${details.equipment.tagCode} • ${type.displayName}",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${details.inspection.inspectorName} • ${formatDateTime(details.inspection.inspectedAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusBadge(status = status, compact = true)
        }
    }
}
