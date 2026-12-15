package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ErpConstants
import com.example.data.model.ErpRoles
import com.example.data.model.ErpUserStatuses
import com.example.data.model.PkrFormatter
import com.example.data.model.UserEntity
import com.example.ui.ErpUiState
import com.example.ui.components.ErpDropdownField
import com.example.ui.components.StatusPillForKeyword
import com.example.ui.theme.DeficitRed
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SurplusGreen

@Composable
fun AdminSettingsDialog(
    uiState: ErpUiState,
    onDismiss: () -> Unit,
    onSetThemeMode: (String) -> Unit,
    onSaveSyncSettings: (String, Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onCheckUpdates: () -> Unit,
    onSaveUser: (
        existingId: String?,
        name: String,
        phone: String,
        role: String,
        pin: String,
        assignedProjectId: String,
        status: String
    ) -> Unit,
    onDeleteUser: (String) -> Unit
) {
    var gasUrl by remember(uiState.settings.gasWebAppUrl) {
        mutableStateOf(uiState.settings.gasWebAppUrl)
    }
    var autoSync by remember(uiState.settings.autoSync) {
        mutableStateOf(uiState.settings.autoSync)
    }
    var showUserEditor by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<UserEntity?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Owner & Admin Settings", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Dual Mode Theme · Google Sheets Sync · Role & Status Control",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Dual Mode Appearance
                Text(
                    text = "App Theme / Dual Mode",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf("light" to "Light", "dark" to "Dark", "system" to "Auto").forEachIndexed { idx, (key, label) ->
                        SegmentedButton(
                            selected = uiState.settings.themeMode.equals(key, ignoreCase = true),
                            onClick = { onSetThemeMode(key) },
                            shape = SegmentedButtonDefaults.itemShape(idx, 3)
                        ) {
                            Text(label)
                        }
                    }
                }

                HorizontalDivider()

                // Google Apps Script Sync Section
                Text(
                    text = "Google Apps Script Web App URL",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedTextField(
                    value = gasUrl,
                    onValueChange = { gasUrl = it },
                    placeholder = { Text("https://script.google.com/macros/s/.../exec") },
                    label = { Text("gas_webapp_url (HTTPS)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gas_url_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Auto-Sync Changes", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Push entries automatically when online",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = autoSync,
                        onCheckedChange = { autoSync = it },
                        modifier = Modifier.testTag("auto_sync_switch")
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Offline Sync Queue: ${uiState.queuedSyncCount} pending item(s)",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = "Status: ${if (uiState.isOnline) "Online" else "Offline"} · Last Synced: ${uiState.settings.lastSyncedAt.ifBlank { "Never" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onSaveSyncSettings(gasUrl, autoSync) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_sync_settings_button")
                    ) {
                        Text("Save URL")
                    }
                    Button(
                        onClick = {
                            onSaveSyncSettings(gasUrl, autoSync)
                            onSyncNow()
                        },
                        enabled = !uiState.isSyncing,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sync_now_button")
                    ) {
                        if (uiState.isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(15.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.Filled.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sync Now")
                    }
                }

                HorizontalDivider()

                // Team / User Management Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Team & Users (${uiState.users.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(
                        onClick = {
                            editingUser = null
                            showUserEditor = true
                        },
                        modifier = Modifier.testTag("add_user_button")
                    ) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add User")
                    }
                }

                uiState.users.forEach { user ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(user.name, style = MaterialTheme.typography.titleSmall)
                                    StatusPillForKeyword(user.status)
                                }
                                Text(
                                    text = "${user.role} · Site: ${user.assignedProjectId} · PIN: ••••",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = user.phone,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    editingUser = user
                                    showUserEditor = true
                                }
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit User", tint = MaterialTheme.colorScheme.primary)
                            }
                            if (user.userId != uiState.currentUser?.userId) {
                                IconButton(onClick = { onDeleteUser(user.userId) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete User", tint = DeficitRed)
                                }
                            }
                        }
                    }
                }
                HorizontalDivider()

                // App Version & Update Check
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Version v${uiState.appUpdateInfo.currentVersion} (Build ${uiState.appUpdateInfo.versionCode})",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Sheet Latest: v${uiState.appUpdateInfo.latestVersion}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(onClick = onCheckUpdates, enabled = !uiState.isSyncing) {
                        Text("Check Update", fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )

    if (showUserEditor) {
        UserEditorDialog(
            existing = editingUser,
            projectIds = listOf("ALL") + uiState.allProjects.map { it.projectId },
            onDismiss = {
                showUserEditor = false
                editingUser = null
            },
            onSave = { name, phone, role, pin, assignedProj, status ->
                onSaveUser(editingUser?.userId, name, phone, role, pin, assignedProj, status)
                showUserEditor = false
                editingUser = null
            }
        )
    }
}

@Composable
private fun UserEditorDialog(
    existing: UserEntity?,
    projectIds: List<String>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var phone by remember { mutableStateOf(existing?.phone ?: "") }
    var role by remember { mutableStateOf(existing?.role ?: ErpRoles.SITE_SUPERVISOR) }
    var pin by remember { mutableStateOf(existing?.pin ?: "") }
    var assignedProject by remember { mutableStateOf(existing?.assignedProjectId ?: projectIds.lastOrNull() ?: "ALL") }
    var status by remember { mutableStateOf(existing?.status ?: ErpUserStatuses.ACTIVE) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Add Team Member" else "Edit ${existing.name}") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; err = null },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone (e.g. 03234817434)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ErpDropdownField(
                    label = "Role (Owner / Admin / Supervisor)",
                    selectedValue = role,
                    options = ErpRoles.ALL_ROLES,
                    onOptionSelected = {
                        role = it
                        if (ErpRoles.isPrivileged(it)) assignedProject = "ALL"
                    }
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) pin = it },
                    label = { Text("Login PIN (4-6 digits)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ErpDropdownField(
                    label = "Assigned Project",
                    selectedValue = assignedProject,
                    options = projectIds,
                    onOptionSelected = { assignedProject = it }
                )
                ErpDropdownField(
                    label = "Account Status",
                    selectedValue = status,
                    options = ErpUserStatuses.ALL_STATUSES,
                    onOptionSelected = { status = it }
                )
                if (err != null) Text(err!!, color = DeficitRed, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || pin.length < 4) {
                        err = "Enter name and at least a 4-digit PIN"
                        return@Button
                    }
                    onSave(name, phone, role, pin, assignedProject, status)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) { Text("Save User") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun NewProjectDialog(
    onDismiss: () -> Unit,
    onSaveProject: (
        name: String,
        location: String,
        marla: Double,
        coveredAreaSqFt: Double,
        greyRate: Double,
        finishingRate: Double,
        status: String
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var marlaText by remember { mutableStateOf("10") }
    var areaText by remember { mutableStateOf("3250") }
    var greyRateText by remember { mutableStateOf("2800") }
    var finishingRateText by remember { mutableStateOf("3300") }
    var status by remember { mutableStateOf(ErpConstants.PROJECT_STATUSES.first()) }
    var err by remember { mutableStateOf<String?>(null) }

    val area = areaText.toDoubleOrNull() ?: 0.0
    val greyCost = area * (greyRateText.toDoubleOrNull() ?: 0.0)
    val finCost = area * (finishingRateText.toDoubleOrNull() ?: 0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("+ New Construction Project") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; err = null },
                    label = { Text("Project Name (e.g. DHA Phase 8 — 10 Marla)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location / Society") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = marlaText,
                        onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) marlaText = it },
                        label = { Text("Plot (Marla)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = areaText,
                        onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) areaText = it },
                        label = { Text("Covered Sq.Ft.") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = greyRateText,
                        onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) greyRateText = it },
                        label = { Text("Grey Rate (PKR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = finishingRateText,
                        onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) finishingRateText = it },
                        label = { Text("Finish Rate") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                ErpDropdownField("Project Status", status, ErpConstants.PROJECT_STATUSES, { status = it })

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Est. Grey: ${PkrFormatter.format(greyCost)}",
                            fontFamily = MonoFontFamily,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Est. Finishing: ${PkrFormatter.format(finCost)}",
                            fontFamily = MonoFontFamily,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Total Est. Budget: ${PkrFormatter.format(greyCost + finCost)}",
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = SurplusGreen
                        )
                    }
                }

                if (err != null) Text(err!!, color = DeficitRed, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val m = marlaText.toDoubleOrNull() ?: 0.0
                    val g = greyRateText.toDoubleOrNull() ?: 0.0
                    val f = finishingRateText.toDoubleOrNull() ?: 0.0
                    if (name.isBlank() || area <= 0.0) {
                        err = "Enter project name and covered area"
                        return@Button
                    }
                    onSaveProject(name, location, m, area, g, f, status)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) { Text("Create Project") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
