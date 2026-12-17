package com.pocketfix.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.pocketfix.app.data.local.entity.RepairLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RepairLogDao {

    @Query("SELECT * FROM repair_logs ORDER BY updatedAtMillis DESC")
    fun observeAllLogs(): Flow<List<RepairLogEntity>>

    @Query("SELECT * FROM repair_logs WHERE id = :id LIMIT 1")
    suspend fun getLogById(id: Long): RepairLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: RepairLogEntity): Long

    @Update
    suspend fun update(log: RepairLogEntity)

    @Delete
    suspend fun delete(log: RepairLogEntity)
}
