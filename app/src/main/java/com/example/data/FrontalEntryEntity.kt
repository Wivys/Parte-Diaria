package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "frontal_entries",
    indices = [Index(value = ["dateIso"])]
)
data class FrontalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val vmSb: String = "",
    val vmKmInitial: Double? = null,
    val vmKmFinal: Double? = null,
    val vmKmTotal: Double = 0.0,
    val socariaSb: String = "",
    val socariaKmInitial: Double? = null,
    val socariaKmFinal: Double? = null,
    val socariaKmTotal: Double = 0.0,
    val obs: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val combinedKmTotal: Double
        get() = vmKmTotal + socariaKmTotal
}
