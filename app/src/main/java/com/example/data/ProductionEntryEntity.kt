package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "production_entries",
    indices = [Index(value = ["dateIso"])]
)
data class ProductionEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val sb: String,
    val kmInitial: Double,
    val kmFinal: Double,
    val kmTotal: Double,
    val createdAt: Long = System.currentTimeMillis()
)
