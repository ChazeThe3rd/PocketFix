package com.pocketfix.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pocketfix.app.data.local.entity.ComponentGuideEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ComponentGuideDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(guides: List<ComponentGuideEntity>)

    @Query("SELECT COUNT(*) FROM component_guides")
    suspend fun countGuides(): Int

    @Query("SELECT * FROM component_guides ORDER BY canonicalName ASC")
    fun observeAllGuides(): Flow<List<ComponentGuideEntity>>

    @Query("SELECT * FROM component_guides")
    suspend fun getAllGuidesOnce(): List<ComponentGuideEntity>
}
