package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.outlined.Architecture
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ErpNavTab
import com.example.ui.ErpViewModel
import com.example.ui.components.StickyErpTopBar
import com.example.ui.screens.AdminSettingsDialog
import com.example.ui.screens.BoqPlotScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LaborThekedarScreen
import com.example.ui.screens.LedgerScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MaterialKhataScreen
import com.example.ui.screens.NewProjectDialog
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SYConstructionErpTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SyConstructionErpRoot()
        }
    }
}

private data class NavTabMeta(
    val tab: ErpNavTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val erpNavItems = listOf(
    NavTabMeta(ErpNavTab.DASHBOARD, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    NavTabMeta(ErpNavTab.LEDGER, Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
    NavTabMeta(ErpNavTab.KHATA, Icons.Filled.Inventory2, Icons.Outlined.Inventory2),
    NavTabMeta(ErpNavTab.LABOR, Icons.Filled.Engineering, Icons.Outlined.Engineering),
    NavTabMeta(ErpNavTab.BOQ_PLOT, Icons.Filled.Architecture, Icons.Outlined.Architecture)
)

@Composable
fun SyConstructionErpRoot(
    viewModel: ErpViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val isDarkEffective = when (uiState.settings.themeMode.lowercase()) {
        "dark" -> true
        "light" -> false
        else -> systemDark
    }

    SYConstructionErpTheme(themeMode = uiState.settings.themeMode) {
        SyConstructionErpApp(
            viewModel = viewModel,
            isDarkEffective = isDarkEffective
        )
    }
}

@Composable
fun SyConstructionErpApp(
    viewModel: ErpViewModel,
    isDarkEffective: Boolean
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var showAdminSettings by remember { mutableStateOf(false) }
    var showNewProjectDialog by remember { mutableStateOf(false) }
    var dismissedOptionalUpdate by remember { mutableStateOf(false) }

    val openDownloadUrl: () -> Unit = {
        val url = uiState.appUpdateInfo.downloadUrl.trim()
        if (url.startsWith("https://")) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (_: Exception) {
                // Ignore if no browser handler exists
            }
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    if (!uiState.isReady) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    // Auto-Update Popup driven by Google Sheet App_Config
    val updateInfo = uiState.appUpdateInfo
    if (updateInfo.isForceUpdateRequired || (updateInfo.isUpdateAvailable && !dismissedOptionalUpdate)) {
        AlertDialog(
            onDismissRequest = {
                if (!updateInfo.isForceUpdateRequired) dismissedOptionalUpdate = true
            },
            icon = {
                Icon(
                    imageVector = Icons.Filled.SystemUpdate,
                    contentDescription = "App Update",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = if (updateInfo.isForceUpdateRequired) {
                        "Mandatory Update — v${updateInfo.latestVersion}"
                    } else {
                        "New Update Available — v${updateInfo.latestVersion}"
                    }
                )
            },
            text = {
                Column {
                    Text(
                        text = "Installed: v${updateInfo.currentVersion} (Build ${updateInfo.versionCode}) → Latest: v${updateInfo.latestVersion}",
                        style = MaterialTheme.typography.labelLarge
                    )
                    if (updateInfo.releaseNotes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = updateInfo.releaseNotes,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tap Download APK to install directly over your current app without losing offline data.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                if (updateInfo.downloadUrl.startsWith("https://")) {
                    Button(
                        onClick = openDownloadUrl,
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                        modifier = Modifier.testTag("auto_update_download_button")
                    ) {
                        Text("Download Latest APK")
                    }
                }
            },
            dismissButton = {
                if (!updateInfo.isForceUpdateRequired) {
                    TextButton(onClick = { dismissedOptionalUpdate = true }) {
                        Text("Later")
                    }
                }
            }
        )
    }

    val currentUser = uiState.currentUser
    if (currentUser == null) {
        LoginScreen(
            updateInfo = uiState.appUpdateInfo,
            isDarkTheme = isDarkEffective,
            isSyncing = uiState.isSyncing,
            lastSyncedAt = uiState.settings.lastSyncedAt,
            loginError = uiState.loginError,
            signUpNotice = uiState.signUpNotice,
            onToggleTheme = { viewModel.toggleThemeMode() },
            onLoginWithCredentials = { n, p, pin -> viewModel.loginWithCredentials(n, p, pin) },
            onSignUpUser = { n, p, pin, confirm -> viewModel.signUpUser(n, p, pin, confirm) },
            onSyncNow = { viewModel.syncNow() },
            onCheckUpdates = {
                dismissedOptionalUpdate = false
                viewModel.checkForUpdates()
            },
            onDownloadUpdate = openDownloadUrl,
            onClearMessages = { viewModel.clearLoginError() }
        )
        return
    }

    // Back press from secondary tabs returns cleanly to Dashboard
    BackHandler(enabled = uiState.selectedTab != ErpNavTab.DASHBOARD) {
        viewModel.selectTab(ErpNavTab.DASHBOARD)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedWidth = maxWidth >= 700.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                StickyErpTopBar(
                    activeProject = uiState.activeProject,
                    projects = uiState.visibleProjects,
                    isAdmin = uiState.isAdmin,
                    userName = currentUser.name,
                    userRole = currentUser.role,
                    pendingUsersCount = uiState.pendingUsers.size,
                    isDarkTheme = isDarkEffective,
                    isOnline = uiState.isOnline,
                    queuedCount = uiState.queuedSyncCount,
                    isSyncing = uiState.isSyncing,
                    hasGasUrl = uiState.settings.gasWebAppUrl.isNotBlank(),
                    onToggleTheme = { viewModel.toggleThemeMode() },
                    onSelectProject = { viewModel.switchProject(it) },
                    onNewProjectClick = { showNewProjectDialog = true },
                    onSyncPillClick = {
                        if (uiState.settings.gasWebAppUrl.isNotBlank()) {
                            viewModel.syncNow()
                        } else if (uiState.isAdmin) {
                            showAdminSettings = true
                        }
                    },
                    onSettingsClick = { showAdminSettings = true },
                    onLogoutClick = { viewModel.logout() }
                )
            },
            bottomBar = {
                if (!isExpandedWidth) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        erpNavItems.forEach { item ->
                            val selected = uiState.selectedTab == item.tab
                            val labelText = if (item.tab == ErpNavTab.BOQ_PLOT && !uiState.isAdmin) {
                                "BOQ"
                            } else {
                                item.tab.label
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = labelText
                                    )
                                },
                                label = {
                                    Text(
                                        text = labelText,
                                        fontSize = 10.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpandedWidth) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        erpNavItems.forEach { item ->
                            val selected = uiState.selectedTab == item.tab
                            val labelText = if (item.tab == ErpNavTab.BOQ_PLOT && !uiState.isAdmin) {
                                "BOQ"
                            } else {
                                item.tab.label
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = labelText
                                    )
                                },
                                label = { Text(labelText, fontSize = 11.sp) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (uiState.selectedTab) {
                        ErpNavTab.DASHBOARD -> DashboardScreen(
                            uiState = uiState,
                            onApproveEntry = { viewModel.approveLedgerEntry(it) },
                            onDeleteEntry = { viewModel.deleteLedgerEntry(it) },
                            onApprovePendingUser = { user, role, status, proj ->
                                viewModel.approveUserWithRole(user, role, status, proj)
                            },
                            onCheckUpdates = {
                                dismissedOptionalUpdate = false
                                viewModel.checkForUpdates()
                            },
                            onDownloadUpdate = openDownloadUrl
                        )

                        ErpNavTab.LEDGER -> LedgerScreen(
                            uiState = uiState,
                            onSaveEntry = { id, date, type, cat, desc, acc, mode, amt, notes ->
                                viewModel.saveLedgerEntry(id, date, type, cat, desc, acc, mode, amt, notes)
                            },
                            onApproveEntry = { viewModel.approveLedgerEntry(it) },
                            onDeleteEntry = { viewModel.deleteLedgerEntry(it) }
                        )

                        ErpNavTab.KHATA -> MaterialKhataScreen(
                            uiState = uiState,
                            onSaveMaterial = { id, date, sup, mat, qty, unit, rate, paid, notes ->
                                viewModel.saveMaterialEntry(id, date, sup, mat, qty, unit, rate, paid, notes)
                            },
                            onRecordUdhaarPayment = { entry, amt, logLedger, acc, mode, cat ->
                                viewModel.recordUdhaarPayment(entry, amt, logLedger, acc, mode, cat)
                            },
                            onDeleteMaterial = { viewModel.deleteMaterialEntry(it) }
                        )

                        ErpNavTab.LABOR -> LaborThekedarScreen(
                            uiState = uiState,
                            onSaveLabor = { id, date, name, role, hazri, rate, paid, desc ->
                                viewModel.saveLaborLog(id, date, name, role, hazri, rate, paid, desc)
                            },
                            onPayBalance = { entry, amt -> viewModel.payLaborBalance(entry, amt) },
                            onDeleteLabor = { viewModel.deleteLaborLog(it) }
                        )

                        ErpNavTab.BOQ_PLOT -> BoqPlotScreen(
                            uiState = uiState,
                            onSaveBoq = { id, phase, head, qty, unit, rate ->
                                viewModel.saveBoqItem(id, phase, head, qty, unit, rate)
                            },
                            onDeleteBoq = { viewModel.deleteBoqItem(it) },
                            onSavePlot = { id, date, cat, name, pct, amt, mode, ref, notes ->
                                viewModel.savePlotEntry(id, date, cat, name, pct, amt, mode, ref, notes)
                            },
                            onDeletePlot = { viewModel.deletePlotEntry(it) }
                        )
                    }
                }
            }
        }
    }

    if (showAdminSettings && uiState.isAdmin) {
        AdminSettingsDialog(
            uiState = uiState,
            onDismiss = { showAdminSettings = false },
            onSetThemeMode = { viewModel.setThemeMode(it) },
            onSaveSyncSettings = { url, auto -> viewModel.saveSyncSettings(url, auto) },
            onSyncNow = { viewModel.syncNow() },
            onCheckUpdates = {
                dismissedOptionalUpdate = false
                viewModel.checkForUpdates()
            },
            onSaveUser = { id, name, phone, role, pin, proj, status ->
                viewModel.saveUser(id, name, phone, role, pin, proj, status)
            },
            onDeleteUser = { viewModel.deleteUser(it) }
        )
    }

    if (showNewProjectDialog && uiState.isAdmin) {
        NewProjectDialog(
            onDismiss = { showNewProjectDialog = false },
            onSaveProject = { name, loc, marla, area, grey, fin, status ->
                viewModel.saveProject(null, name, loc, marla, area, grey, fin, status)
                showNewProjectDialog = false
            }
        )
    }
}
