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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CashExpenseEntity
import com.example.data.model.ErpRoles
import com.example.data.model.ErpUserStatuses
import com.example.data.model.PkrFormatter
import com.example.data.model.UserEntity
import com.example.ui.ErpUiState
import com.example.ui.components.AppVersionFooterCard
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.components.ErpDropdownField
import com.example.ui.components.MonoPkrText
import com.example.ui.components.StatusPill
import com.example.ui.theme.BankBg
import com.example.ui.theme.BankBlue
import com.example.ui.theme.CategoryPalette
import com.example.ui.theme.DeficitBg
import com.example.ui.theme.DeficitRed
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NavyAccent
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingBg
import com.example.ui.theme.SurplusBg
import com.example.ui.theme.SurplusGreen
import java.util.Locale

@Composable
fun DashboardScreen(
    uiState: ErpUiState,
    onApproveEntry: (CashExpenseEntity) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onApprovePendingUser: (user: UserEntity, role: String, status: String, projectId: String) -> Unit,
    onNewProjectClick: () -> Unit,
    onCheckUpdates: () -> Unit,
    onDownloadUpdate: () -> Unit
) {
    val project = uiState.activeProject

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Active Project Strip or Clean Empty-Project Callout
        if (project != null) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = project.location,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${project.plotSizeMarla.toInt()} Marla · ${project.coveredAreaSqFt.toInt()} Sq.Ft. · Budget ${PkrFormatter.formatCompact(project.totalEstBudgetPkr)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusPill(
                            text = project.status,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        } else {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, GoldHighlight.copy(alpha = 0.65f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "No Projects in Google Sheet Yet",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (uiState.isAdmin) {
                                "Your Google Sheet Projects tab is currently empty. Create your first project below and it will sync directly to Google Sheets."
                            } else {
                                "No active projects have been added to Google Sheets yet. Please ask your Admin to add a project."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (uiState.isAdmin) {
                            Button(
                                onClick = onNewProjectClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("create_first_project_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AddBusiness,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Create First Project", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // KPI 3 (Hero): Net Cashflow Balance with Executive Royal Navy / Crimson Gradient
        item {
            val isSurplus = uiState.netCashflow >= 0.0
            Card(
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSurplus) GoldHighlight.copy(alpha = 0.45f) else DeficitRed.copy(alpha = 0.6f)
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = if (isSurplus) {
                                    listOf(NavyDeep, NavyPrimary, NavyAccent)
                                } else {
                                    listOf(Color(0xFF450A0A), Color(0xFF7F1D1D), Color(0xFF991B1B))
                                }
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Net Cashflow Balance",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = Color.White.copy(alpha = 0.92f)
                                    )
                                )
                                Text(
                                    text = "Kul Aamdan minus Kharcha",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color.White.copy(alpha = 0.72f)
                                    )
                                )
                            }
                            Surface(
                                color = if (isSurplus) SurplusBg else DeficitBg,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isSurplus) Icons.Filled.Verified else Icons.Filled.Warning,
                                        contentDescription = null,
                                        tint = if (isSurplus) SurplusGreen else DeficitRed,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isSurplus) "HEALTHY SURPLUS" else "DEFICIT ALERT",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isSurplus) SurplusGreen else DeficitRed
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = PkrFormatter.format(uiState.netCashflow),
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 27.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isSurplus) "RECONCILED · Bank + Site Cash Active" else "Action Required · Review Outflows",
                            style = MaterialTheme.typography.labelSmall.copy(color = GoldHighlight)
                        )
                    }
                }
            }
        }

        // KPI 1 & 2: Incoming Cash & Total Expenses
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiMiniCard(
                    title = "Incoming Cash",
                    urdu = "Cash In / Aamdan",
                    amount = PkrFormatter.format(uiState.totalCashIn),
                    icon = Icons.Filled.ArrowDownward,
                    accentColor = SurplusGreen,
                    iconBg = SurplusBg,
                    modifier = Modifier.weight(1f)
                )
                KpiMiniCard(
                    title = "Total Expenses",
                    urdu = "Kul Kharcha",
                    amount = PkrFormatter.format(uiState.totalExpenses),
                    icon = Icons.Filled.ArrowUpward,
                    accentColor = DeficitRed,
                    iconBg = DeficitBg,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // KPI 4 & 5: Bank Account Balance & Cash on Hand / Site Cash
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiMiniCard(
                    title = "Bank Account",
                    urdu = "Bank Balance",
                    amount = PkrFormatter.format(uiState.bankBreakdown.net),
                    icon = Icons.Filled.AccountBalance,
                    accentColor = BankBlue,
                    iconBg = BankBg,
                    modifier = Modifier.weight(1f)
                )
                KpiMiniCard(
                    title = "Cash on Hand",
                    urdu = "Site Cash / Naqdi",
                    amount = PkrFormatter.format(uiState.cashOnHandBreakdown.net),
                    icon = Icons.Filled.AccountBalanceWallet,
                    accentColor = PendingAmber,
                    iconBg = PendingBg,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Owner/Admin Pending Staff Signups Queue (Role Tagging & Active/Non Active Control)
        if (uiState.isAdmin && uiState.pendingUsers.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, GoldHighlight)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BilingualSectionHeader(
                            title = "Pending Staff Approvals (${uiState.pendingUsers.size})",
                            romanUrdu = "Naye Users ko Role Tag aur Active Karein",
                            trailing = {
                                StatusPill(
                                    text = "OWNER ACTION",
                                    containerColor = PendingBg,
                                    contentColor = PendingAmber
                                )
                            }
                        )

                        val projectIds = listOf("ALL") + uiState.allProjects.map { it.projectId }
                        uiState.pendingUsers.forEach { pendingUser ->
                            PendingUserApprovalRow(
                                user = pendingUser,
                                projectIds = projectIds,
                                onApprove = { role, proj ->
                                    onApprovePendingUser(pendingUser, role, ErpUserStatuses.ACTIVE, proj)
                                },
                                onDeactivate = { role, proj ->
                                    onApprovePendingUser(pendingUser, role, ErpUserStatuses.NON_ACTIVE, proj)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Admin Pending Expense Approvals Queue
        if (uiState.isAdmin && uiState.pendingApprovals.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, PendingAmber.copy(alpha = 0.65f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BilingualSectionHeader(
                            title = "Pending Expense Approvals (${uiState.pendingApprovals.size})",
                            romanUrdu = "Supervisor Kharchay ki Manzoori",
                            trailing = {
                                StatusPill(
                                    text = "PENDING",
                                    containerColor = PendingBg,
                                    contentColor = PendingAmber
                                )
                            }
                        )

                        uiState.pendingApprovals.forEach { txn ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${txn.txnId} · ${txn.category}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = txn.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${txn.date} · By ${txn.loggedBy} · ${txn.paymentAccount}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        MonoPkrText(
                                            text = PkrFormatter.format(txn.amountPkr),
                                            color = DeficitRed,
                                            fontSizeSp = 15
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Button(
                                            onClick = { onApproveEntry(txn) },
                                            colors = ButtonDefaults.buttonColors(containerColor = SurplusGreen),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier.testTag("approve_${txn.txnId}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = "Approve",
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Approve", fontSize = 12.sp)
                                        }
                                        IconButton(
                                            onClick = { onDeleteEntry(txn.txnId) },
                                            modifier = Modifier.testTag("delete_pending_${txn.txnId}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = "Delete Pending Entry",
                                                tint = DeficitRed
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bank vs. Cash Breakdown Table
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BilingualSectionHeader(
                        title = "Bank vs. Cash Breakdown",
                        romanUrdu = "Bank Account aur Site Cash ka Muqabla"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Account",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.weight(1.1f)
                        )
                        Text(
                            text = "Inflow",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Outflow",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Net",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    BreakdownTableRow(
                        label = "Bank Account",
                        inflow = uiState.bankBreakdown.inflow,
                        outflow = uiState.bankBreakdown.outflow,
                        net = uiState.bankBreakdown.net
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    BreakdownTableRow(
                        label = "Cash on Hand",
                        inflow = uiState.cashOnHandBreakdown.inflow,
                        outflow = uiState.cashOnHandBreakdown.outflow,
                        net = uiState.cashOnHandBreakdown.net
                    )
                }
            }
        }

        // 12-Category Expense Chart & Table (% Share)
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BilingualSectionHeader(
                        title = "12-Category Expense Breakdown",
                        romanUrdu = "Mad-war Kharchay (% Share)"
                    )

                    if (uiState.totalExpenses > 0.0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            uiState.categoryBreakdown.filter { it.amount > 0.0 }.forEach { row ->
                                val weight = (row.amount / uiState.totalExpenses).toFloat().coerceAtLeast(0.01f)
                                Box(
                                    modifier = Modifier
                                        .weight(weight)
                                        .height(16.dp)
                                        .background(CategoryPalette[row.colorIndex % CategoryPalette.size])
                                )
                            }
                        }
                    }

                    uiState.categoryBreakdown.forEach { row ->
                        val barColor = CategoryPalette[row.colorIndex % CategoryPalette.size]
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(barColor, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${row.colorIndex + 1}. ${row.category}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = if (row.amount > 0.0) FontWeight.SemiBold else FontWeight.Normal
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${PkrFormatter.format(row.amount)} (${String.format(Locale.US, "%.1f", row.percentage)}%)",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = if (row.amount > 0.0) FontWeight.Bold else FontWeight.Normal,
                                    color = if (row.amount > 0.0) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                            ) {
                                val fraction = (row.percentage / 100.0).toFloat().coerceIn(0f, 1f)
                                if (fraction > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(fraction)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(barColor)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Version & Release Details Footer Card
        item {
            AppVersionFooterCard(
                updateInfo = uiState.appUpdateInfo,
                isSyncing = uiState.isSyncing,
                onCheckUpdates = onCheckUpdates,
                onDownloadUpdate = onDownloadUpdate
            )
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}

@Composable
private fun PendingUserApprovalRow(
    user: UserEntity,
    projectIds: List<String>,
    onApprove: (role: String, projectId: String) -> Unit,
    onDeactivate: (role: String, projectId: String) -> Unit
) {
    var selectedRole by remember(user.userId) { mutableStateOf(user.role.ifBlank { ErpRoles.SITE_SUPERVISOR }) }
    var selectedProject by remember(user.userId) {
        mutableStateOf(user.assignedProjectId.ifBlank { projectIds.lastOrNull() ?: "ALL" })
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${user.name} (${user.userId})",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Phone: ${user.phone} · Status: Pending",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(text = "PENDING", containerColor = PendingBg, contentColor = PendingAmber)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ErpDropdownField(
                    label = "Tag Role",
                    selectedValue = selectedRole,
                    options = ErpRoles.ALL_ROLES,
                    onOptionSelected = {
                        selectedRole = it
                        if (ErpRoles.isPrivileged(it)) selectedProject = "ALL"
                    },
                    modifier = Modifier.weight(1f)
                )
                ErpDropdownField(
                    label = "Project",
                    selectedValue = selectedProject,
                    options = projectIds,
                    onOptionSelected = { selectedProject = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onApprove(selectedRole, selectedProject) },
                    colors = ButtonDefaults.buttonColors(containerColor = SurplusGreen),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.HowToReg, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Activate", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = { onDeactivate(selectedRole, selectedProject) },
                    border = BorderStroke(1.dp, DeficitRed),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Block, contentDescription = null, tint = DeficitRed, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Non Active", color = DeficitRed, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun KpiMiniCard(
    title: String,
    urdu: String,
    amount: String,
    icon: ImageVector,
    accentColor: Color,
    iconBg: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(iconBg, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = urdu,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            MonoPkrText(
                text = amount,
                color = accentColor,
                fontSizeSp = 15
            )
        }
    }
}

@Composable
private fun BreakdownTableRow(
    label: String,
    inflow: Double,
    outflow: Double,
    net: Double
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.weight(1.1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = PkrFormatter.formatCompact(inflow),
            fontFamily = MonoFontFamily,
            fontSize = 11.sp,
            color = SurplusGreen,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
            maxLines = 1
        )
        Text(
            text = PkrFormatter.formatCompact(outflow),
            fontFamily = MonoFontFamily,
            fontSize = 11.sp,
            color = DeficitRed,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
            maxLines = 1
        )
        Text(
            text = PkrFormatter.formatCompact(net),
            fontFamily = MonoFontFamily,
            fontSize = 11.sp,
            color = if (net >= 0) MaterialTheme.colorScheme.primary else DeficitRed,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
            maxLines = 1
        )
    }
}
