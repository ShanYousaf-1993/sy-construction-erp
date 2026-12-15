package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ErpConstants
import com.example.data.model.PkrFormatter
import com.example.data.model.PlotPartnershipEntity
import com.example.ui.ComputedBoqItem
import com.example.ui.ErpUiState
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.components.EmptyModuleCard
import com.example.ui.components.ErpDropdownField
import com.example.ui.components.MonoPkrText
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusPillForKeyword
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.DeficitRed
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.SurplusGreen
import java.util.Locale

@Composable
fun BoqPlotScreen(
    uiState: ErpUiState,
    onSaveBoq: (
        existingBoqId: String?,
        phase: String,
        categoryHead: String,
        estimatedQty: Double,
        unit: String,
        estimatedRatePkr: Double
    ) -> Unit,
    onDeleteBoq: (String) -> Unit,
    onSavePlot: (
        existingRecordId: String?,
        date: String,
        entryCategory: String,
        stakeholderName: String,
        sharePercentage: Double,
        amountPkr: Double,
        paymentMode: String,
        referenceNo: String,
        notes: String
    ) -> Unit,
    onDeletePlot: (String) -> Unit
) {
    // 0 = BOQ & Cost Estimator, 1 = Plot & Partnership Ledger (Admin Only)
    var subTab by remember { mutableIntStateOf(0) }
    val effectiveSubTab = if (uiState.isAdmin) subTab else 0

    var showBoqDialog by remember { mutableStateOf(false) }
    var showPlotDialog by remember { mutableStateOf(false) }

    val project = uiState.activeProject

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("boq_plot_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.isAdmin) {
                item {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        listOf("BOQ & Estimator", "Plot & Partnership").forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = effectiveSubTab == idx,
                                onClick = { subTab = idx },
                                shape = SegmentedButtonDefaults.itemShape(idx, 2),
                                modifier = Modifier.testTag(if (idx == 0) "subtab_boq" else "subtab_plot")
                            ) {
                                Text(label, maxLines = 1)
                            }
                        }
                    }
                }
            }

            if (effectiveSubTab == 0) {
                // Cost Estimator Card (Grey Structure vs Finishing based on Covered Area Sq.Ft.)
                item {
                    BilingualSectionHeader(
                        title = "Grey vs. Finishing Cost Estimator",
                        romanUrdu = "Covered Area Sq.Ft. Takhmina aur BOQ Variance"
                    )
                }

                if (project != null) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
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
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Covered Area: ${project.coveredAreaSqFt.toInt()} Sq.Ft.",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${project.plotSizeMarla.toInt()} Marla",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

                                EstimatorLine(
                                    label = "Grey Structure (@ ${PkrFormatter.format(project.greyStructureRatePkr)}/SqFt)",
                                    value = PkrFormatter.format(project.estGreyCostPkr),
                                    valueColor = MaterialTheme.colorScheme.onSurface
                                )
                                EstimatorLine(
                                    label = "Finishing (@ ${PkrFormatter.format(project.finishingRatePkr)}/SqFt)",
                                    value = PkrFormatter.format(project.estFinishingCostPkr),
                                    valueColor = MaterialTheme.colorScheme.onSurface
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                                EstimatorLine(
                                    label = "Total Estimated Budget",
                                    value = PkrFormatter.format(project.totalEstBudgetPkr),
                                    valueColor = MaterialTheme.colorScheme.primary
                                )
                                EstimatorLine(
                                    label = "Actual Spent to Date",
                                    value = PkrFormatter.format(uiState.totalExpenses),
                                    valueColor = if (uiState.totalExpenses > project.totalEstBudgetPkr) DeficitRed else SurplusGreen
                                )
                            }
                        }
                    }
                }

                if (uiState.projectBoqItems.isEmpty()) {
                    item {
                        EmptyModuleCard(
                            title = "No BOQ Items Added",
                            subtitle = "Add BOQ budget heads for Grey Structure, Finishing, or MEP to track Budget vs. Actual variance."
                        )
                    }
                } else {
                    items(uiState.projectBoqItems, key = { it.entity.boqId }) { boq ->
                        BoqItemCard(
                            boq = boq,
                            isAdmin = uiState.isAdmin,
                            onDeleteClick = { onDeleteBoq(boq.entity.boqId) }
                        )
                    }
                }
            } else {
                // Admin-Only Plot & Partnership Ledger
                item {
                    BilingualSectionHeader(
                        title = "Plot & Partnership Ledger",
                        romanUrdu = "Zameen, Registry/Inteqal & Partner Hissa (Admin Only)"
                    )
                }

                val landTotal = uiState.projectPlotLedger
                    .filter { it.entryCategory in listOf("Land Cost", "Dealer Commission", "Transfer/Inteqal/Registry") }
                    .sumOf { it.amountPkr }
                val equityTotal = uiState.projectPlotLedger
                    .filter { it.entryCategory == "Partner Equity" }
                    .sumOf { it.amountPkr }
                val profitDistTotal = uiState.projectPlotLedger
                    .filter { it.entryCategory == "Profit/Share Distribution" }
                    .sumOf { it.amountPkr }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlotSummaryTile(
                            label = "Land & Transfer",
                            value = PkrFormatter.formatCompact(landTotal),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        PlotSummaryTile(
                            label = "Partner Equity",
                            value = PkrFormatter.formatCompact(equityTotal),
                            color = SurplusGreen,
                            modifier = Modifier.weight(1f)
                        )
                        PlotSummaryTile(
                            label = "Profit Dist.",
                            value = PkrFormatter.formatCompact(profitDistTotal),
                            color = PendingAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (uiState.projectPlotLedger.isEmpty()) {
                    item {
                        EmptyModuleCard(
                            title = "No Plot / Partnership Records",
                            subtitle = "Track Land Cost, Dealer Commission, Inteqal/Registry fees, and Partner % shares."
                        )
                    }
                } else {
                    items(uiState.projectPlotLedger, key = { it.recordId }) { record ->
                        PlotRecordCard(
                            record = record,
                            onDeleteClick = { onDeletePlot(record.recordId) }
                        )
                    }
                }
            }
        }

        if (effectiveSubTab == 0 || uiState.isAdmin) {
            ExtendedFloatingActionButton(
                onClick = {
                    if (effectiveSubTab == 0) showBoqDialog = true else showPlotDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Filled.Add, contentDescription = "Add Entry") },
                text = {
                    Text(
                        text = if (effectiveSubTab == 0) "+ Add BOQ Item" else "+ Plot / Partner Entry",
                        fontWeight = FontWeight.Bold
                    )
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("add_boq_plot_fab")
            )
        }
    }

    if (showBoqDialog) {
        AddBoqDialog(
            onDismiss = { showBoqDialog = false },
            onSave = { phase, head, qty, unit, rate ->
                onSaveBoq(null, phase, head, qty, unit, rate)
                showBoqDialog = false
            }
        )
    }

    if (showPlotDialog && uiState.isAdmin) {
        AddPlotDialog(
            onDismiss = { showPlotDialog = false },
            onSave = { date, cat, name, pct, amt, mode, ref, notes ->
                onSavePlot(null, date, cat, name, pct, amt, mode, ref, notes)
                showPlotDialog = false
            }
        )
    }
}

