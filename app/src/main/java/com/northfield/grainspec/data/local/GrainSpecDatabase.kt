package com.northfield.grainspec.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LumberLotEntity::class,
        MoistureReadingEntity::class,
        InspectionAuditEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class GrainSpecDatabase : RoomDatabase() {
    abstract fun grainSpecDao(): GrainSpecDao

    companion object {
        @Volatile
        private var instance: GrainSpecDatabase? = null

        fun getInstance(context: Context): GrainSpecDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    GrainSpecDatabase::class.java,
                    "grain_spec.db",
                ).build().also { instance = it }
            }
        }
    }
}
