package com.example.domain

/**
 * Main category for rigging and tie-down hardware.
 */
enum class MaterialCategory(
    val displayName: String,
    val shortName: String,
    val description: String
) {
    ICAMENTO(
        displayName = "Materiais de Içamento",
        shortName = "Içamento",
        description = "Acessórios para movimentação vertical e suspensão de cargas"
    ),
    AMARRACAO(
        displayName = "Materiais de Amarração",
        shortName = "Amarração",
        description = "Sistemas para peação, fixação e contenção de cargas em transporte"
    );

    companion object {
        fun fromName(name: String): MaterialCategory =
            entries.firstOrNull { it.name == name } ?: ICAMENTO
    }
}

/**
 * All 11 specific lifting and lashing equipment types with their applicable norms,
 * capacity notation, and default inspection cycle.
 */
enum class MaterialType(
    val displayName: String,
    val category: MaterialCategory,
    val normReference: String,
    val capacityHint: String,
    val defaultInspectionDays: Int,
    val tagPrefix: String
) {
    // 7 Materiais de Içamento
    CINTA_PLANA(
        displayName = "Cinta Plana",
        category = MaterialCategory.ICAMENTO,
        normReference = "ABNT NBR 15637-1",
        capacityHint = "Ex: CMT 5,0 t (Fator 7:1)",
        defaultInspectionDays = 90,
        tagPrefix = "IC-CP"
    ),
    CINTA_TUBULAR(
        displayName = "Cinta Tubular",
        category = MaterialCategory.ICAMENTO,
        normReference = "ABNT NBR 15637-2",
        capacityHint = "Ex: CMT 8,0 t (Anel sem fim)",
        defaultInspectionDays = 90,
        tagPrefix = "IC-CT"
    ),
    MANILHA_CURVA(
        displayName = "Manilha Curva",
        category = MaterialCategory.ICAMENTO,
        normReference = "ABNT NBR 13545 / ASME B30.26",
        capacityHint = "Ex: WLL 6,5 t • Ø 7/8\"",
        defaultInspectionDays = 180,
        tagPrefix = "IC-MC"
    ),
    MANILHA_RETA(
        displayName = "Manilha Reta",
        category = MaterialCategory.ICAMENTO,
        normReference = "ABNT NBR 13545 / ASME B30.26",
        capacityHint = "Ex: WLL 4,75 t • Ø 3/4\"",
        defaultInspectionDays = 180,
        tagPrefix = "IC-MR"
    ),
    ANELAO(
        displayName = "Anelão",
        category = MaterialCategory.ICAMENTO,
        normReference = "ABNT NBR 15516 / EN 1677-4",
        capacityHint = "Ex: WLL 11,2 t • Grau 8",
        defaultInspectionDays = 180,
        tagPrefix = "IC-AN"
    ),
    LINGA_CABO_ACO(
        displayName = "Linga Cabo de Aço",
        category = MaterialCategory.ICAMENTO,
        normReference = "ABNT NBR 13541 / ISO 4309",
        capacityHint = "Ex: CMT 10,0 t • 2 Pernas • Ø 16 mm",
        defaultInspectionDays = 90,
        tagPrefix = "IC-LCA"
    ),
    LINGA_CORRENTE(
        displayName = "Linga Corrente",
        category = MaterialCategory.ICAMENTO,
        normReference = "ABNT NBR 15516-2",
        capacityHint = "Ex: CMT 11,2 t • 4 Pernas • Grau 8",
        defaultInspectionDays = 180,
        tagPrefix = "IC-LC"
    ),

    // 4 Materiais de Amarração
    CINTA_AMARRACAO(
        displayName = "Cinta de Amarração",
        category = MaterialCategory.AMARRACAO,
        normReference = "ABNT NBR 15883-2 / EN 12195-2",
        capacityHint = "Ex: LC 2.500 daN • STF 350 daN",
        defaultInspectionDays = 90,
        tagPrefix = "AM-CA"
    ),
    TENSIONADOR_CINTA_AMARRACAO(
        displayName = "Tensionador Cinta de Amarração",
        category = MaterialCategory.AMARRACAO,
        normReference = "ABNT NBR 15883-2 (Catraca)",
        capacityHint = "Ex: LC 5.000 daN • Catraca 50 mm",
        defaultInspectionDays = 90,
        tagPrefix = "AM-TCA"
    ),
    CORRENTE_AMARRACAO(
        displayName = "Corrente de Amarração",
        category = MaterialCategory.AMARRACAO,
        normReference = "ABNT NBR 15883-3 / EN 12195-3",
        capacityHint = "Ex: LC 6.300 daN • Ø 10 mm G8",
        defaultInspectionDays = 180,
        tagPrefix = "AM-CO"
    ),
    TENSIONADOR_CORRENTE_AMARRACAO(
        displayName = "Tensionador Corrente de Amarração",
        category = MaterialCategory.AMARRACAO,
        normReference = "ABNT NBR 15883-3 (Esticador)",
        capacityHint = "Ex: LC 6.300 daN • Catraca 10–13 mm",
        defaultInspectionDays = 180,
        tagPrefix = "AM-TCO"
    );

    companion object {
        fun fromName(name: String): MaterialType =
            entries.firstOrNull { it.name == name } ?: CINTA_PLANA

        fun byCategory(category: MaterialCategory): List<MaterialType> =
            entries.filter { it.category == category }
    }
}

