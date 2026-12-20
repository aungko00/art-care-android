package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class DoseStatus {
    TAKEN,
    MISSED
}

@Entity(tableName = "dose_records")
data class DoseRecord(
    @PrimaryKey
    val dateKey: String,
    val status: String, // "TAKEN" or "MISSED"
    val scheduledHour: Int,
    val scheduledMinute: Int,
    val confirmedAtMillis: Long? = null,
    val note: String = ""
) {
    val parsedStatus: DoseStatus
        get() = if (status == DoseStatus.TAKEN.name) DoseStatus.TAKEN else DoseStatus.MISSED
}
