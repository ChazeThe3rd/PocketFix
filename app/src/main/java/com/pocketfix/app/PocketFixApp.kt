package com.pocketfix.app

import android.app.Application
import com.pocketfix.app.data.local.PocketFixDatabase
import com.pocketfix.app.data.repository.KnowledgeBaseRepository
import com.pocketfix.app.data.repository.RepairLogRepository
import com.pocketfix.app.data.storage.PhotoStorageManager

class PocketFixApp : Application() {

    val database: PocketFixDatabase by lazy {
        PocketFixDatabase.getInstance(this)
    }

    val photoStorageManager: PhotoStorageManager by lazy {
        PhotoStorageManager(this)
    }

    val knowledgeBaseRepository: KnowledgeBaseRepository by lazy {
        KnowledgeBaseRepository(database.componentGuideDao())
    }

    val repairLogRepository: RepairLogRepository by lazy {
        RepairLogRepository(database.repairLogDao(), photoStorageManager)
    }
}