@Composable
private fun EstimatorLine(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        MonoPkrText(text = value, color = valueColor, fontSizeSp = 13)
    }
}

@Composable
private fun BoqItemCard(
    boq: ComputedBoqItem,
    isAdmin: Boolean,
    onDeleteClick: () -> Unit
) {
    val entity = boq.entity
    val progress = if (entity.budgetedCostPkr > 0.0) {
        (boq.actualSpentPkr / entity.budgetedCostPkr).toFloat().coerceIn(0f, 1f)
    } else 0f
    val barColor = when {
        boq.variancePkr < 0.0 -> DeficitRed
        progress >= 0.9f -> PendingAmber
        else -> MaterialTheme.colorScheme.primary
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
                    Text(entity.boqId, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    StatusPill(
                        text = entity.phase,
                        containerColor = AmberContainer,
                        contentColor = OnAmberContainer
                    )
                    StatusPillForKeyword(status = boq.computedStatus)
                }
                if (isAdmin) {
                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete BOQ Item", tint = DeficitRed)
                    }
                }
            }

            Text(text = entity.categoryHead, style = MaterialTheme.typography.titleMedium)

            Text(
                text = "Est: ${entity.estimatedQty} ${entity.unit} × ${PkrFormatter.format(entity.estimatedRatePkr)}",
                fontFamily = MonoFontFamily,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Budget vs Actual Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                if (progress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(barColor)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Budgeted", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    MonoPkrText(PkrFormatter.formatCompact(entity.budgetedCostPkr), fontSizeSp = 12)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Actual Spent", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    MonoPkrText(PkrFormatter.formatCompact(boq.actualSpentPkr), color = MaterialTheme.colorScheme.primary, fontSizeSp = 12)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Variance", style = MaterialTheme.typography.labelMedium, color = if (boq.variancePkr >= 0) SurplusGreen else DeficitRed)
                    MonoPkrText(
                        PkrFormatter.formatCompact(boq.variancePkr),
                        color = if (boq.variancePkr >= 0) SurplusGreen else DeficitRed,
                        fontSizeSp = 12
                    )
                }
            }
        }
    }
}

