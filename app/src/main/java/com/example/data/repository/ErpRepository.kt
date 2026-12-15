package com.example.data.repository

import com.example.data.local.ErpDao
import com.example.data.local.ErpSettings
import com.example.data.local.SettingsDataStore
import com.example.data.local.seedStarterDataIfEmpty
import com.example.data.model.AppConfigEntity
import com.example.data.model.BoqItemEntity
import com.example.data.model.CashExpenseEntity
import com.example.data.model.ErpTabs
import com.example.data.model.LaborLogEntity
import com.example.data.model.MaterialKhataEntity
import com.example.data.model.OfflineSyncQueueEntity
import com.example.data.model.PlotPartnershipEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.UserEntity
import com.example.data.remote.GoogleSheetsSyncClient
import com.example.data.remote.NetworkMonitor
import com.example.data.remote.SyncResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ErpRepository(
    private val dao: ErpDao,
    private val settingsStore: SettingsDataStore,
    private val syncClient: GoogleSheetsSyncClient,
    private val networkMonitor: NetworkMonitor
) {
    val appConfig: Flow<List<AppConfigEntity>> = dao.observeAppConfig()
    val projects: Flow<List<ProjectEntity>> = dao.observeProjects()
    val users: Flow<List<UserEntity>> = dao.observeUsers()
    val ledger: Flow<List<CashExpenseEntity>> = dao.observeLedger()
    val materialKhata: Flow<List<MaterialKhataEntity>> = dao.observeMaterialKhata()
    val laborLogs: Flow<List<LaborLogEntity>> = dao.observeLaborLogs()
    val boqItems: Flow<List<BoqItemEntity>> = dao.observeBoqItems()
    val plotLedger: Flow<List<PlotPartnershipEntity>> = dao.observePlotLedger()
    val syncQueue: Flow<List<OfflineSyncQueueEntity>> = dao.observeSyncQueue()
    val settings: Flow<ErpSettings> = settingsStore.settingsFlow
    val isOnline = networkMonitor.isOnline

    suspend fun initializeDatabase() {
        dao.seedStarterDataIfEmpty()
    }

    suspend fun saveGasWebAppUrl(url: String) = settingsStore.saveGasWebAppUrl(url)
    suspend fun setAutoSync(enabled: Boolean) = settingsStore.setAutoSync(enabled)
    suspend fun setActiveProjectId(projectId: String) = settingsStore.setActiveProjectId(projectId)
    suspend fun setLoggedInUserId(userId: String) = settingsStore.setLoggedInUserId(userId)
    suspend fun setThemeMode(mode: String) = settingsStore.setThemeMode(mode)

    fun validateUrl(url: String): String? = syncClient.validateWebAppUrl(url)

    // --- Offline-First Upserts ---

    suspend fun upsertProject(project: ProjectEntity): String {
        val computed = project.copy(
            estGreyCostPkr = project.coveredAreaSqFt * project.greyStructureRatePkr,
            estFinishingCostPkr = project.coveredAreaSqFt * project.finishingRatePkr,
            totalEstBudgetPkr = (project.coveredAreaSqFt * project.greyStructureRatePkr) +
                (project.coveredAreaSqFt * project.finishingRatePkr)
        )
        dao.upsertProject(computed)
        val json = syncClient.moshi.adapter(ProjectEntity::class.java).toJson(computed)
        return enqueueAndTryPush("upsert", ErpTabs.PROJECTS, computed.projectId, json)
    }

    suspend fun upsertUser(user: UserEntity): String {
        dao.upsertUser(user)
        val json = syncClient.moshi.adapter(UserEntity::class.java).toJson(user)
        return enqueueAndTryPush("upsert", ErpTabs.USERS, user.userId, json)
    }

    suspend fun deleteUser(userId: String): String {
        dao.deleteUser(userId)
        return enqueueAndTryPush("delete", ErpTabs.USERS, userId, "{}")
    }

    suspend fun upsertLedger(entry: CashExpenseEntity): String {
        dao.upsertLedgerEntry(entry)
        val json = syncClient.moshi.adapter(CashExpenseEntity::class.java).toJson(entry)
        return enqueueAndTryPush("upsert", ErpTabs.CASH_EXPENSE_LEDGER, entry.txnId, json)
    }

    suspend fun deleteLedger(txnId: String): String {
        dao.deleteLedgerEntry(txnId)
        return enqueueAndTryPush("delete", ErpTabs.CASH_EXPENSE_LEDGER, txnId, "{}")
    }

    suspend fun upsertMaterial(entry: MaterialKhataEntity): String {
        val total = entry.quantity * entry.ratePkr
        val paid = entry.paidAmountPkr.coerceIn(0.0, total)
        val remaining = (total - paid).coerceAtLeast(0.0)
        val status = GoogleSheetsSyncClient.computeKhataStatus(total, paid)
        val computed = entry.copy(
            totalBillPkr = total,
            paidAmountPkr = paid,
            remainingUdhaarPkr = remaining,
            paymentStatus = status
        )
        dao.upsertMaterialEntry(computed)
        val json = syncClient.moshi.adapter(MaterialKhataEntity::class.java).toJson(computed)
        return enqueueAndTryPush("upsert", ErpTabs.MATERIAL_VENDOR_KHATA, computed.entryId, json)
    }

    suspend fun deleteMaterial(entryId: String): String {
        dao.deleteMaterialEntry(entryId)
        return enqueueAndTryPush("delete", ErpTabs.MATERIAL_VENDOR_KHATA, entryId, "{}")
    }

    suspend fun upsertLabor(entry: LaborLogEntity): String {
        val payable = entry.attendanceHazri * entry.dailyRateOrMilestonePkr
        val balance = (payable - entry.paidPkr).coerceAtLeast(0.0)
        val computed = entry.copy(
            totalPayablePkr = payable,
            balancePkr = balance
        )
        dao.upsertLaborLog(computed)
        val json = syncClient.moshi.adapter(LaborLogEntity::class.java).toJson(computed)
        return enqueueAndTryPush("upsert", ErpTabs.LABOR_THEKEDAR_LOG, computed.logId, json)
    }

    suspend fun deleteLabor(logId: String): String {
        dao.deleteLaborLog(logId)
        return enqueueAndTryPush("delete", ErpTabs.LABOR_THEKEDAR_LOG, logId, "{}")
    }

    suspend fun upsertBoq(item: BoqItemEntity): String {
        val budgeted = item.estimatedQty * item.estimatedRatePkr
        val variance = budgeted - item.actualSpentPkr
        val computed = item.copy(
            budgetedCostPkr = budgeted,
            variancePkr = variance
        )
        dao.upsertBoqItem(computed)
        val json = syncClient.moshi.adapter(BoqItemEntity::class.java).toJson(computed)
        return enqueueAndTryPush("upsert", ErpTabs.BOQ_COST_ESTIMATOR, computed.boqId, json)
    }

    suspend fun deleteBoq(boqId: String): String {
        dao.deleteBoqItem(boqId)
        return enqueueAndTryPush("delete", ErpTabs.BOQ_COST_ESTIMATOR, boqId, "{}")
    }

    suspend fun upsertPlot(entry: PlotPartnershipEntity): String {
        dao.upsertPlotEntry(entry)
        val json = syncClient.moshi.adapter(PlotPartnershipEntity::class.java).toJson(entry)
        return enqueueAndTryPush("upsert", ErpTabs.PLOT_PARTNERSHIP_LEDGER, entry.recordId, json)
    }

    suspend fun deletePlot(recordId: String): String {
        dao.deletePlotEntry(recordId)
        return enqueueAndTryPush("delete", ErpTabs.PLOT_PARTNERSHIP_LEDGER, recordId, "{}")
    }

    // --- Queue & Two-Way Sync Engine ---

    private suspend fun enqueueAndTryPush(
        action: String,
        tab: String,
        recordId: String,
        payloadJson: String
    ): String {
        val queueId = dao.enqueueSyncItem(
            OfflineSyncQueueEntity(
                action = action,
                tabName = tab,
                recordId = recordId,
                payloadJson = payloadJson
            )
        )

        val currentSettings = settingsStore.settingsFlow.first()
        if (currentSettings.gasWebAppUrl.isBlank()) {
            return "Saved locally (Offline Queue)"
        }
        if (!currentSettings.autoSync || !networkMonitor.checkCurrentConnectivity()) {
            return "Saved offline — queued for Google Sheets sync"
        }

        val pushResult = if (action == "upsert") {
            syncClient.postUpsert(currentSettings.gasWebAppUrl, tab, payloadJson)
        } else {
            syncClient.postDelete(currentSettings.gasWebAppUrl, tab, recordId)
        }

        return when (pushResult) {
            is SyncResult.Success -> {
                dao.deleteSyncItem(queueId)
                settingsStore.setLastSyncedAt(nowStamp())
                "Saved & synced to Google Sheets"
            }
            is SyncResult.Error -> {
                "Saved locally (Queued: ${pushResult.message})"
            }
        }
    }

    /**
     * Full Two-Way Sync:
     * 1. Flushes any queued offline changes (bulkSync for upserts + individual deletes).
     * 2. Pulls latest sheets snapshot via GET ?action=syncAll and updates Room.
     */
    suspend fun syncNow(): SyncResult<String> {
        val currentSettings = settingsStore.settingsFlow.first()
        val url = currentSettings.gasWebAppUrl.trim()
        if (url.isBlank()) {
            return SyncResult.Error("Paste your Google Apps Script Web App URL in Admin Settings first.")
        }
        if (!networkMonitor.checkCurrentConnectivity()) {
            return SyncResult.Error("No internet connection. Changes remain safe in Offline Queue.")
        }

        val queuedItems = dao.getSyncQueue()
        var pushedCount = 0

        if (queuedItems.isNotEmpty()) {
            // Group upserts into bulkSync payload by tab name
            val upserts = queuedItems.filter { it.action == "upsert" }
            val deletes = queuedItems.filter { it.action == "delete" }

            if (upserts.isNotEmpty()) {
                val bulkData = JSONObject()
                upserts.groupBy { it.tabName }.forEach { (tab, items) ->
                    val arr = JSONArray()
                    items.forEach { arr.put(JSONObject(it.payloadJson)) }
                    bulkData.put(tab, arr)
                }
                when (val bulkRes = syncClient.postBulkSync(url, bulkData)) {
                    is SyncResult.Success -> {
                        upserts.forEach { dao.deleteSyncItem(it.queueId) }
                        pushedCount += upserts.size
                    }
                    is SyncResult.Error -> {
                        // Fallback to individual upsert POSTs if script handles upsert but not bulkSync
                        for (item in upserts) {
                            when (val singleRes = syncClient.postUpsert(url, item.tabName, item.payloadJson)) {
                                is SyncResult.Success -> {
                                    dao.deleteSyncItem(item.queueId)
                                    pushedCount++
                                }
                                is SyncResult.Error -> {
                                    return SyncResult.Error("Queue flush failed: ${singleRes.message}")
                                }
                            }
                        }
                    }
                }
            }

            for (del in deletes) {
                when (val delRes = syncClient.postDelete(url, del.tabName, del.recordId)) {
                    is SyncResult.Success -> {
                        dao.deleteSyncItem(del.queueId)
                        pushedCount++
                    }
                    is SyncResult.Error -> {
                        return SyncResult.Error("Delete sync failed: ${delRes.message}")
                    }
                }
            }
        }

        // Now pull full sheet state via GET ?action=syncAll
        return when (val pullRes = syncClient.fetchAll(url)) {
            is SyncResult.Success -> {
                val payload = pullRes.data
                dao.replaceAllFromCloud(
                    appConfig = payload.appConfig,
                    projects = payload.projects,
                    users = payload.users,
                    ledger = payload.ledger,
                    material = payload.materialKhata,
                    labor = payload.laborLogs,
                    boq = payload.boqItems,
                    plot = payload.plotLedger
                )
                if (payload.projects.isEmpty()) {
                    settingsStore.setActiveProjectId("")
                } else if (payload.projects.none { it.projectId == currentSettings.activeProjectId }) {
                    settingsStore.setActiveProjectId(payload.projects.first().projectId)
                }
                val ts = nowStamp()
                settingsStore.setLastSyncedAt(ts)
                val msg = if (pushedCount > 0) {
                    "Synced $pushedCount queued changes & refreshed Google Sheets ($ts)"
                } else {
                    "Refreshed all tabs from Google Sheets ($ts)"
                }
                SyncResult.Success(msg)
            }
            is SyncResult.Error -> SyncResult.Error(pullRes.message)
        }
    }

    private fun nowStamp(): String {
        return SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date())
    }
}
