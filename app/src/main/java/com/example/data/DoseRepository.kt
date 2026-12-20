package com.example.data

import kotlinx.coroutines.flow.Flow

class DoseRepository(private val doseDao: DoseDao) {
    val allRecords: Flow<List<DoseRecord>> = doseDao.observeAll()

    fun observeRecord(dateKey: String): Flow<DoseRecord?> = doseDao.observeByDate(dateKey)

    suspend fun getRecord(dateKey: String): DoseRecord? = doseDao.getByDate(dateKey)

    suspend fun markTaken(
        dateKey: String,
        scheduledHour: Int,
        scheduledMinute: Int,
        confirmedAtMillis: Long = System.currentTimeMillis(),
        note: String = ""
    ) {
        val existingNote = note.ifEmpty { doseDao.getByDate(dateKey)?.note.orEmpty() }
        doseDao.upsert(
            DoseRecord(
                dateKey = dateKey,
                status = DoseStatus.TAKEN.name,
                scheduledHour = scheduledHour,
                scheduledMinute = scheduledMinute,
                confirmedAtMillis = confirmedAtMillis,
                note = existingNote
            )
        )
    }

    suspend fun markMissed(
        dateKey: String,
        scheduledHour: Int,
        scheduledMinute: Int,
        note: String = ""
    ) {
        val existingNote = note.ifEmpty { doseDao.getByDate(dateKey)?.note.orEmpty() }
        doseDao.upsert(
            DoseRecord(
                dateKey = dateKey,
                status = DoseStatus.MISSED.name,
                scheduledHour = scheduledHour,
                scheduledMinute = scheduledMinute,
                confirmedAtMillis = null,
                note = existingNote
            )
        )
    }

    suspend fun saveEntry(
        dateKey: String,
        status: DoseStatus,
        scheduledHour: Int,
        scheduledMinute: Int,
        note: String
    ) {
        val existing = doseDao.getByDate(dateKey)
        val confirmedAt = if (status == DoseStatus.TAKEN) {
            existing?.confirmedAtMillis ?: System.currentTimeMillis()
        } else {
            null
        }
        doseDao.upsert(
            DoseRecord(
                dateKey = dateKey,
                status = status.name,
                scheduledHour = scheduledHour,
                scheduledMinute = scheduledMinute,
                confirmedAtMillis = confirmedAt,
                note = note.trim()
            )
        )
    }

    suspend fun deleteRecord(dateKey: String) = doseDao.deleteByDate(dateKey)

    suspend fun clearAll() = doseDao.deleteAll()
}
