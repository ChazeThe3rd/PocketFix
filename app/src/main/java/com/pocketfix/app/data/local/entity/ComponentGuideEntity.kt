package com.pocketfix.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "component_guides")
data class ComponentGuideEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val canonicalName: String,
    val category: String,
    val aliases: String,
    val plainEnglishSummary: String,
    val failureSigns: String,
    val safetyWarning: String,
    val multimeterCheck: String
)
