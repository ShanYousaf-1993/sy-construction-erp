package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.model.AppConfigEntity
import com.example.data.model.BoqItemEntity
import com.example.data.model.CashExpenseEntity
import com.example.data.model.LaborLogEntity
import com.example.data.model.MaterialKhataEntity
import com.example.data.model.OfflineSyncQueueEntity
import com.example.data.model.PlotPartnershipEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ErpDao {
    // Projects
    @Query("SELECT * FROM projects ORDER BY projectId ASC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects ORDER BY projectId ASC")
    suspend fun getAllProjects(): List<ProjectEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(project: ProjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProjects(projects: List<ProjectEntity>)

    @Query("DELETE FROM projects WHERE projectId = :id")
    suspend fun deleteProject(id: String)

    @Query("DELETE FROM projects")
    suspend fun clearProjects()

    // Users
    @Query("SELECT * FROM users ORDER BY userId ASC")
    fun observeUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users ORDER BY userId ASC")
    suspend fun getAllUsers(): List<UserEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUsers(users: List<UserEntity>)

    @Query("DELETE FROM users WHERE userId = :id")
    suspend fun deleteUser(id: String)

    @Query("DELETE FROM users")
    suspend fun clearUsers()

    // Cash & Expense Ledger
    @Query("SELECT * FROM cash_expense_ledger ORDER BY date DESC, txnId DESC")
    fun observeLedger(): Flow<List<CashExpenseEntity>>

    @Query("SELECT * FROM cash_expense_ledger ORDER BY date DESC, txnId DESC")
    suspend fun getAllLedger(): List<CashExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLedgerEntry(entry: CashExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLedgerEntries(entries: List<CashExpenseEntity>)

    @Query("DELETE FROM cash_expense_ledger WHERE txnId = :id")
    suspend fun deleteLedgerEntry(id: String)

    @Query("DELETE FROM cash_expense_ledger")
    suspend fun clearLedger()

    // Material Vendor Khata
    @Query("SELECT * FROM material_vendor_khata ORDER BY date DESC, entryId DESC")
    fun observeMaterialKhata(): Flow<List<MaterialKhataEntity>>

    @Query("SELECT * FROM material_vendor_khata ORDER BY date DESC, entryId DESC")
    suspend fun getAllMaterialKhata(): List<MaterialKhataEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMaterialEntry(entry: MaterialKhataEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMaterialEntries(entries: List<MaterialKhataEntity>)

    @Query("DELETE FROM material_vendor_khata WHERE entryId = :id")
    suspend fun deleteMaterialEntry(id: String)

    @Query("DELETE FROM material_vendor_khata")
    suspend fun clearMaterialKhata()

    // Labor & Thekedar Log
    @Query("SELECT * FROM labor_thekedar_log ORDER BY date DESC, logId DESC")
    fun observeLaborLogs(): Flow<List<LaborLogEntity>>

    @Query("SELECT * FROM labor_thekedar_log ORDER BY date DESC, logId DESC")
    suspend fun getAllLaborLogs(): List<LaborLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLaborLog(entry: LaborLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLaborLogs(entries: List<LaborLogEntity>)

    @Query("DELETE FROM labor_thekedar_log WHERE logId = :id")
    suspend fun deleteLaborLog(id: String)

    @Query("DELETE FROM labor_thekedar_log")
    suspend fun clearLaborLogs()

    // BOQ Cost Estimator
    @Query("SELECT * FROM boq_cost_estimator ORDER BY phase ASC, boqId ASC")
    fun observeBoqItems(): Flow<List<BoqItemEntity>>

    @Query("SELECT * FROM boq_cost_estimator ORDER BY phase ASC, boqId ASC")
    suspend fun getAllBoqItems(): List<BoqItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBoqItem(item: BoqItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBoqItems(items: List<BoqItemEntity>)

    @Query("DELETE FROM boq_cost_estimator WHERE boqId = :id")
    suspend fun deleteBoqItem(id: String)

    @Query("DELETE FROM boq_cost_estimator")
    suspend fun clearBoqItems()

    // Plot Partnership Ledger
    @Query("SELECT * FROM plot_partnership_ledger ORDER BY date DESC, recordId DESC")
    fun observePlotLedger(): Flow<List<PlotPartnershipEntity>>

    @Query("SELECT * FROM plot_partnership_ledger ORDER BY date DESC, recordId DESC")
    suspend fun getAllPlotLedger(): List<PlotPartnershipEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlotEntry(entry: PlotPartnershipEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlotEntries(entries: List<PlotPartnershipEntity>)

    @Query("DELETE FROM plot_partnership_ledger WHERE recordId = :id")
    suspend fun deletePlotEntry(id: String)

    @Query("DELETE FROM plot_partnership_ledger")
    suspend fun clearPlotLedger()

    // App Config
    @Query("SELECT * FROM app_config ORDER BY configKey ASC")
    fun observeAppConfig(): Flow<List<AppConfigEntity>>

    @Query("SELECT * FROM app_config ORDER BY configKey ASC")
    suspend fun getAllAppConfig(): List<AppConfigEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppConfigs(configs: List<AppConfigEntity>)

    @Query("DELETE FROM app_config")
    suspend fun clearAppConfig()

    // Offline Sync Queue
    @Query("SELECT * FROM offline_sync_queue ORDER BY queueId ASC")
    fun observeSyncQueue(): Flow<List<OfflineSyncQueueEntity>>

    @Query("SELECT * FROM offline_sync_queue ORDER BY queueId ASC")
    suspend fun getSyncQueue(): List<OfflineSyncQueueEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueueSyncItem(item: OfflineSyncQueueEntity): Long

    @Query("DELETE FROM offline_sync_queue WHERE queueId = :queueId")
    suspend fun deleteSyncItem(queueId: Long)

    @Query("DELETE FROM offline_sync_queue")
    suspend fun clearSyncQueue()

    @Transaction
    suspend fun replaceAllFromCloud(
        appConfig: List<AppConfigEntity>,
        projects: List<ProjectEntity>,
        users: List<UserEntity>,
        ledger: List<CashExpenseEntity>,
        material: List<MaterialKhataEntity>,
        labor: List<LaborLogEntity>,
        boq: List<BoqItemEntity>,
        plot: List<PlotPartnershipEntity>
    ) {
        if (appConfig.isNotEmpty()) {
            clearAppConfig()
            upsertAppConfigs(appConfig)
        }
        clearProjects()
        if (projects.isNotEmpty()) {
            upsertProjects(projects)
        }
        if (users.isNotEmpty()) {
            clearUsers()
            upsertUsers(users)
        }
        clearLedger()
        if (ledger.isNotEmpty()) upsertLedgerEntries(ledger)
        clearMaterialKhata()
        if (material.isNotEmpty()) upsertMaterialEntries(material)
        clearLaborLogs()
        if (labor.isNotEmpty()) upsertLaborLogs(labor)
        clearBoqItems()
        if (boq.isNotEmpty()) upsertBoqItems(boq)
        clearPlotLedger()
        if (plot.isNotEmpty()) upsertPlotEntries(plot)
    }
}
