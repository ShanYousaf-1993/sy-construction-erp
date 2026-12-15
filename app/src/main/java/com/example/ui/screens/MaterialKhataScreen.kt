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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.model.MaterialKhataEntity
import com.example.data.model.PkrFormatter
import com.example.ui.ErpUiState
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.components.EmptyModuleCard
import com.example.ui.components.ErpDropdownField
import com.example.ui.components.MonoPkrText
import com.example.ui.components.StatusPillForKeyword
import com.example.ui.theme.DeficitBg
import com.example.ui.theme.DeficitRed
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SurplusGreen

@Composable
fun MaterialKhataScreen(
    uiState: ErpUiState,
    onSaveMaterial: (
        existingEntryId: String?,
        date: String,
        supplierName: String,
        materialItem: String,
        quantity: Double,
        unit: String,
        ratePkr: Double,
        paidAmountPkr: Double,
        notes: String
    ) -> Unit,
    onRecordUdhaarPayment: (
        entry: MaterialKhataEntity,
        additionalPaymentPkr: Double,
        alsoLogLedgerExpense: Boolean,
        paymentAccount: String,
        paymentMode: String,
        expenseCategory: String
    ) -> Unit,
    onDeleteMaterial: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var paymentTarget by remember { mutableStateOf<MaterialKhataEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("material_khata_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                BilingualSectionHeader(
                    title = "Material Khata / Udhaar",
                    romanUrdu = "Cement, Saria, Eintein & Supplier Baqaya"
                )
            }

            // Supplier Udhaar Summary Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KhataSummaryTile(
                        label = "Total Billed",
                        value = PkrFormatter.formatCompact(uiState.totalMaterialBilled),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    KhataSummaryTile(
                        label = "Total Paid",
                        value = PkrFormatter.formatCompact(uiState.totalMaterialPaid),
                        color = SurplusGreen,
                        modifier = Modifier.weight(1f)
                    )
                    KhataSummaryTile(
                        label = "Udhaar Due",
                        value = PkrFormatter.formatCompact(uiState.totalMaterialUdhaar),
                        color = if (uiState.totalMaterialUdhaar > 0) DeficitRed else SurplusGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (uiState.projectMaterialKhata.isEmpty()) {
                item {
                    EmptyModuleCard(
                        title = "No Material Deliveries Logged",
                        subtitle = "Log Cement bags, Saria tons, Bricks trolleys, Sand or Crush deliveries here."
                    )
                }
            } else {
                items(uiState.projectMaterialKhata, key = { it.entryId }) { item ->
                    MaterialKhataCard(
                        item = item,
                        isAdmin = uiState.isAdmin,
                        onRecordPaymentClick = { paymentTarget = item },
                        onDeleteClick = { onDeleteMaterial(item.entryId) }
                    )
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            icon = { Icon(Icons.Filled.Add, contentDescription = "Log Material Delivery") },
            text = { Text("+ Log Material", fontWeight = FontWeight.Bold) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_material_fab")
        )
    }

    if (showAddDialog) {
        AddMaterialDialog(
            onDismiss = { showAddDialog = false },
            onSave = { date, supplier, mat, qty, unit, rate, paid, notes ->
                onSaveMaterial(null, date, supplier, mat, qty, unit, rate, paid, notes)
                showAddDialog = false
            }
        )
    }

    paymentTarget?.let { entry ->
        RecordUdhaarPaymentDialog(
            entry = entry,
            onDismiss = { paymentTarget = null },
            onConfirm = { amount, logLedger, acc, mode, cat ->
                onRecordUdhaarPayment(entry, amount, logLedger, acc, mode, cat)
                paymentTarget = null
            }
        )
    }
}

@Composable
private fun KhataSummaryTile(
    label: String,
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
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            MonoPkrText(text = value, color = color, fontSizeSp = 13)
        }
    }
}

