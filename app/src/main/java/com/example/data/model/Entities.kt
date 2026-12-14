package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@Entity(tableName = "projects")
@JsonClass(generateAdapter = true)
data class ProjectEntity(
    @PrimaryKey
    @Json(name = "Project_ID") val projectId: String,
    @Json(name = "Project_Name") val projectName: String,
    @Json(name = "Location") val location: String,
    @Json(name = "Plot_Size_Marla") val plotSizeMarla: Double,
    @Json(name = "Covered_Area_SqFt") val coveredAreaSqFt: Double,
    @Json(name = "Grey_Structure_Rate_PKR") val greyStructureRatePkr: Double,
    @Json(name = "Finishing_Rate_PKR") val finishingRatePkr: Double,
    @Json(name = "Est_Grey_Cost_PKR") val estGreyCostPkr: Double = coveredAreaSqFt * greyStructureRatePkr,
    @Json(name = "Est_Finishing_Cost_PKR") val estFinishingCostPkr: Double = coveredAreaSqFt * finishingRatePkr,
    @Json(name = "Total_Est_Budget_PKR") val totalEstBudgetPkr: Double =
        (coveredAreaSqFt * greyStructureRatePkr) + (coveredAreaSqFt * finishingRatePkr),
    @Json(name = "Status") val status: String,
    @Json(name = "Start_Date") val startDate: String
)

@Entity(tableName = "users")
@JsonClass(generateAdapter = true)
data class UserEntity(
    @PrimaryKey
    @Json(name = "User_ID") val userId: String,
    @Json(name = "Name") val name: String,
    @Json(name = "Phone") val phone: String,
    @Json(name = "Role") val role: String,
    @Json(name = "PIN") val pin: String,
    @Json(name = "Assigned_Project_ID") val assignedProjectId: String,
    @Json(name = "Status") val status: String
)

@Entity(tableName = "cash_expense_ledger")
@JsonClass(generateAdapter = true)
data class CashExpenseEntity(
    @PrimaryKey
    @Json(name = "TXN_ID") val txnId: String,
    @Json(name = "Date") val date: String,
    @Json(name = "Project_ID") val projectId: String,
    @Json(name = "Type") val type: String, // "Cash In" or "Expense"
    @Json(name = "Category") val category: String,
    @Json(name = "Description") val description: String,
    @Json(name = "Payment_Account") val paymentAccount: String, // "Bank Account" or "Cash on Hand"
    @Json(name = "Payment_Mode") val paymentMode: String, // "Cash", "Online/Raast", "Cheque", "Bank Deposit"
    @Json(name = "Amount_PKR") val amountPkr: Double,
    @Json(name = "Vendor_Notes") val vendorNotes: String,
    @Json(name = "Logged_By") val loggedBy: String,
    @Json(name = "Approval_Status") val approvalStatus: String // "Approved" or "Pending"
)

@Entity(tableName = "material_vendor_khata")
@JsonClass(generateAdapter = true)
data class MaterialKhataEntity(
    @PrimaryKey
    @Json(name = "Entry_ID") val entryId: String,
    @Json(name = "Date") val date: String,
    @Json(name = "Project_ID") val projectId: String,
    @Json(name = "Supplier_Name") val supplierName: String,
    @Json(name = "Material_Item") val materialItem: String,
    @Json(name = "Quantity") val quantity: Double,
    @Json(name = "Unit") val unit: String,
    @Json(name = "Rate_PKR") val ratePkr: Double,
    @Json(name = "Total_Bill_PKR") val totalBillPkr: Double = quantity * ratePkr,
    @Json(name = "Paid_Amount_PKR") val paidAmountPkr: Double,
    @Json(name = "Remaining_Udhaar_PKR") val remainingUdhaarPkr: Double = (quantity * ratePkr) - paidAmountPkr,
    @Json(name = "Payment_Status") val paymentStatus: String, // "Paid", "Partial", "Unpaid"
    @Json(name = "Notes") val notes: String
)

@Entity(tableName = "labor_thekedar_log")
@JsonClass(generateAdapter = true)
data class LaborLogEntity(
    @PrimaryKey
    @Json(name = "Log_ID") val logId: String,
    @Json(name = "Date") val date: String,
    @Json(name = "Project_ID") val projectId: String,
    @Json(name = "Worker_Or_Thekedar_Name") val workerOrThekedarName: String,
    @Json(name = "Role_Type") val roleType: String,
    @Json(name = "Attendance_Hazri") val attendanceHazri: Double,
    @Json(name = "Daily_Rate_Or_Milestone_PKR") val dailyRateOrMilestonePkr: Double,
    @Json(name = "Total_Payable_PKR") val totalPayablePkr: Double = attendanceHazri * dailyRateOrMilestonePkr,
    @Json(name = "Paid_PKR") val paidPkr: Double,
    @Json(name = "Balance_PKR") val balancePkr: Double = (attendanceHazri * dailyRateOrMilestonePkr) - paidPkr,
    @Json(name = "Work_Description") val workDescription: String
)

@Entity(tableName = "boq_cost_estimator")
@JsonClass(generateAdapter = true)
data class BoqItemEntity(
    @PrimaryKey
    @Json(name = "BOQ_ID") val boqId: String,
    @Json(name = "Project_ID") val projectId: String,
    @Json(name = "Phase") val phase: String, // "Grey Structure", "Finishing", "MEP"
    @Json(name = "Category_Head") val categoryHead: String,
    @Json(name = "Estimated_Qty") val estimatedQty: Double,
    @Json(name = "Unit") val unit: String,
    @Json(name = "Estimated_Rate_PKR") val estimatedRatePkr: Double,
    @Json(name = "Budgeted_Cost_PKR") val budgetedCostPkr: Double = estimatedQty * estimatedRatePkr,
    @Json(name = "Actual_Spent_PKR") val actualSpentPkr: Double = 0.0,
    @Json(name = "Variance_PKR") val variancePkr: Double = (estimatedQty * estimatedRatePkr) - actualSpentPkr,
    @Json(name = "Status") val status: String
)

@Entity(tableName = "plot_partnership_ledger")
@JsonClass(generateAdapter = true)
data class PlotPartnershipEntity(
    @PrimaryKey
    @Json(name = "Record_ID") val recordId: String,
    @Json(name = "Date") val date: String,
    @Json(name = "Project_ID") val projectId: String,
    @Json(name = "Entry_Category") val entryCategory: String,
    @Json(name = "Stakeholder_Name") val stakeholderName: String,
    @Json(name = "Share_Percentage") val sharePercentage: Double,
    @Json(name = "Amount_PKR") val amountPkr: Double,
    @Json(name = "Payment_Mode") val paymentMode: String,
    @Json(name = "Reference_No") val referenceNo: String,
    @Json(name = "Notes") val notes: String
)

@Entity(tableName = "app_config")
@JsonClass(generateAdapter = true)
data class AppConfigEntity(
    @PrimaryKey
    @Json(name = "Config_Key") val configKey: String,
    @Json(name = "Config_Value") val configValue: String,
    @Json(name = "Description_Or_Notes") val descriptionOrNotes: String = ""
)

@Entity(tableName = "offline_sync_queue")
data class OfflineSyncQueueEntity(
    @PrimaryKey(autoGenerate = true) val queueId: Long = 0,
    val action: String, // "upsert" or "delete"
    val tabName: String,
    val recordId: String,
    val payloadJson: String,
    val createdAt: Long = System.currentTimeMillis()
)
