package com.pocketfix.app.data.repository

import com.pocketfix.app.data.local.dao.RepairLogDao
import com.pocketfix.app.data.local.entity.RepairLogEntity
import com.pocketfix.app.data.storage.PhotoStorageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class RepairLogRepository(
    private val dao: RepairLogDao,
    private val photoStorage: PhotoStorageManager
) {

    fun observeLogs(): Flow<List<RepairLogEntity>> = dao.observeAllLogs()

    suspend fun getLog(id: Long): RepairLogEntity? = withContext(Dispatchers.IO) {
        dao.getLogById(id)
    }

    suspend fun saveLog(
        existingId: Long? = null,
        deviceName: String,
        problemSummary: String,
        screwAndWireNotes: String,
        beforePhotoPath: String?,
        afterPhotoPath: String?
    ) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        if (existingId == null || existingId == 0L) {
            dao.insert(
                RepairLogEntity(
                    deviceName = deviceName.trim(),
                    problemSummary = problemSummary.trim(),
                    screwAndWireNotes = screwAndWireNotes.trim(),
                    beforePhotoPath = beforePhotoPath,
                    afterPhotoPath = afterPhotoPath,
                    updatedAtMillis = now
                )
            )
        } else {
            val previous = dao.getLogById(existingId)
            // Clean up replaced internal photo files so storage stays lean
            if (previous?.beforePhotoPath != null && previous.beforePhotoPath != beforePhotoPath) {
                photoStorage.deletePhotoIfExists(previous.beforePhotoPath)
            }
            if (previous?.afterPhotoPath != null && previous.afterPhotoPath != afterPhotoPath) {
                photoStorage.deletePhotoIfExists(previous.afterPhotoPath)
            }
            dao.update(
                RepairLogEntity(
                    id = existingId,
                    deviceName = deviceName.trim(),
                    problemSummary = problemSummary.trim(),
                    screwAndWireNotes = screwAndWireNotes.trim(),
                    beforePhotoPath = beforePhotoPath,
                    afterPhotoPath = afterPhotoPath,
                    updatedAtMillis = now
                )
            )
        }
    }

    suspend fun deleteLog(log: RepairLogEntity) = withContext(Dispatchers.IO) {
        photoStorage.deletePhotoIfExists(log.beforePhotoPath)
        photoStorage.deletePhotoIfExists(log.afterPhotoPath)
        dao.delete(log)
    }
}
