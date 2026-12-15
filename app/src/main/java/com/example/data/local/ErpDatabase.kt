package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AppConfigEntity
import com.example.data.model.BoqItemEntity
import com.example.data.model.CashExpenseEntity
import com.example.data.model.LaborLogEntity
import com.example.data.model.MaterialKhataEntity
import com.example.data.model.OfflineSyncQueueEntity
import com.example.data.model.PlotPartnershipEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.StarterData
import com.example.data.model.UserEntity

@Database(
    entities = [
        AppConfigEntity::class,
        ProjectEntity::class,
        UserEntity::class,
        CashExpenseEntity::class,
        MaterialKhataEntity::class,
        LaborLogEntity::class,
        BoqItemEntity::class,
        PlotPartnershipEntity::class,
        OfflineSyncQueueEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class ErpDatabase : RoomDatabase() {
    abstract fun erpDao(): ErpDao

    companion object {
        @Volatile
        private var INSTANCE: ErpDatabase? = null

        fun getInstance(context: Context): ErpDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ErpDatabase::class.java,
                    "sy_construction_erp.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

/**
 * Only seeds minimal offline fallback App_Config & Admin User if the database is brand new
 * before the first live Google Sheets sync completes. Never seeds fake sample projects or ledgers.
 */
suspend fun ErpDao.seedStarterDataIfEmpty() {
    if (getAllAppConfig().isEmpty()) {
        upsertAppConfigs(StarterData.appConfig)
    }
    if (getAllUsers().isEmpty()) {
        upsertUsers(StarterData.users)
    }
}