enum class InspectionStatus(val displayName: String, val shortLabel: String) {
    APROVADO("Aprovado para Uso", "Aprovado"),
    ATENCAO("Atenção / Monitorar", "Atenção"),
    REPROVADO("Reprovado / Bloqueado", "Bloqueado"),
    PENDENTE("Inspeção Pendente", "Pendente");

    companion object {
        fun fromName(name: String): InspectionStatus =
            entries.firstOrNull { it.name == name } ?: PENDENTE
    }
}

enum class CheckItemStatus(val displayName: String, val shortLabel: String) {
    CONFORME("Conforme", "OK"),
    NAO_CONFORME("Não Conforme", "Falha"),
    NAO_APLICAVEL("Não Aplicável", "N/A");

    companion object {
        fun fromName(name: String): CheckItemStatus =
            entries.firstOrNull { it.name == name } ?: CONFORME
    }
}

enum class ChecklistFieldType {
    SAFETY_CHECK,
    MEASUREMENT;

    companion object {
        fun fromName(name: String): ChecklistFieldType =
            entries.firstOrNull { it.name == name } ?: SAFETY_CHECK
    }
}

enum class DamageSeverity(val displayName: String) {
    LEVE("Leve"),
    MODERADO("Moderado"),
    CRITICO("Crítico");

    companion object {
        fun fromName(name: String): DamageSeverity =
            entries.firstOrNull { it.name == name } ?: MODERADO
    }
}

enum class DriveSyncStatus(val displayName: String) {
    ENVIADO_DRIVE("Salvo no Google Drive"),
    LOCAL_PENDENTE("Salvo no Dispositivo");

    companion object {
        fun fromName(name: String): DriveSyncStatus =
            entries.firstOrNull { it.name == name } ?: LOCAL_PENDENTE
    }
}

/**
 * Definition of a specific safety verification field for a given material type.
 */
data class ChecklistTemplateItem(
    val id: String,
    val title: String,
    val criteria: String,
    val isCritical: Boolean = true,
    val fieldType: ChecklistFieldType = ChecklistFieldType.SAFETY_CHECK,
    val measurementUnit: String = "",
    val measurementHint: String = ""
)

/**
 * Working draft state for a single checklist item during an active inspection.
 */
data class ChecklistItemDraft(
    val template: ChecklistTemplateItem,
    val status: CheckItemStatus? = null,
    val measuredValue: String = "",
    val observation: String = ""
)

/**
 * Working draft state for a captured damage photo during an active inspection.
 */
data class DamagePhotoDraft(
    val tempId: String,
    val checkItemId: String?,
    val checkItemLabel: String,
    val photoUri: String,
    val caption: String,
    val severity: DamageSeverity
)
