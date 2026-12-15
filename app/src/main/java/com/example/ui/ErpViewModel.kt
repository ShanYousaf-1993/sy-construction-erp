package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.local.ErpDatabase
import com.example.data.local.ErpSettings
import com.example.data.local.SettingsDataStore
import com.example.data.model.AppConfigEntity
import com.example.data.model.BoqItemEntity
import com.example.data.model.CashExpenseEntity
import com.example.data.model.ErpConstants
import com.example.data.model.ErpReleaseDefaults
import com.example.data.model.ErpRoles
import com.example.data.model.ErpUserStatuses
import com.example.data.model.LaborLogEntity
import com.example.data.model.MaterialKhataEntity
import com.example.data.model.PlotPartnershipEntity
import com.example.data.model.PkrFormatter
import com.example.data.model.ProjectEntity
import com.example.data.model.UserEntity
import com.example.data.remote.GoogleSheetsSyncClient
import com.example.data.remote.NetworkMonitor
import com.example.data.remote.SyncResult
import com.example.data.repository.ErpRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.max

enum class ErpNavTab(val label: String, val urduSub: String) {
    DASHBOARD("Dashboard", "Khulasa"),
    LEDGER("Ledger", "Roznamcha"),
    KHATA("Khata", "Material Udhaar"),
    LABOR("Labor", "Hazri & Thekedar"),
    BOQ_PLOT("BOQ & Plot", "Takhmina")
}

data class AccountBreakdown(
    val inflow: Double = 0.0,
    val outflow: Double = 0.0
) {
    val net: Double get() = inflow - outflow
}

data class CategoryExpenseRow(
    val category: String,
    val amount: Double,
    val percentage: Double,
    val colorIndex: Int
)

data class ComputedBoqItem(
    val entity: BoqItemEntity,
    val actualSpentPkr: Double,
    val variancePkr: Double,
    val computedStatus: String
)

data class AppUpdateInfo(
    val currentVersion: String = BuildConfig.VERSION_NAME,
    val versionCode: Int = BuildConfig.VERSION_CODE,
    val latestVersion: String = BuildConfig.VERSION_NAME,
    val minSupportedVersion: String = BuildConfig.VERSION_NAME,
    val forceUpdateFlag: Boolean = false,
    val releaseNotes: String = "",
    val downloadUrl: String = ErpReleaseDefaults.DEFAULT_APK_DOWNLOAD_URL,
    val lastUpdated: String = "",
    val isUpdateAvailable: Boolean = false,
    val isForceUpdateRequired: Boolean = false
)

data class ErpUiState(
    val isReady: Boolean = false,
    val currentUser: UserEntity? = null,
    val isAdmin: Boolean = false,
    val visibleProjects: List<ProjectEntity> = emptyList(),
    val allProjects: List<ProjectEntity> = emptyList(),
    val activeProject: ProjectEntity? = null,
    val users: List<UserEntity> = emptyList(),
    val pendingUsers: List<UserEntity> = emptyList(),
    val appUpdateInfo: AppUpdateInfo = AppUpdateInfo(),
    val projectLedger: List<CashExpenseEntity> = emptyList(),
    val pendingApprovals: List<CashExpenseEntity> = emptyList(),
    val projectMaterialKhata: List<MaterialKhataEntity> = emptyList(),
    val projectLaborLogs: List<LaborLogEntity> = emptyList(),
    val projectBoqItems: List<ComputedBoqItem> = emptyList(),
    val projectPlotLedger: List<PlotPartnershipEntity> = emptyList(),
    // Dashboard KPIs
    val totalCashIn: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val netCashflow: Double = 0.0,
    val bankBreakdown: AccountBreakdown = AccountBreakdown(),
    val cashOnHandBreakdown: AccountBreakdown = AccountBreakdown(),
    val categoryBreakdown: List<CategoryExpenseRow> = emptyList(),
    // Material & Labor Summaries
    val totalMaterialBilled: Double = 0.0,
    val totalMaterialPaid: Double = 0.0,
    val totalMaterialUdhaar: Double = 0.0,
    val totalLaborPayable: Double = 0.0,
    val totalLaborPaid: Double = 0.0,
    val totalLaborBalance: Double = 0.0,
    // Sync & Navigation
    val settings: ErpSettings = ErpSettings(),
    val isOnline: Boolean = true,
    val queuedSyncCount: Int = 0,
    val isSyncing: Boolean = false,
    val selectedTab: ErpNavTab = ErpNavTab.DASHBOARD,
    val snackbarMessage: String? = null,
    val loginError: String? = null,
    val signUpNotice: String? = null
)

