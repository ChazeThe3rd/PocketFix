package com.pocketfix.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.pocketfix.app.data.local.dao.ComponentGuideDao
import com.pocketfix.app.data.local.dao.RepairLogDao
import com.pocketfix.app.data.local.entity.ComponentGuideEntity
import com.pocketfix.app.data.local.entity.RepairLogEntity
import com.pocketfix.app.data.local.entity.SeedComponentGuides
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [ComponentGuideEntity::class, RepairLogEntity::class],
    version = 2,
    exportSchema = false
)
abstract class PocketFixDatabase : RoomDatabase() {

    abstract fun componentGuideDao(): ComponentGuideDao
    abstract fun repairLogDao(): RepairLogDao

    companion object {
        private const val DB_NAME = "pocketfix_offline.db"

        @Volatile
        private var INSTANCE: PocketFixDatabase? = null

        private val seedScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun getInstance(context: Context): PocketFixDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(appContext: Context): PocketFixDatabase {
            return Room.databaseBuilder(appContext, PocketFixDatabase::class.java, DB_NAME)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .addCallback(object : RoomDatabase.Callback() {

                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        seedScope.launch {
                            val dao = getInstance(appContext).componentGuideDao()
                            if (dao.countGuides() == 0) {
                                dao.insertAll(SeedComponentGuides.items)
                            }
                        }
                    }
                })
                .build()
        }
    }
}
