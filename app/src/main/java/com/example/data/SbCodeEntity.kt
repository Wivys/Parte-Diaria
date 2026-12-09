package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sb_codes",
    indices = [Index(value = ["code"], unique = true)]
)
data class SbCodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val label: String = "",
    val sortOrder: Int = 0
)
