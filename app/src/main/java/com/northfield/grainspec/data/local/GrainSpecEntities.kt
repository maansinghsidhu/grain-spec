package com.northfield.grainspec.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "lumber_lots")
data class LumberLotEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val lotCode: String,
    val speciesId: String,
    val speciesName: String,
    val boardFeet: Double,
    val moisturePct: Double,
    val thicknessMm: Double,
    val widthMm: Double,
    val defectTag: String,
    val kilnStatus: String,
    val notes: String,
    val updatedAtEpochMs: Long,
)

@Entity(
    tableName = "moisture_readings",
    foreignKeys = [
        ForeignKey(
            entity = LumberLotEntity::class,
            parentColumns = ["id"],
            childColumns = ["lotId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["lotId"])],
)
data class MoistureReadingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val lotId: Long,
    val moisturePct: Double,
    val ambientRhPct: Int,
    val note: String,
    val recordedAtEpochMs: Long,
)

@Entity(tableName = "inspection_audits")
data class InspectionAuditEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val summaryTitle: String,
    val matchedSpeciesId: String,
    val confidenceLabel: String,
    val sensitizerAlert: String,
    val defectNote: String,
    val isAiPowered: Boolean,
    val createdAtEpochMs: Long,
)
