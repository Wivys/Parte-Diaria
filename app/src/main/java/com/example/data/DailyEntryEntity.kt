package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "daily_entries",
    indices = [Index(value = ["dateIso"])]
)
data class DailyEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val code: String,
    val codeLabel: String = "",
    val codeCategory: String = CodeCategory.APOIO.key,
    val description: String = "",
    val startMinutes: Int,
    val endMinutes: Int,
    val durationMinutes: Int,
    val crossesMidnight: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun categoryEnum(): CodeCategory = CodeCategory.fromKey(codeCategory)
}
