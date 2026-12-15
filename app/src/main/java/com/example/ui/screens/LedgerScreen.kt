package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CashExpenseEntity
import com.example.data.model.ErpConstants
import com.example.data.model.PkrFormatter
import com.example.ui.ErpUiState
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.components.EmptyModuleCard
import com.example.ui.components.ErpDropdownField
import com.example.ui.components.MonoPkrText
import com.example.ui.components.StatusPillForKeyword
import com.example.ui.theme.DeficitRed
import com.example.ui.theme.SurplusGreen

@Composable
fun LedgerScreen(
    uiState: ErpUiState,
    onSaveEntry: (
        existingTxnId: String?,
        date: String,
        type: String,
        category: String,
        description: String,
        paymentAccount: String,
        paymentMode: String,
        amountPkr: Double,
        vendorNotes: String
    ) -> Unit,
    onApproveEntry: (CashExpenseEntity) -> Unit,
    onDeleteEntry: (String) -> Unit
) {
    var filterMode by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<CashExpenseEntity?>(null) }

    val filteredList = remember(uiState.projectLedger, filterMode, searchQuery) {
        uiState.projectLedger.filter { entry ->
            val matchesFilter = when (filterMode) {
                "Cash In" -> entry.type.equals("Cash In", ignoreCase = true)
                "Expense" -> entry.type.equals("Expense", ignoreCase = true)
                "Pending" -> entry.approvalStatus.equals("Pending", ignoreCase = true)
                else -> true
            }
            val q = searchQuery.trim().lowercase()
            val matchesSearch = q.isEmpty() ||
                entry.txnId.lowercase().contains(q) ||
                entry.category.lowercase().contains(q) ||
                entry.description.lowercase().contains(q) ||
                entry.vendorNotes.lowercase().contains(q) ||
                entry.paymentAccount.lowercase().contains(q)
            matchesFilter && matchesSearch
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("ledger_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                BilingualSectionHeader(
                    title = "Cash & Expense Ledger",
                    romanUrdu = "Roznamcha — Aamdan aur Site Kharchay"
                )
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search TXN, category, vendor, Raast...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search Ledger") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ledger_search_input")
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "Expense", "Cash In", "Pending").forEach { chip ->
                        FilterChip(
                            selected = filterMode == chip,
                            onClick = { filterMode = chip },
                            label = { Text(chip) }
                        )
                    }
                }
            }

            if (filteredList.isEmpty()) {
                item {
                    EmptyModuleCard(
                        title = "No Ledger Transactions",
                        subtitle = "Tap + Quick Entry below to log site expenses or incoming cash."
                    )
                }
            } else {
                items(filteredList, key = { it.txnId }) { entry ->
                    LedgerItemCard(
                        entry = entry,
                        isAdmin = uiState.isAdmin,
                        onApprove = { onApproveEntry(entry) },
                        onEdit = {
                            editingEntry = entry
                            showAddDialog = true
                        },
                        onDelete = { onDeleteEntry(entry.txnId) }
                    )
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = {
                editingEntry = null
                showAddDialog = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            icon = { Icon(Icons.Filled.Add, contentDescription = "Add Ledger Entry") },
            text = { Text("+ Quick Entry", fontWeight = FontWeight.Bold) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_ledger_fab")
        )
    }

    if (showAddDialog) {
        LedgerEntryDialog(
            existing = editingEntry,
            isAdmin = uiState.isAdmin,
            onDismiss = {
                showAddDialog = false
                editingEntry = null
            },
            onSave = { date, type, cat, desc, acc, mode, amt, notes ->
                onSaveEntry(editingEntry?.txnId, date, type, cat, desc, acc, mode, amt, notes)
                showAddDialog = false
                editingEntry = null
            }
        )
    }
}

@Composable
private fun LedgerItemCard(
    entry: CashExpenseEntity,
    isAdmin: Boolean,
    onApprove: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isCashIn = entry.type.equals("Cash In", ignoreCase = true)

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = entry.txnId,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    StatusPillForKeyword(status = entry.approvalStatus)
                }
                MonoPkrText(
                    text = "${if (isCashIn) "+" else "-"}${PkrFormatter.format(entry.amountPkr)}",
                    color = if (isCashIn) SurplusGreen else DeficitRed,
                    fontSizeSp = 15
                )
            }

            Text(
                text = entry.category,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (entry.description.isNotBlank()) {
                Text(
                    text = entry.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = "${entry.date} · ${entry.paymentAccount} (${entry.paymentMode}) · By ${entry.loggedBy}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (entry.vendorNotes.isNotBlank()) {
                Text(
                    text = "Notes: ${entry.vendorNotes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isAdmin) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (entry.approvalStatus.equals("Pending", ignoreCase = true)) {
                        TextButton(onClick = onApprove) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = "Approve",
                                tint = SurplusGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Approve", color = SurplusGreen)
                        }
                    }
                    IconButton(onClick = onEdit) {
                        Icon(
                            Icons.Filled.Edit,
                            contentDescription = "Edit Transaction",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = "Delete Transaction",
                            tint = DeficitRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LedgerEntryDialog(
    existing: CashExpenseEntity?,
    isAdmin: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        date: String,
        type: String,
        category: String,
        description: String,
        paymentAccount: String,
        paymentMode: String,
        amountPkr: Double,
        vendorNotes: String
    ) -> Unit
) {
    var type by remember { mutableStateOf(existing?.type ?: "Expense") }
    var category by remember {
        mutableStateOf(
            existing?.category ?: if (type == "Cash In") {
                ErpConstants.INFLOW_CATEGORIES.first()
            } else {
                ErpConstants.EXPENSE_CATEGORIES.first()
            }
        )
    }
    var date by remember { mutableStateOf(existing?.date ?: PkrFormatter.todayIso()) }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var paymentAccount by remember { mutableStateOf(existing?.paymentAccount ?: "Cash on Hand") }
    var paymentMode by remember { mutableStateOf(existing?.paymentMode ?: "Cash") }
    var amountText by remember {
        mutableStateOf(existing?.amountPkr?.toLong()?.toString() ?: "")
    }
    var vendorNotes by remember { mutableStateOf(existing?.vendorNotes ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val availableCategories = if (type == "Cash In") {
        ErpConstants.INFLOW_CATEGORIES
    } else {
        ErpConstants.EXPENSE_CATEGORIES
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) "Quick Ledger Entry (Naya Indraj)" else "Edit ${existing.txnId}",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isAdmin) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        listOf("Expense", "Cash In").forEachIndexed { idx, opt ->
                            SegmentedButton(
                                selected = type == opt,
                                onClick = {
                                    type = opt
                                    val newCats = if (opt == "Cash In") {
                                        ErpConstants.INFLOW_CATEGORIES
                                    } else {
                                        ErpConstants.EXPENSE_CATEGORIES
                                    }
                                    if (category !in newCats) category = newCats.first()
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2)
                            ) {
                                Text(if (opt == "Expense") "Expense (Kharcha)" else "Cash In (Aamdan)")
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Supervisor entries are logged as Expense (Pending Admin Approval).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ErpDropdownField(
                    label = "Category / Mad",
                    selectedValue = category,
                    options = availableCategories,
                    onOptionSelected = { category = it }
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() || it == '.' }) {
                            amountText = input
                            errorMsg = null
                        }
                    },
                    label = { Text("Amount (PKR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ledger_amount_input")
                )

                ErpDropdownField(
                    label = "Account (Bank / Site Cash)",
                    selectedValue = paymentAccount,
                    options = ErpConstants.PAYMENT_ACCOUNTS,
                    onOptionSelected = { paymentAccount = it }
                )

                ErpDropdownField(
                    label = "Payment Mode",
                    selectedValue = paymentMode,
                    options = ErpConstants.PAYMENT_MODES,
                    onOptionSelected = { paymentMode = it }
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; errorMsg = null },
                    label = { Text("Description / Tafseel") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ledger_desc_input")
                )

                OutlinedTextField(
                    value = vendorNotes,
                    onValueChange = { vendorNotes = it },
                    label = { Text("Vendor / Receipt Notes") },
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        color = DeficitRed,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull()
                    if (amt == null || amt <= 0.0) {
                        errorMsg = "Enter a valid amount in PKR"
                        return@Button
                    }
                    if (description.isBlank()) {
                        errorMsg = "Enter a short description"
                        return@Button
                    }
                    onSave(date, type, category, description, paymentAccount, paymentMode, amt, vendorNotes)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("save_ledger_button")
            ) {
                Text("Save Entry")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
