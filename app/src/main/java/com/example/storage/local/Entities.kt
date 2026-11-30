package com.example.storage.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.example.domain.DriveSyncStatus
import com.example.domain.InspectionStatus

@Entity(
    tableName = "equipment",
    indices = [
        Index(value = ["tagCode"], unique = true),
        Index(value = ["materialType"]),
        Index(value = ["status"])
    ]
)
data class EquipmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val tagCode: String,
    val serialNumber: String = "",
    val name: String,
    val materialType: String,
    val category: String,
    val capacityLabel: String,
    val manufacturer: String = "",
    val location: String = "",
    val status: String = InspectionStatus.PENDENTE.name,
    val lastInspectionAt: Long? = null,
    val nextInspectionDueAt: Long? = null,
    val certificateNumber: String = "",
    val certificateFileName: String? = null,
    val certificateLocalPath: String? = null,
    val certificateMimeType: String? = null,
    val certificateDriveUri: String? = null,
    val certificateDriveLink: String? = null,
    val certificateDriveSynced: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "inspections",
    foreignKeys = [
        ForeignKey(
            entity = EquipmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["equipmentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["equipmentId"]),
        Index(value = ["trackingCode"], unique = true),
        Index(value = ["inspectedAt"])
    ]
)
data class InspectionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val equipmentId: Long,
    val trackingCode: String,
    val inspectorName: String,
    val location: String = "",
    val inspectedAt: Long = System.currentTimeMillis(),
    val nextDueAt: Long? = null,
    val overallResult: String,
    val passedCount: Int = 0,
    val failedCount: Int = 0,
    val criticalFailuresCount: Int = 0,
    val naCount: Int = 0,
    val generalNotes: String = "",
    val driveReportUri: String? = null,
    val driveReportSynced: Boolean = false
)

@Entity(
    tableName = "inspection_check_items",
    foreignKeys = [
        ForeignKey(
            entity = InspectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["inspectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["inspectionId"])]
)
data class InspectionCheckItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val inspectionId: Long,
    val templateId: String,
    val title: String,
    val criteria: String,
    val isCritical: Boolean,
    val fieldType: String,
    val status: String,
    val measuredValue: String = "",
    val measurementUnit: String = "",
    val observation: String = ""
)

@Entity(
    tableName = "damage_photos",
    foreignKeys = [
        ForeignKey(
            entity = InspectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["inspectionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = EquipmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["equipmentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["inspectionId"]),
        Index(value = ["equipmentId"])
    ]
)
data class DamagePhotoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val inspectionId: Long,
    val equipmentId: Long,
    val checkItemId: String? = null,
    val checkItemLabel: String = "",
    val photoPath: String,
    val caption: String = "",
    val severity: String,
    val capturedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "certificate_uploads",
    foreignKeys = [
        ForeignKey(
            entity = EquipmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["equipmentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["equipmentId"])]
)
data class CertificateUploadEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val equipmentId: Long,
    val documentNumber: String = "",
    val fileName: String,
    val mimeType: String,
    val localFilePath: String,
    val driveDestinationUri: String? = null,
    val driveShareLink: String? = null,
    val uploadStatus: String = DriveSyncStatus.LOCAL_PENDENTE.name,
    val uploadedAt: Long = System.currentTimeMillis()
)

data class InspectionWithDetails(
    @Embedded
    val inspection: InspectionEntity,
    @Relation(
        parentColumn = "equipmentId",
        entityColumn = "id"
    )
    val equipment: EquipmentEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "inspectionId"
    )
    val checkItems: List<InspectionCheckItemEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "inspectionId"
    )
    val damagePhotos: List<DamagePhotoEntity>
)

data class EquipmentWithDetails(
    @Embedded
    val equipment: EquipmentEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "equipmentId"
    )
    val certificates: List<CertificateUploadEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "equipmentId"
    )
    val damagePhotos: List<DamagePhotoEntity>
)
