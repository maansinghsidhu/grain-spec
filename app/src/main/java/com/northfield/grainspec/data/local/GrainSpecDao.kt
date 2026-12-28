package com.northfield.grainspec.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface GrainSpecDao {

    @Query("SELECT * FROM lumber_lots ORDER BY updatedAtEpochMs DESC")
    fun observeLots(): Flow<List<LumberLotEntity>>

    @Query("SELECT * FROM lumber_lots ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllLots(): List<LumberLotEntity>

    @Query("SELECT COUNT(*) FROM lumber_lots")
    suspend fun countLots(): Int

    @Upsert
    suspend fun upsertLot(lot: LumberLotEntity): Long

    @Query("DELETE FROM lumber_lots WHERE id = :lotId")
    suspend fun deleteLot(lotId: Long)

    @Query("SELECT * FROM moisture_readings WHERE lotId = :lotId ORDER BY recordedAtEpochMs DESC")
    fun observeReadingsForLot(lotId: Long): Flow<List<MoistureReadingEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReading(reading: MoistureReadingEntity): Long

    @Query("SELECT * FROM inspection_audits ORDER BY createdAtEpochMs DESC")
    fun observeInspections(): Flow<List<InspectionAuditEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertInspection(audit: InspectionAuditEntity): Long

    @Query("DELETE FROM inspection_audits WHERE id = :auditId")
    suspend fun deleteInspection(auditId: Long)
}