@Composable
private fun MaterialKhataCard(
    item: MaterialKhataEntity,
    isAdmin: Boolean,
    onRecordPaymentClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.entryId,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    StatusPillForKeyword(status = item.paymentStatus)
                }
                Text(
                    text = item.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "${item.materialItem} — ${item.supplierName}",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "${item.quantity} ${item.unit} × ${PkrFormatter.format(item.ratePkr)} = ${PkrFormatter.format(item.totalBillPkr)}",
                fontFamily = MonoFontFamily,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                color = if (item.remainingUdhaarPkr > 0) DeficitBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Paid", style = MaterialTheme.typography.labelMedium, color = SurplusGreen)
                        MonoPkrText(PkrFormatter.format(item.paidAmountPkr), color = SurplusGreen, fontSizeSp = 13)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "Remaining Udhaar",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (item.remainingUdhaarPkr > 0) DeficitRed else SurplusGreen
                        )
                        MonoPkrText(
                            PkrFormatter.format(item.remainingUdhaarPkr),
                            color = if (item.remainingUdhaarPkr > 0) DeficitRed else SurplusGreen,
                            fontSizeSp = 13
                        )
                    }
                }
            }

            if (item.notes.isNotBlank()) {
                Text(
                    text = item.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.remainingUdhaarPkr > 0.0) {
                    Button(
                        onClick = onRecordPaymentClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("pay_udhaar_${item.entryId}")
                    ) {
                        Icon(Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Record Udhaar Payment", fontSize = 12.sp)
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                if (isAdmin) {
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = "Delete Material Entry",
                            tint = DeficitRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddMaterialDialog(
    onDismiss: () -> Unit,
    onSave: (
        date: String,
        supplierName: String,
        materialItem: String,
        quantity: Double,
        unit: String,
        ratePkr: Double,
        paidAmountPkr: Double,
        notes: String
    ) -> Unit
) {
    var date by remember { mutableStateOf(PkrFormatter.todayIso()) }
    var supplier by remember { mutableStateOf("") }
    var item by remember { mutableStateOf("") }
    var qtyText by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf(ErpConstants.MATERIAL_UNITS.first()) }
    var rateText by remember { mutableStateOf("") }
    var paidText by remember { mutableStateOf("0") }
    var notes by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val qty = qtyText.toDoubleOrNull() ?: 0.0
    val rate = rateText.toDoubleOrNull() ?: 0.0
    val totalBill = qty * rate
    val paid = paidText.toDoubleOrNull() ?: 0.0
    val remaining = (totalBill - paid).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Material Delivery (Maal Khata)") },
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
                    value = supplier,
                    onValueChange = { supplier = it; errorMsg = null },
                    label = { Text("Supplier Name (Dukandar)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = item,
                    onValueChange = { item = it; errorMsg = null },
                    label = { Text("Material Item (e.g. Maple Leaf Cement)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) qtyText = it },
                        label = { Text("Qty") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    ErpDropdownField(
                        label = "Unit",
                        selectedValue = unit,
                        options = ErpConstants.MATERIAL_UNITS,
                        onOptionSelected = { unit = it },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = rateText,
                    onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) rateText = it },
                    label = { Text("Rate per $unit (PKR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = paidText,
                    onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) paidText = it },
                    label = { Text("Paid Now (PKR)") },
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
                            text = "Total Bill: ${PkrFormatter.format(totalBill)}",
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Remaining Udhaar: ${PkrFormatter.format(remaining)}",
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (remaining > 0) DeficitRed else SurplusGreen
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Challan #") },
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
                    if (supplier.isBlank() || item.isBlank() || qty <= 0.0 || rate <= 0.0) {
                        errorMsg = "Enter supplier, item, quantity, and rate"
                        return@Button
                    }
                    onSave(date, supplier, item, qty, unit, rate, paid, notes)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Save Khata")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun RecordUdhaarPaymentDialog(
    entry: MaterialKhataEntity,
    onDismiss: () -> Unit,
    onConfirm: (
        amount: Double,
        alsoLogLedger: Boolean,
        account: String,
        mode: String,
        category: String
    ) -> Unit
) {
    var payText by remember { mutableStateOf(entry.remainingUdhaarPkr.toLong().toString()) }
    var alsoLogLedger by remember { mutableStateOf(true) }
    var account by remember { mutableStateOf("Bank Account") }
    var mode by remember { mutableStateOf("Online/Raast") }
    var category by remember { mutableStateOf(ErpConstants.EXPENSE_CATEGORIES.first()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Udhaar Payment") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${entry.supplierName} (${entry.materialItem})\nRemaining Udhaar: ${PkrFormatter.format(entry.remainingUdhaarPkr)}",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = payText,
                    onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) payText = it },
                    label = { Text("Payment Amount (PKR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = alsoLogLedger, onCheckedChange = { alsoLogLedger = it })
                    Text(
                        text = "Also log Expense in Cash Ledger",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (alsoLogLedger) {
                    ErpDropdownField(
                        label = "Expense Category",
                        selectedValue = category,
                        options = ErpConstants.EXPENSE_CATEGORIES,
                        onOptionSelected = { category = it }
                    )
                    ErpDropdownField(
                        label = "Payment Account",
                        selectedValue = account,
                        options = ErpConstants.PAYMENT_ACCOUNTS,
                        onOptionSelected = { account = it }
                    )
                    ErpDropdownField(
                        label = "Payment Mode",
                        selectedValue = mode,
                        options = ErpConstants.PAYMENT_MODES,
                        onOptionSelected = { mode = it }
                    )
                }
                if (errorMsg != null) {
                    Text(errorMsg!!, color = DeficitRed, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = payText.toDoubleOrNull()
                    if (amt == null || amt <= 0.0) {
                        errorMsg = "Enter a valid payment amount"
                        return@Button
                    }
                    onConfirm(amt, alsoLogLedger, account, mode, category)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Confirm Payment")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