class ErpViewModel(application: Application) : AndroidViewModel(application) {
    private val db = ErpDatabase.getInstance(application)
    private val settingsStore = SettingsDataStore(application)
    private val syncClient = GoogleSheetsSyncClient()
    private val networkMonitor = NetworkMonitor(application)
    private val repository = ErpRepository(db.erpDao(), settingsStore, syncClient, networkMonitor)

    private val _selectedTab = MutableStateFlow(ErpNavTab.DASHBOARD)
    private val _isSyncing = MutableStateFlow(false)
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    private val _loginError = MutableStateFlow<String?>(null)
    private val _signUpNotice = MutableStateFlow<String?>(null)
    private val _isReady = MutableStateFlow(false)

    private data class CoreDbBundle(
        val projects: List<ProjectEntity>,
        val users: List<UserEntity>,
        val ledger: List<CashExpenseEntity>,
        val material: List<MaterialKhataEntity>,
        val labor: List<LaborLogEntity>
    )

    private data class AuxDbBundle(
        val appConfig: List<AppConfigEntity>,
        val boq: List<BoqItemEntity>,
        val plot: List<PlotPartnershipEntity>,
        val queueSize: Int,
        val settings: ErpSettings,
        val isOnline: Boolean
    )

    private data class UiMetaBundle(
        val isReady: Boolean,
        val selectedTab: ErpNavTab,
        val isSyncing: Boolean,
        val snackbar: String?,
        val loginError: String?,
        val signUpNotice: String?
    )

    private val coreFlow = combine(
        repository.projects,
        repository.users,
        repository.ledger,
        repository.materialKhata,
        repository.laborLogs
    ) { projects, users, ledger, material, labor ->
        CoreDbBundle(projects, users, ledger, material, labor)
    }

    private val auxFlow = combine(
        repository.appConfig,
        combine(repository.boqItems, repository.plotLedger, repository.syncQueue) { boq, plot, queue ->
            Triple(boq, plot, queue.size)
        },
        repository.settings,
        repository.isOnline
    ) { appConfig, triple, settings, isOnline ->
        AuxDbBundle(appConfig, triple.first, triple.second, triple.third, settings, isOnline)
    }

    private val metaFlow = combine(
        _isReady,
        _selectedTab,
        _isSyncing,
        combine(_snackbarMessage, _loginError, _signUpNotice) { snack, err, notice ->
            Triple(snack, err, notice)
        }
    ) { ready, tab, syncing, msgs ->
        UiMetaBundle(ready, tab, syncing, msgs.first, msgs.second, msgs.third)
    }