@Composable
private fun PlotSummaryTile(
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
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            MonoPkrText(value, color = color, fontSizeSp = 13)
        }
    }
}

@Composable
private fun PlotRecordCard(
    record: PlotPartnershipEntity,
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
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(record.recordId, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    StatusPill(
                        text = record.entryCategory,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete Plot Record", tint = DeficitRed)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(record.stakeholderName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${record.date} · ${record.paymentMode} · Ref: ${record.referenceNo.ifBlank { "N/A" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    MonoPkrText(PkrFormatter.format(record.amountPkr), color = MaterialTheme.colorScheme.primary, fontSizeSp = 14)
                    if (record.sharePercentage > 0.0) {
                        val displayPct = if (record.sharePercentage <= 1.0) {
                            record.sharePercentage * 100.0
                        } else {
                            record.sharePercentage
                        }
                        Text(
                            text = "Share: ${String.format(Locale.US, "%.1f", displayPct)}%",
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SurplusGreen
                        )
                    }
                }
            }

            if (record.notes.isNotBlank()) {
                Text(
                    text = record.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AddBoqDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Double, String, Double) -> Unit
) {
    var phase by remember { mutableStateOf(ErpConstants.BOQ_PHASES.first()) }
    var head by remember { mutableStateOf(ErpConstants.EXPENSE_CATEGORIES.first()) }
    var qtyText by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("Bags") }
    var rateText by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add BOQ Budget Line") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ErpDropdownField("Phase", phase, ErpConstants.BOQ_PHASES, { phase = it })
                ErpDropdownField("Category Head (matches Ledger)", head, ErpConstants.EXPENSE_CATEGORIES, { head = it })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) qtyText = it },
                        label = { Text("Est. Qty") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = rateText,
                    onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) rateText = it },
                    label = { Text("Est. Rate (PKR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (err != null) Text(err!!, color = DeficitRed, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val q = qtyText.toDoubleOrNull() ?: 0.0
                    val r = rateText.toDoubleOrNull() ?: 0.0
                    if (q <= 0.0 || r <= 0.0) {
                        err = "Enter valid estimated quantity and rate"
                        return@Button
                    }
                    onSave(phase, head, q, unit.ifBlank { "Nos" }, r)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) { Text("Save BOQ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddPlotDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double, Double, String, String, String) -> Unit
) {
    var date by remember { mutableStateOf(PkrFormatter.todayIso()) }
    var cat by remember { mutableStateOf(ErpConstants.PLOT_ENTRY_CATEGORIES.first()) }
    var stakeholder by remember { mutableStateOf("") }
    var sharePctText by remember { mutableStateOf("0") }
    var amountText by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("Bank Deposit") }
    var refNo by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Plot / Partnership Entry") },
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
                ErpDropdownField("Entry Category", cat, ErpConstants.PLOT_ENTRY_CATEGORIES, { cat = it })
                OutlinedTextField(
                    value = stakeholder,
                    onValueChange = { stakeholder = it; err = null },
                    label = { Text("Stakeholder / Partner / Dealer Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sharePctText,
                        onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) sharePctText = it },
                        label = { Text("Share %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) amountText = it },
                        label = { Text("Amount (PKR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1.4f)
                    )
                }
                ErpDropdownField("Payment Mode", mode, ErpConstants.PAYMENT_MODES, { mode = it })
                OutlinedTextField(
                    value = refNo,
                    onValueChange = { refNo = it },
                    label = { Text("Reference / Inteqal / Registry #") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    modifier = Modifier.fillMaxWidth()
                )
                if (err != null) Text(err!!, color = DeficitRed, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    val pct = sharePctText.toDoubleOrNull() ?: 0.0
                    if (stakeholder.isBlank() || amt <= 0.0) {
                        err = "Enter stakeholder name and valid amount"
                        return@Button
                    }
                    onSave(date, cat, stakeholder, pct, amt, mode, refNo, notes)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) { Text("Save Record") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
