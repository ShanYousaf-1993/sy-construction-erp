package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import com.example.data.model.LaborLogEntity
import com.example.data.model.PkrFormatter
import com.example.ui.ErpUiState
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.components.EmptyModuleCard
import com.example.ui.components.ErpDropdownField
import com.example.ui.components.MonoPkrText
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.DeficitBg
import com.example.ui.theme.DeficitRed
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingBg
import com.example.ui.theme.SurplusBg
import com.example.ui.theme.SurplusGreen

@Composable
fun LaborThekedarScreen(
    uiState: ErpUiState,
    onSaveLabor: (
        existingLogId: String?,
        date: String,
        workerName: String,
        roleType: String,
        hazri: Double,
        rateOrMilestone: Double,
        paidPkr: Double,
        workDescription: String
    ) -> Unit,
    onPayBalance: (LaborLogEntity, Double) -> Unit,
    onDeleteLabor: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var payTarget by remember { mutableStateOf<LaborLogEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("labor_log_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                BilingualSectionHeader(
                    title = "Labor Hazri / Mistri & Mazdoor",
                    romanUrdu = "Rozana Hazri (1, 0.5, 0) aur Thekedar Milestone"
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LaborSummaryCard(
                        title = "Total Payable",
                        value = PkrFormatter.formatCompact(uiState.totalLaborPayable),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    LaborSummaryCard(
                        title = "Paid",
                        value = PkrFormatter.formatCompact(uiState.totalLaborPaid),
                        color = SurplusGreen,
                        modifier = Modifier.weight(1f)
                    )
                    LaborSummaryCard(
                        title = "Balance Due",
                        value = PkrFormatter.formatCompact(uiState.totalLaborBalance),
                        color = if (uiState.totalLaborBalance > 0) DeficitRed else SurplusGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (uiState.projectLaborLogs.isEmpty()) {
                item {
                    EmptyModuleCard(
                        title = "No Labor / Thekedar Logs",
                        subtitle = "Mark Mistri, Mazdoor, Plumber, Electrician Hazri or Thekedar milestone payments."
                    )
                }
            } else {
                items(uiState.projectLaborLogs, key = { it.logId }) { entry ->
                    LaborLogCard(
                        entry = entry,
                        isAdmin = uiState.isAdmin,
                        onPayBalanceClick = { payTarget = entry },
                        onDeleteClick = { onDeleteLabor(entry.logId) }
                    )
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            icon = { Icon(Icons.Filled.Add, contentDescription = "Mark Hazri") },
            text = { Text("+ Mark Hazri", fontWeight = FontWeight.Bold) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_labor_fab")
        )
    }

    if (showAddDialog) {
        AddLaborDialog(
            onDismiss = { showAddDialog = false },
            onSave = { date, name, role, hazri, rate, paid, desc ->
                onSaveLabor(null, date, name, role, hazri, rate, paid, desc)
                showAddDialog = false
            }
        )
    }

    payTarget?.let { entry ->
        var amtText by remember(entry.logId) { mutableStateOf(entry.balancePkr.toLong().toString()) }
        AlertDialog(
            onDismissRequest = { payTarget = null },
            title = { Text("Pay Labor Balance") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${entry.workerOrThekedarName} (${entry.roleType})\nBalance Due: ${PkrFormatter.format(entry.balancePkr)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = amtText,
                        onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) amtText = it },
                        label = { Text("Amount Paid (PKR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amtText.toDoubleOrNull() ?: 0.0
                        if (amt > 0.0) {
                            onPayBalance(entry, amt)
                            payTarget = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Record Payment")
                }
            },
            dismissButton = {
                TextButton(onClick = { payTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun LaborSummaryCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            MonoPkrText(text = value, color = color, fontSizeSp = 13)
        }
    }
}

@Composable
private fun LaborLogCard(
    entry: LaborLogEntity,
    isAdmin: Boolean,
    onPayBalanceClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val hazriLabel = when (entry.attendanceHazri) {
        1.0 -> "Full Hazri (1)"
        0.5 -> "Half Hazri (0.5)"
        0.0 -> "Absent (0)"
        else -> {
            val whole = entry.attendanceHazri.toInt()
            if (entry.attendanceHazri == whole.toDouble()) "$whole Hazri" else "${entry.attendanceHazri} Hazri"
        }
    }
    val (hazriBg, hazriFg) = when {
        entry.attendanceHazri >= 1.0 -> SurplusBg to SurplusGreen
        entry.attendanceHazri > 0.0 -> PendingBg to PendingAmber
        else -> DeficitBg to DeficitRed
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = entry.logId,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    StatusPill(
                        text = entry.roleType,
                        containerColor = AmberContainer,
                        contentColor = OnAmberContainer
                    )
                    StatusPill(
                        text = hazriLabel,
                        containerColor = hazriBg,
                        contentColor = hazriFg
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = entry.workerOrThekedarName,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = entry.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (entry.workDescription.isNotBlank()) {
                Text(
                    text = entry.workDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Payable", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    MonoPkrText(PkrFormatter.format(entry.totalPayablePkr), color = MaterialTheme.colorScheme.primary, fontSizeSp = 13)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Paid", style = MaterialTheme.typography.labelMedium, color = SurplusGreen)
                    MonoPkrText(PkrFormatter.format(entry.paidPkr), color = SurplusGreen, fontSizeSp = 13)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Balance", style = MaterialTheme.typography.labelMedium, color = if (entry.balancePkr > 0) DeficitRed else SurplusGreen)
                    MonoPkrText(
                        PkrFormatter.format(entry.balancePkr),
                        color = if (entry.balancePkr > 0) DeficitRed else SurplusGreen,
                        fontSizeSp = 13
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (entry.balancePkr > 0.0) {
                    Button(
                        onClick = onPayBalanceClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pay Balance", fontSize = 12.sp)
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }
                if (isAdmin) {
                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete Labor Log", tint = DeficitRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddLaborDialog(
    onDismiss: () -> Unit,
    onSave: (
        date: String,
        workerName: String,
        roleType: String,
        hazri: Double,
        rateOrMilestone: Double,
        paidPkr: Double,
        workDescription: String
    ) -> Unit
) {
    var date by remember { mutableStateOf(PkrFormatter.todayIso()) }
    var name by remember { mutableStateOf("") }
    var roleType by remember { mutableStateOf(ErpConstants.LABOR_ROLES.first()) }
    var hazriText by remember { mutableStateOf("1") }
    var rateText by remember { mutableStateOf("2500") }
    var paidText by remember { mutableStateOf("0") }
    var desc by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val hazri = hazriText.toDoubleOrNull() ?: 0.0
    val rate = rateText.toDoubleOrNull() ?: 0.0
    val payable = hazri * rate
    val paid = paidText.toDoubleOrNull() ?: 0.0
    val balance = (payable - paid).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mark Hazri / Thekedar Log") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text("Worker / Thekedar Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ErpDropdownField(
                    label = "Role Type",
                    selectedValue = roleType,
                    options = ErpConstants.LABOR_ROLES,
                    onOptionSelected = { roleType = it }
                )

                Text(
                    text = "Attendance / Hazri (Quick Pick or Custom Total)",
                    style = MaterialTheme.typography.labelLarge
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ErpConstants.HAZRI_OPTIONS.forEachIndexed { idx, opt ->
                        SegmentedButton(
                            selected = hazri == opt,
                            onClick = {
                                hazriText = if (opt == opt.toInt().toDouble()) opt.toInt().toString() else opt.toString()
                            },
                            shape = SegmentedButtonDefaults.itemShape(idx, ErpConstants.HAZRI_OPTIONS.size)
                        ) {
                            Text(
                                when (opt) {
                                    1.0 -> "1 (Full)"
                                    0.5 -> "0.5 (Half)"
                                    else -> "0 (Abs)"
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = hazriText,
                    onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) hazriText = it },
                    label = { Text("Hazri Days / Count (e.g. 1, 0.5, 6, 24)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = rateText,
                    onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) rateText = it },
                    label = {
                        Text(
                            if (roleType == "Thekedar") "Milestone Amount (PKR)" else "Daily Dihari Rate (PKR)"
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = paidText,
                    onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) paidText = it },
                    label = { Text("Paid Amount (PKR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Total Payable: ${PkrFormatter.format(payable)}",
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Balance Due: ${PkrFormatter.format(balance)}",
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (balance > 0) DeficitRed else SurplusGreen
                        )
                    }
                }

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Work Description / Kaam ki Tafseel") },
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMsg != null) {
                    Text(errorMsg!!, color = DeficitRed, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || rate <= 0.0) {
                        errorMsg = "Enter worker name and rate"
                        return@Button
                    }
                    onSave(date, name, roleType, hazri, rate, paid, desc)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Save Hazri")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
