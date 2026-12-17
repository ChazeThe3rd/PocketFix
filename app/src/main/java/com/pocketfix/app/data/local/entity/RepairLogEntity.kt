package com.pocketfix.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "repair_logs")
data class RepairLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val deviceName: String,
    val problemSummary: String,
    val screwAndWireNotes: String,
    val beforePhotoPath: String? = null,
    val afterPhotoPath: String? = null,
    val updatedAtMillis: Long = System.currentTimeMillis()
)
