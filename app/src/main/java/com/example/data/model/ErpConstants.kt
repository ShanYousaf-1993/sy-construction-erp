package com.example.data.model

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object ErpTabs {
    const val APP_CONFIG = "App_Config"
    const val PROJECTS = "Projects"
    const val USERS = "Users"
    const val CASH_EXPENSE_LEDGER = "Cash_Expense_Ledger"
    const val MATERIAL_VENDOR_KHATA = "Material_Vendor_Khata"
    const val LABOR_THEKEDAR_LOG = "Labor_Thekedar_Log"
    const val BOQ_COST_ESTIMATOR = "BOQ_Cost_Estimator"
    const val PLOT_PARTNERSHIP_LEDGER = "Plot_Partnership_Ledger"
}

object ErpRoles {
    const val OWNER = "Owner"
    const val ADMIN = "Admin"
    const val SITE_SUPERVISOR = "Site Supervisor"
    const val ACCOUNTANT = "Accountant"

    val ALL_ROLES = listOf(OWNER, ADMIN, SITE_SUPERVISOR, ACCOUNTANT)

    fun isPrivileged(role: String?): Boolean {
        return role.equals(ADMIN, ignoreCase = true) || role.equals(OWNER, ignoreCase = true)
    }
}

object ErpUserStatuses {
    const val ACTIVE = "Active"
    const val NON_ACTIVE = "Non Active"
    const val PENDING = "Pending"

    val ALL_STATUSES = listOf(ACTIVE, PENDING, NON_ACTIVE)

    fun isActive(status: String?): Boolean = status.equals(ACTIVE, ignoreCase = true)
    fun isPending(status: String?): Boolean = status.equals(PENDING, ignoreCase = true)
}

object ErpReleaseDefaults {
    const val DEFAULT_APK_DOWNLOAD_URL =
        "https://github.com/ShanYousaf-1993/sy-construction-erp/releases/download/latest/SY-Construction-ERP.apk"
}

object ErpConstants {
    val EXPENSE_CATEGORIES = listOf(
        "Cement & Concrete",
        "Steel / Saria",
        "Bricks / Awwal Eintein",
        "Sand / Ravi & Lawrencepur Rait",
        "Crush / Sargodha Bajri",
        "Labor / Mistri & Mazdoor",
        "Contractor / Thekedar Payment",
        "Electrical & Plumbing",
        "Woodwork & Marble/Tiles",
        "Transport & Cartage",
        "Commission / Registry & Legal",
        "Others"
    )

    val INFLOW_CATEGORIES = listOf(
        "Owner Equity",
        "Biyana",
        "Token",
        "Partner Share"
    )

    val PAYMENT_ACCOUNTS = listOf(
        "Bank Account",
        "Cash on Hand"
    )

    val PAYMENT_MODES = listOf(
        "Cash",
        "Online/Raast",
        "Cheque",
        "Bank Deposit"
    )

    val MATERIAL_UNITS = listOf(
        "Bags",
        "Tons",
        "Trolley",
        "CFT",
        "Nos"
    )

    val LABOR_ROLES = listOf(
        "Mistri",
        "Mazdoor",
        "Plumber",
        "Electrician",
        "Thekedar"
    )

    val HAZRI_OPTIONS = listOf(1.0, 0.5, 0.0)

    val BOQ_PHASES = listOf(
        "Grey Structure",
        "Finishing",
        "MEP"
    )

    val PLOT_ENTRY_CATEGORIES = listOf(
        "Land Cost",
        "Dealer Commission",
        "Transfer/Inteqal/Registry",
        "Partner Equity",
        "Profit/Share Distribution"
    )

    val PROJECT_STATUSES = listOf(
        "In Progress",
        "Active",
        "Grey Structure",
        "Finishing",
        "Planning",
        "Completed"
    )
}

object PkrFormatter {
    private val formatter = DecimalFormat("#,##0")

    fun format(amount: Double): String {
        val rounded = amount.roundToLong()
        return if (rounded < 0) {
            "-Rs ${formatter.format(abs(rounded))}"
        } else {
            "Rs ${formatter.format(rounded)}"
        }
    }

    fun formatCompact(amount: Double): String {
        val absVal = abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            absVal >= 10_000_000 -> "${sign}Rs ${String.format(Locale.US, "%.2f", absVal / 10_000_000)} Cr"
            absVal >= 100_000 -> "${sign}Rs ${String.format(Locale.US, "%.2f", absVal / 100_000)} Lac"
            else -> format(amount)
        }
    }

    fun todayIso(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
