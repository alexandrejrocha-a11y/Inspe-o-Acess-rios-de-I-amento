package com.example.storage.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RiggingDao {

    @Query("SELECT * FROM equipment ORDER BY updatedAt DESC, id DESC")
    fun observeAllEquipment(): Flow<List<EquipmentEntity>>

    @Transaction
    @Query("SELECT * FROM equipment WHERE id = :equipmentId LIMIT 1")
    fun observeEquipmentWithDetails(equipmentId: Long): Flow<EquipmentWithDetails?>

    @Query("SELECT * FROM equipment WHERE id = :equipmentId LIMIT 1")
    suspend fun getEquipmentById(equipmentId: Long): EquipmentEntity?

    @Query("SELECT * FROM equipment WHERE tagCode = :tagCode LIMIT 1")
    suspend fun getEquipmentByTagCode(tagCode: String): EquipmentEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertEquipment(equipment: EquipmentEntity): Long

    @Update
    suspend fun updateEquipment(equipment: EquipmentEntity)

    @Query("DELETE FROM equipment WHERE id = :equipmentId")
    suspend fun deleteEquipmentById(equipmentId: Long)

    @Transaction
    @Query("SELECT * FROM inspections ORDER BY inspectedAt DESC, id DESC")
    fun observeAllInspectionsWithDetails(): Flow<List<InspectionWithDetails>>

    @Transaction
    @Query("SELECT * FROM inspections WHERE id = :inspectionId LIMIT 1")
    fun observeInspectionWithDetails(inspectionId: Long): Flow<InspectionWithDetails?>

    @Transaction
    @Query("SELECT * FROM inspections WHERE equipmentId = :equipmentId ORDER BY inspectedAt DESC, id DESC")
    fun observeInspectionsForEquipment(equipmentId: Long): Flow<List<InspectionWithDetails>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertInspection(inspection: InspectionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckItems(items: List<InspectionCheckItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDamagePhotos(photos: List<DamagePhotoEntity>)

    @Query(
        """
        UPDATE inspections
        SET driveReportSynced = 1,
            driveReportUri = COALESCE(:driveUri, driveReportUri)
        WHERE id = :inspectionId
        """
    )
    suspend fun markInspectionReportSynced(inspectionId: Long, driveUri: String?)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCertificate(certificate: CertificateUploadEntity): Long

    @Query(
        """
        UPDATE certificate_uploads
        SET documentNumber = :documentNumber,
            fileName = :fileName,
            localFilePath = :localPath,
            mimeType = :mimeType,
            driveDestinationUri = COALESCE(:driveUri, driveDestinationUri),
            driveShareLink = COALESCE(:driveLink, driveShareLink),
            uploadStatus = :uploadStatus,
            uploadedAt = :uploadedAt
        WHERE id = :certificateId
        """
    )
    suspend fun updateCertificateSync(
        certificateId: Long,
        documentNumber: String,
        fileName: String,
        localPath: String,
        mimeType: String,
        driveUri: String?,
        driveLink: String?,
        uploadStatus: String,
        uploadedAt: Long
    )
}