    val uiState: StateFlow<ErpUiState> = combine(coreFlow, auxFlow, metaFlow) { core, aux, meta ->
        val currentUser = core.users.firstOrNull {
            it.userId == aux.settings.loggedInUserId && ErpUserStatuses.isActive(it.status)
        }
        val isAdmin = ErpRoles.isPrivileged(currentUser?.role)
        val pendingUsers = if (isAdmin) {
            core.users.filter { ErpUserStatuses.isPending(it.status) }
        } else {
            emptyList()
        }

        val visibleProjects = when {
            currentUser == null -> core.projects
            isAdmin || currentUser.assignedProjectId.equals("ALL", ignoreCase = true) -> core.projects
            else -> core.projects.filter { it.projectId == currentUser.assignedProjectId }
        }

        val activeProject = visibleProjects.firstOrNull { it.projectId == aux.settings.activeProjectId }
            ?: visibleProjects.firstOrNull()
        val activeProjectId = activeProject?.projectId.orEmpty()

        val projectLedger = core.ledger.filter { it.projectId == activeProjectId }
        val pendingApprovals = projectLedger.filter { it.approvalStatus.equals("Pending", ignoreCase = true) }

        val cashInList = projectLedger.filter { it.type.equals("Cash In", ignoreCase = true) }
        val expenseList = projectLedger.filter { it.type.equals("Expense", ignoreCase = true) }

        val totalCashIn = cashInList.sumOf { it.amountPkr }
        val totalExpenses = expenseList.sumOf { it.amountPkr }
        val netCashflow = totalCashIn - totalExpenses

        val bankIn = cashInList.filter { it.paymentAccount.equals("Bank Account", ignoreCase = true) }
            .sumOf { it.amountPkr }
        val bankOut = expenseList.filter { it.paymentAccount.equals("Bank Account", ignoreCase = true) }
            .sumOf { it.amountPkr }
        val cashInHand = cashInList.filter { it.paymentAccount.equals("Cash on Hand", ignoreCase = true) }
            .sumOf { it.amountPkr }
        val cashOutHand = expenseList.filter { it.paymentAccount.equals("Cash on Hand", ignoreCase = true) }
            .sumOf { it.amountPkr }

        val categoryBreakdown = ErpConstants.EXPENSE_CATEGORIES.mapIndexed { idx, cat ->
            val sum = expenseList.filter { it.category.equals(cat, ignoreCase = true) }
                .sumOf { it.amountPkr }
            val pct = if (totalExpenses > 0.0) (sum / totalExpenses) * 100.0 else 0.0
            CategoryExpenseRow(cat, sum, pct, idx)
        }

        val projectMaterial = core.material.filter { it.projectId == activeProjectId }
        val projectLabor = core.labor.filter { it.projectId == activeProjectId }

        val computedBoq = aux.boq.filter { it.projectId == activeProjectId }.map { item ->
            val actualSpent = expenseList
                .filter { it.category.equals(item.categoryHead, ignoreCase = true) }
                .sumOf { it.amountPkr }
            val variance = item.budgetedCostPkr - actualSpent
            val derivedStatus = when {
                actualSpent <= 0.0 -> "Upcoming"
                variance < 0.0 -> "Over Budget"
                actualSpent >= item.budgetedCostPkr * 0.90 -> "Near Limit"
                else -> "On Track"
            }
            ComputedBoqItem(
                entity = item,
                actualSpentPkr = actualSpent,
                variancePkr = variance,
                computedStatus = derivedStatus
            )
        }

        val projectPlot = if (isAdmin) {
            aux.plot.filter { it.projectId == activeProjectId }
        } else {
            emptyList()
        }

        val cfgMap = aux.appConfig.associate { it.configKey to it.configValue }
        val latestVer = cfgMap["Latest_Version"].orEmpty().ifBlank { BuildConfig.VERSION_NAME }
        val minVer = cfgMap["Min_Supported_Version"].orEmpty().ifBlank { BuildConfig.VERSION_NAME }
        val forceFlag = cfgMap["Force_Update"].equals("true", ignoreCase = true)
        val hasNewer = isVersionGreater(latestVer, BuildConfig.VERSION_NAME)
        val belowMin = isVersionGreater(minVer, BuildConfig.VERSION_NAME)
        val downloadUrl = cfgMap["APK_Or_PWA_Download_URL"].orEmpty()
            .ifBlank { ErpReleaseDefaults.DEFAULT_APK_DOWNLOAD_URL }
        val appUpdateInfo = AppUpdateInfo(
            currentVersion = BuildConfig.VERSION_NAME,
            versionCode = BuildConfig.VERSION_CODE,
            latestVersion = latestVer,
            minSupportedVersion = minVer,
            forceUpdateFlag = forceFlag,
            releaseNotes = cfgMap["Release_Notes"].orEmpty(),
            downloadUrl = downloadUrl,
            lastUpdated = cfgMap["Last_Updated"].orEmpty(),
            isUpdateAvailable = hasNewer,
            isForceUpdateRequired = belowMin || (forceFlag && hasNewer)
        )

        ErpUiState(
            isReady = meta.isReady,
            currentUser = currentUser,
            isAdmin = isAdmin,
            visibleProjects = visibleProjects,
            allProjects = core.projects,
            activeProject = activeProject,
            users = core.users,
            pendingUsers = pendingUsers,
            appUpdateInfo = appUpdateInfo,
            projectLedger = projectLedger,
            pendingApprovals = pendingApprovals,
            projectMaterialKhata = projectMaterial,
            projectLaborLogs = projectLabor,
            projectBoqItems = computedBoq,
            projectPlotLedger = projectPlot,
            totalCashIn = totalCashIn,
            totalExpenses = totalExpenses,
            netCashflow = netCashflow,
            bankBreakdown = AccountBreakdown(bankIn, bankOut),
            cashOnHandBreakdown = AccountBreakdown(cashInHand, cashOutHand),
            categoryBreakdown = categoryBreakdown,
            totalMaterialBilled = projectMaterial.sumOf { it.totalBillPkr },
            totalMaterialPaid = projectMaterial.sumOf { it.paidAmountPkr },
            totalMaterialUdhaar = projectMaterial.sumOf { it.remainingUdhaarPkr },
            totalLaborPayable = projectLabor.sumOf { it.totalPayablePkr },
            totalLaborPaid = projectLabor.sumOf { it.paidPkr },
            totalLaborBalance = projectLabor.sumOf { it.balancePkr },
            settings = aux.settings,
            isOnline = aux.isOnline,
            queuedSyncCount = aux.queueSize,
            isSyncing = meta.isSyncing,
            selectedTab = meta.selectedTab,
            snackbarMessage = meta.snackbar,
            loginError = meta.loginError,
            signUpNotice = meta.signUpNotice
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ErpUiState()
    )

    init {
        viewModelScope.launch {
            repository.initializeDatabase()
            _isReady.value = true
            // Automatically sync with live Google Sheet database on app startup
            if (networkMonitor.checkCurrentConnectivity()) {
                _isSyncing.value = true
                when (val res = repository.syncNow()) {
                    is SyncResult.Success -> _snackbarMessage.value = res.data
                    is SyncResult.Error -> { /* Stay cleanly in offline mode using Room data */ }
                }
                _isSyncing.value = false
            }
        }
    }

    private fun isVersionGreater(remote: String, local: String): Boolean {
        val rParts = remote.split(".").map { it.trim().toIntOrNull() ?: 0 }
        val lParts = local.split(".").map { it.trim().toIntOrNull() ?: 0 }
        val len = max(rParts.size, lParts.size)
        for (i in 0 until len) {
            val rv = rParts.getOrElse(i) { 0 }
            val lv = lParts.getOrElse(i) { 0 }
            if (rv != lv) return rv > lv
        }
        return false
    }

    fun selectTab(tab: ErpNavTab) {
        _selectedTab.value = tab
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun clearLoginError() {
        _loginError.value = null
        _signUpNotice.value = null
    }

    fun toggleThemeMode() {
        val current = uiState.value.settings.themeMode
        val next = if (current == "dark") "light" else "dark"
        setThemeMode(next)
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    private fun normalizePhone(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.startsWith("92") && digits.length >= 12 -> digits.takeLast(10)
            digits.startsWith("0") && digits.length >= 11 -> digits.takeLast(10)
            digits.length > 10 -> digits.takeLast(10)
            else -> digits
        }
    }

    /**
     * Authenticates both Admin/Owner and Site Staff using Name + Phone Number + PIN Code
     * strictly verified against the Google Sheet Users table (Status must be Active).
     */
    fun loginWithCredentials(name: String, phone: String, pin: String) {
        val cleanName = name.trim()
        val cleanPhone = normalizePhone(phone)
        val cleanPin = pin.trim()

        if (cleanName.length < 2) {
            _loginError.value = "Please enter your full name."
            return
        }
        if (cleanPhone.length < 10) {
            _loginError.value = "Please enter a valid mobile number (e.g. 03234817434)."
            return
        }
        if (cleanPin.length < 4) {
            _loginError.value = "Please enter your 4 to 6 digit PIN code."
            return
        }

        val matched = uiState.value.users.firstOrNull { user ->
            normalizePhone(user.phone) == cleanPhone &&
                user.pin.trim() == cleanPin &&
                user.name.trim().equals(cleanName, ignoreCase = true)
        }

        if (matched == null) {
            _loginError.value = "Invalid name, phone number, or PIN. Please check your account details or tap Sync."
            return
        }

        if (ErpUserStatuses.isPending(matched.status)) {
            _loginError.value = "Account pending approval. Please wait for the Admin/Owner to activate your account."
            return
        }

        if (!ErpUserStatuses.isActive(matched.status)) {
            _loginError.value = "Account inactive. Please contact the Admin/Owner to restore access."
            return
        }

        viewModelScope.launch {
            _loginError.value = null
            _signUpNotice.value = null
            repository.setLoggedInUserId(matched.userId)
            if (!ErpRoles.isPrivileged(matched.role) &&
                !matched.assignedProjectId.equals("ALL", ignoreCase = true) &&
                matched.assignedProjectId.isNotBlank()
            ) {
                repository.setActiveProjectId(matched.assignedProjectId)
            }
            _selectedTab.value = ErpNavTab.DASHBOARD
            if (networkMonitor.checkCurrentConnectivity() && !_isSyncing.value) {
                _isSyncing.value = true
                repository.syncNow()
                _isSyncing.value = false
            }
        }
    }

    /**
     * Registers a new team member with Name, Phone Number, and PIN Code.
     * Saved to Google Sheet Users tab with Status = "Pending" until Owner/Admin tags Role & activates.
     */
    fun signUpUser(name: String, phone: String, pin: String, confirmPin: String) {
        val cleanName = name.trim()
        val cleanPhone = normalizePhone(phone)
        val cleanPin = pin.trim()

        if (cleanName.length < 2) {
            _loginError.value = "Please enter your full name."
            return
        }
        if (cleanPhone.length < 10) {
            _loginError.value = "Please enter a valid mobile number (10–11 digits)."
            return
        }
        if (cleanPin.length < 4) {
            _loginError.value = "Please choose a PIN code of at least 4 digits."
            return
        }
        if (cleanPin != confirmPin.trim()) {
            _loginError.value = "PIN and Confirm PIN do not match."
            return
        }

        val duplicate = uiState.value.users.firstOrNull {
            normalizePhone(it.phone) == cleanPhone
        }
        if (duplicate != null) {
            _loginError.value = "This phone number is already registered (${duplicate.status}). Please sign in."
            return
        }

        viewModelScope.launch {
            _loginError.value = null
            val formattedPhone = if (cleanPhone.length == 10 && cleanPhone.startsWith("3")) {
                "0$cleanPhone"
            } else {
                phone.trim()
            }
            val newId = nextId("USR", uiState.value.users.map { it.userId }, 1, 3)
            val newUser = UserEntity(
                userId = newId,
                name = cleanName,
                phone = formattedPhone,
                role = ErpRoles.SITE_SUPERVISOR,
                pin = cleanPin,
                assignedProjectId = uiState.value.allProjects.firstOrNull()?.projectId ?: "ALL",
                status = ErpUserStatuses.PENDING
            )
            val syncMsg = repository.upsertUser(newUser)
            _signUpNotice.value =
                "Account created ($newId) with status Pending ($syncMsg). Once the Owner/Admin activates your role, you can sign in."
        }
    }

    fun approveUserWithRole(user: UserEntity, role: String, status: String, assignedProjectId: String) {
        if (!uiState.value.isAdmin) return
        viewModelScope.launch {
            val updated = user.copy(
                role = role,
                status = status,
                assignedProjectId = if (ErpRoles.isPrivileged(role)) "ALL" else assignedProjectId
            )
            val msg = repository.upsertUser(updated)
            _snackbarMessage.value = "${user.name} -> $role ($status) · $msg"
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.setLoggedInUserId("")
            _selectedTab.value = ErpNavTab.DASHBOARD
        }
    }

    fun checkForUpdates() {
        if (_isSyncing.value) return
        viewModelScope.launch {
            _isSyncing.value = true
            when (val res = repository.syncNow()) {
                is SyncResult.Success -> {
                    val info = uiState.value.appUpdateInfo
                    _snackbarMessage.value = if (info.isUpdateAvailable) {
                        "New version v${info.latestVersion} available!"
                    } else {
                        "You are on the latest version (v${info.currentVersion})"
                    }
                }
                is SyncResult.Error -> _snackbarMessage.value = res.message
            }
            _isSyncing.value = false
        }
    }

    fun switchProject(projectId: String) {
        val state = uiState.value
        if (!state.isAdmin && state.currentUser?.assignedProjectId != "ALL" &&
            state.currentUser?.assignedProjectId != projectId
        ) {
            return
        }
        viewModelScope.launch {
            repository.setActiveProjectId(projectId)
        }
    }

    // --- Admin Settings & Google Sheets Sync ---

    fun saveSyncSettings(url: String, autoSync: Boolean) {
        val trimmed = url.trim()
        if (trimmed.isNotEmpty()) {
            val err = repository.validateUrl(trimmed)
            if (err != null) {
                _snackbarMessage.value = err
                return
            }
        }
        viewModelScope.launch {
            repository.saveGasWebAppUrl(trimmed)
            repository.setAutoSync(autoSync)
            _snackbarMessage.value = "Sync settings saved"
        }
    }

    fun toggleAutoSync(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAutoSync(enabled)
        }
    }

    fun syncNow() {
        if (_isSyncing.value) return
        viewModelScope.launch {
            _isSyncing.value = true
            when (val res = repository.syncNow()) {
                is SyncResult.Success -> _snackbarMessage.value = res.data
                is SyncResult.Error -> _snackbarMessage.value = res.message
            }
            _isSyncing.value = false
        }
    }

    // --- Projects (Admin Only) ---

    fun saveProject(
        existingId: String?,
        name: String,
        location: String,
        marla: Double,
        coveredAreaSqFt: Double,
        greyRate: Double,
        finishingRate: Double,
        status: String
    ) {
        if (!uiState.value.isAdmin) return
        viewModelScope.launch {
            val id = existingId ?: nextId("PRJ", uiState.value.allProjects.map { it.projectId }, 1, 3)
            val entity = ProjectEntity(
                projectId = id,
                projectName = name.trim(),
                location = location.trim(),
                plotSizeMarla = marla,
                coveredAreaSqFt = coveredAreaSqFt,
                greyStructureRatePkr = greyRate,
                finishingRatePkr = finishingRate,
                status = status,
                startDate = PkrFormatter.todayIso()
            )
            val msg = repository.upsertProject(entity)
            repository.setActiveProjectId(id)
            _snackbarMessage.value = "Project $id saved — $msg"
        }
    }

    // --- Users (Admin Only) ---

    fun saveUser(
        existingId: String?,
        name: String,
        phone: String,
        role: String,
        pin: String,
        assignedProjectId: String,
        status: String
    ) {
        if (!uiState.value.isAdmin) return
        viewModelScope.launch {
            val id = existingId ?: nextId("USR", uiState.value.users.map { it.userId }, 1, 3)
            val user = UserEntity(
                userId = id,
                name = name.trim(),
                phone = phone.trim(),
                role = role,
                pin = pin.trim(),
                assignedProjectId = if (ErpRoles.isPrivileged(role)) "ALL" else assignedProjectId,
                status = status
            )
            val msg = repository.upsertUser(user)
            _snackbarMessage.value = "User ${user.name} saved — $msg"
        }
    }

    fun deleteUser(userId: String) {
        if (!uiState.value.isAdmin) return
        if (userId == uiState.value.currentUser?.userId) {
            _snackbarMessage.value = "Cannot delete currently logged-in Admin."
            return
        }
        viewModelScope.launch {
            val msg = repository.deleteUser(userId)
            _snackbarMessage.value = "User deleted — $msg"
        }
    }

    // --- Cash & Expense Ledger ---

    fun saveLedgerEntry(
        existingTxnId: String?,
        date: String,
        type: String,
        category: String,
        description: String,
        paymentAccount: String,
        paymentMode: String,
        amountPkr: Double,
        vendorNotes: String
    ) {
        val state = uiState.value
        val projectId = state.activeProject?.projectId ?: run {
            _snackbarMessage.value = "Create a project first before logging transactions."
            return
        }
        val user = state.currentUser ?: return
        viewModelScope.launch {
            val allLedgerIds = db.erpDao().getAllLedger().map { it.txnId }
            val txnId = existingTxnId ?: nextId("TXN", allLedgerIds, 1001, 4)
            val approvalStatus = if (state.isAdmin) "Approved" else "Pending"
            val entry = CashExpenseEntity(
                txnId = txnId,
                date = date.ifBlank { PkrFormatter.todayIso() },
                projectId = projectId,
                type = type,
                category = category,
                description = description.trim(),
                paymentAccount = paymentAccount,
                paymentMode = paymentMode,
                amountPkr = amountPkr,
                vendorNotes = vendorNotes.trim(),
                loggedBy = user.name,
                approvalStatus = approvalStatus
            )
            val msg = repository.upsertLedger(entry)
            _snackbarMessage.value = "$txnId logged — $msg"
        }
    }

    fun approveLedgerEntry(entry: CashExpenseEntity) {
        if (!uiState.value.isAdmin) return
        viewModelScope.launch {
            val msg = repository.upsertLedger(entry.copy(approvalStatus = "Approved"))
            _snackbarMessage.value = "${entry.txnId} Approved — $msg"
        }
    }

    fun deleteLedgerEntry(txnId: String) {
        if (!uiState.value.isAdmin) return
        viewModelScope.launch {
            val msg = repository.deleteLedger(txnId)
            _snackbarMessage.value = "$txnId deleted — $msg"
        }
    }

    // --- Material Vendor Khata ---

    fun saveMaterialEntry(
        existingEntryId: String?,
        date: String,
        supplierName: String,
        materialItem: String,
        quantity: Double,
        unit: String,
        ratePkr: Double,
        paidAmountPkr: Double,
        notes: String
    ) {
        val projectId = uiState.value.activeProject?.projectId ?: run {
            _snackbarMessage.value = "Create a project first before logging material deliveries."
            return
        }
        viewModelScope.launch {
            val allIds = db.erpDao().getAllMaterialKhata().map { it.entryId }
            val entryId = existingEntryId ?: nextId("MAT", allIds, 101, 3)
            val total = quantity * ratePkr
            val status = GoogleSheetsSyncClient.computeKhataStatus(total, paidAmountPkr)
            val entry = MaterialKhataEntity(
                entryId = entryId,
                date = date.ifBlank { PkrFormatter.todayIso() },
                projectId = projectId,
                supplierName = supplierName.trim(),
                materialItem = materialItem.trim(),
                quantity = quantity,
                unit = unit,
                ratePkr = ratePkr,
                totalBillPkr = total,
                paidAmountPkr = paidAmountPkr,
                remainingUdhaarPkr = (total - paidAmountPkr).coerceAtLeast(0.0),
                paymentStatus = status,
                notes = notes.trim()
            )
            val msg = repository.upsertMaterial(entry)
            _snackbarMessage.value = "$entryId saved — $msg"
        }
    }

    fun recordUdhaarPayment(
        entry: MaterialKhataEntity,
        additionalPaymentPkr: Double,
        alsoLogLedgerExpense: Boolean,
        paymentAccount: String,
        paymentMode: String,
        expenseCategory: String
    ) {
        if (additionalPaymentPkr <= 0.0) return
        val state = uiState.value
        val user = state.currentUser ?: return
        viewModelScope.launch {
            val newPaid = (entry.paidAmountPkr + additionalPaymentPkr).coerceAtMost(entry.totalBillPkr)
            val updated = entry.copy(
                paidAmountPkr = newPaid,
                remainingUdhaarPkr = (entry.totalBillPkr - newPaid).coerceAtLeast(0.0),
                paymentStatus = GoogleSheetsSyncClient.computeKhataStatus(entry.totalBillPkr, newPaid)
            )
            repository.upsertMaterial(updated)

            if (alsoLogLedgerExpense) {
                val allLedgerIds = db.erpDao().getAllLedger().map { it.txnId }
                val txnId = nextId("TXN", allLedgerIds, 1001, 4)
                val ledgerItem = CashExpenseEntity(
                    txnId = txnId,
                    date = PkrFormatter.todayIso(),
                    projectId = entry.projectId,
                    type = "Expense",
                    category = expenseCategory,
                    description = "Udhaar Payment: ${entry.supplierName} (${entry.materialItem})",
                    paymentAccount = paymentAccount,
                    paymentMode = paymentMode,
                    amountPkr = additionalPaymentPkr,
                    vendorNotes = "Ref ${entry.entryId} — Khata Udhaar Settlement",
                    loggedBy = user.name,
                    approvalStatus = if (state.isAdmin) "Approved" else "Pending"
                )
                repository.upsertLedger(ledgerItem)
                _snackbarMessage.value = "Paid ${PkrFormatter.format(additionalPaymentPkr)} & logged $txnId"
            } else {
                _snackbarMessage.value = "Udhaar payment ${PkrFormatter.format(additionalPaymentPkr)} recorded"
            }
        }
    }

    fun deleteMaterialEntry(entryId: String) {
        if (!uiState.value.isAdmin) return
        viewModelScope.launch {
            val msg = repository.deleteMaterial(entryId)
            _snackbarMessage.value = "$entryId deleted — $msg"
        }
    }

    // --- Labor & Thekedar Log ---

    fun saveLaborLog(
        existingLogId: String?,
        date: String,
        workerName: String,
        roleType: String,
        hazri: Double,
        rateOrMilestone: Double,
        paidPkr: Double,
        workDescription: String
    ) {
        val projectId = uiState.value.activeProject?.projectId ?: run {
            _snackbarMessage.value = "Create a project first before logging labor attendance."
            return
        }
        viewModelScope.launch {
            val allIds = db.erpDao().getAllLaborLogs().map { it.logId }
            val logId = existingLogId ?: nextId("LAB", allIds, 101, 3)
            val payable = hazri * rateOrMilestone
            val entry = LaborLogEntity(
                logId = logId,
                date = date.ifBlank { PkrFormatter.todayIso() },
                projectId = projectId,
                workerOrThekedarName = workerName.trim(),
                roleType = roleType,
                attendanceHazri = hazri,
                dailyRateOrMilestonePkr = rateOrMilestone,
                totalPayablePkr = payable,
                paidPkr = paidPkr,
                balancePkr = (payable - paidPkr).coerceAtLeast(0.0),
                workDescription = workDescription.trim()
            )
            val msg = repository.upsertLabor(entry)
            _snackbarMessage.value = "$logId saved — $msg"
        }
    }

    fun payLaborBalance(entry: LaborLogEntity, payAmount: Double) {
        if (payAmount <= 0.0) return
        viewModelScope.launch {
            val newPaid = (entry.paidPkr + payAmount).coerceAtMost(entry.totalPayablePkr)
            val msg = repository.upsertLabor(entry.copy(paidPkr = newPaid))
            _snackbarMessage.value = "Paid ${PkrFormatter.format(payAmount)} to ${entry.workerOrThekedarName} — $msg"
        }
    }

    fun deleteLaborLog(logId: String) {
        if (!uiState.value.isAdmin) return
        viewModelScope.launch {
            val msg = repository.deleteLabor(logId)
            _snackbarMessage.value = "$logId deleted — $msg"
        }
    }

    // --- BOQ Cost Estimator ---

    fun saveBoqItem(
        existingBoqId: String?,
        phase: String,
        categoryHead: String,
        estimatedQty: Double,
        unit: String,
        estimatedRatePkr: Double
    ) {
        val projectId = uiState.value.activeProject?.projectId ?: run {
            _snackbarMessage.value = "Create a project first before adding BOQ items."
            return
        }
        viewModelScope.launch {
            val allIds = db.erpDao().getAllBoqItems().map { it.boqId }
            val boqId = existingBoqId ?: nextId("BOQ", allIds, 101, 3)
            val budgeted = estimatedQty * estimatedRatePkr
            val item = BoqItemEntity(
                boqId = boqId,
                projectId = projectId,
                phase = phase,
                categoryHead = categoryHead,
                estimatedQty = estimatedQty,
                unit = unit,
                estimatedRatePkr = estimatedRatePkr,
                budgetedCostPkr = budgeted,
                actualSpentPkr = 0.0,
                variancePkr = budgeted,
                status = "On Track"
            )
            val msg = repository.upsertBoq(item)
            _snackbarMessage.value = "$boqId saved — $msg"
        }
    }

    fun deleteBoqItem(boqId: String) {
        if (!uiState.value.isAdmin) return
        viewModelScope.launch {
            val msg = repository.deleteBoq(boqId)
            _snackbarMessage.value = "$boqId deleted — $msg"
        }
    }

    // --- Plot & Partnership Ledger (Admin Only) ---

    fun savePlotEntry(
        existingRecordId: String?,
        date: String,
        entryCategory: String,
        stakeholderName: String,
        sharePercentage: Double,
        amountPkr: Double,
        paymentMode: String,
        referenceNo: String,
        notes: String
    ) {
        if (!uiState.value.isAdmin) return
        val projectId = uiState.value.activeProject?.projectId ?: run {
            _snackbarMessage.value = "Create a project first before adding plot records."
            return
        }
        viewModelScope.launch {
            val allIds = db.erpDao().getAllPlotLedger().map { it.recordId }
            val recordId = existingRecordId ?: nextId("PLT", allIds, 101, 3)
            val entry = PlotPartnershipEntity(
                recordId = recordId,
                date = date.ifBlank { PkrFormatter.todayIso() },
                projectId = projectId,
                entryCategory = entryCategory,
                stakeholderName = stakeholderName.trim(),
                sharePercentage = sharePercentage,
                amountPkr = amountPkr,
                paymentMode = paymentMode,
                referenceNo = referenceNo.trim(),
                notes = notes.trim()
            )
            val msg = repository.upsertPlot(entry)
            _snackbarMessage.value = "$recordId saved — $msg"
        }
    }

    fun deletePlotEntry(recordId: String) {
        if (!uiState.value.isAdmin) return
        viewModelScope.launch {
            val msg = repository.deletePlot(recordId)
            _snackbarMessage.value = "$recordId deleted — $msg"
        }
    }

    private fun nextId(prefix: String, existingIds: List<String>, start: Int, digits: Int): String {
        val maxNum = existingIds.mapNotNull { id ->
            id.removePrefix("$prefix-").toIntOrNull()
        }.maxOrNull() ?: (start - 1)
        val next = max(maxNum + 1, start)
        return "$prefix-${next.toString().padStart(digits, '0')}"
    }
}
