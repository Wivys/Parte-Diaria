package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ActivityCodeEntity::class,
        SbCodeEntity::class,
        DailyEntryEntity::class,
        ProductionEntryEntity::class,
        FrontalEntryEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class BoletimDatabase : RoomDatabase() {
    abstract fun boletimDao(): BoletimDao

    companion object {
        @Volatile
        private var INSTANCE: BoletimDatabase? = null

        fun getInstance(context: Context): BoletimDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BoletimDatabase::class.java,
                    "boletim_campo_db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
