package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "activity_codes",
    indices = [Index(value = ["code"], unique = true)]
)
data class ActivityCodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val label: String,
    val category: String = CodeCategory.APOIO.key,
    val sortOrder: Int = 0
) {
    fun categoryEnum(): CodeCategory = CodeCategory.fromKey(category)
}
