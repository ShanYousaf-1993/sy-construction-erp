package com.example.data.remote

import com.example.data.model.AppConfigEntity
import com.example.data.model.BoqItemEntity
import com.example.data.model.CashExpenseEntity
import com.example.data.model.ErpTabs
import com.example.data.model.LaborLogEntity
import com.example.data.model.MaterialKhataEntity
import com.example.data.model.PlotPartnershipEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.UserEntity
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.InetAddress
import java.util.concurrent.TimeUnit

data class SyncAllPayload(
    val appConfig: List<AppConfigEntity>,
    val projects: List<ProjectEntity>,
    val users: List<UserEntity>,
    val ledger: List<CashExpenseEntity>,
    val materialKhata: List<MaterialKhataEntity>,
    val laborLogs: List<LaborLogEntity>,
    val boqItems: List<BoqItemEntity>,
    val plotLedger: List<PlotPartnershipEntity>
)

sealed class SyncResult<out T> {
    data class Success<T>(val data: T) : SyncResult<T>()
    data class Error(val message: String) : SyncResult<Nothing>()
}

class GoogleSheetsSyncClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val plainTextJsonMediaType = "text/plain;charset=utf-8".toMediaType()

    /**
     * Validates that the supplied Google Apps Script URL uses HTTPS and targets a safe public host.
     */
    fun validateWebAppUrl(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return "Google Apps Script Web App URL is not configured."
        val parsed = trimmed.toHttpUrlOrNull() ?: return "Invalid URL format."
        if (!parsed.isHttps) return "Only secure HTTPS URLs are allowed."
        val host = parsed.host.lowercase()
        if (host == "localhost" || host.endsWith(".local") || host.startsWith("127.") ||
            host.startsWith("10.") || host.startsWith("192.168.") || host.startsWith("169.254.")
        ) {
            return "Private or local network URLs are not permitted."
        }
        return null
    }

    private fun verifyResolvedHostIsPublic(host: String): Boolean {
        return try {
            val addresses = InetAddress.getAllByName(host)
            addresses.none {
                it.isAnyLocalAddress || it.isLoopbackAddress ||
                    it.isLinkLocalAddress || it.isSiteLocalAddress
            }
        } catch (_: Exception) {
            true
        }
    }

    suspend fun fetchAll(webAppUrl: String): SyncResult<SyncAllPayload> = withContext(Dispatchers.IO) {
        val validationError = validateWebAppUrl(webAppUrl)
        if (validationError != null) return@withContext SyncResult.Error(validationError)

        val baseUrl = webAppUrl.trim().toHttpUrlOrNull()
            ?: return@withContext SyncResult.Error("Invalid Web App URL.")
        if (!verifyResolvedHostIsPublic(baseUrl.host)) {
            return@withContext SyncResult.Error("Blocked non-public sync endpoint.")
        }

        val syncUrl = baseUrl.newBuilder()
            .setQueryParameter("action", "syncAll")
            .build()

        val request = Request.Builder()
            .url(syncUrl)
            .get()
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext SyncResult.Error("HTTP ${response.code}: Failed to fetch from Google Sheets.")
                }
                val body = response.body?.string().orEmpty().trim()
                if (body.isBlank()) {
                    return@withContext SyncResult.Error("Empty response from Google Apps Script.")
                }
                if (body.startsWith("<") || !body.startsWith("{")) {
                    return@withContext SyncResult.Error(
                        "Apps Script returned HTML instead of JSON. Re-deploy Web App with access set to Anyone."
                    )
                }
                val root = JSONObject(body)
                val status = root.optString("status", "")
                if (!status.equals("success", ignoreCase = true)) {
                    val msg = root.optString("message", "Google Sheets returned status: $status")
                    return@withContext SyncResult.Error(msg)
                }
                val data = root.optJSONObject("data") ?: JSONObject()
                SyncResult.Success(parseSyncAllData(data))
            }
        } catch (e: IOException) {
            SyncResult.Error("Network error: ${e.localizedMessage ?: "Unable to reach Google Sheets"}")
        } catch (e: Exception) {
            SyncResult.Error("Sync parse error: ${e.localizedMessage ?: "Malformed response"}")
        }
    }

    suspend fun postUpsert(webAppUrl: String, tab: String, recordJson: String): SyncResult<Unit> {
        val bodyObj = JSONObject().apply {
            put("action", "upsert")
            put("tab", tab)
            put("record", JSONObject(recordJson))
        }
        return postRawJson(webAppUrl, bodyObj.toString())
    }

    suspend fun postDelete(webAppUrl: String, tab: String, id: String): SyncResult<Unit> {
        val bodyObj = JSONObject().apply {
            put("action", "delete")
            put("tab", tab)
            put("id", id)
        }
        return postRawJson(webAppUrl, bodyObj.toString())
    }

    suspend fun postBulkSync(webAppUrl: String, dataObj: JSONObject): SyncResult<Unit> {
        val bodyObj = JSONObject().apply {
            put("action", "bulkSync")
            put("data", dataObj)
        }
        return postRawJson(webAppUrl, bodyObj.toString())
    }

    private suspend fun postRawJson(webAppUrl: String, jsonBody: String): SyncResult<Unit> =
        withContext(Dispatchers.IO) {
            val validationError = validateWebAppUrl(webAppUrl)
            if (validationError != null) return@withContext SyncResult.Error(validationError)

            val parsedUrl = webAppUrl.trim().toHttpUrlOrNull()
                ?: return@withContext SyncResult.Error("Invalid Web App URL.")
            if (!verifyResolvedHostIsPublic(parsedUrl.host)) {
                return@withContext SyncResult.Error("Blocked non-public sync endpoint.")
            }

            val request = Request.Builder()
                .url(parsedUrl)
                .post(jsonBody.toRequestBody(plainTextJsonMediaType))
                .build()

            try {
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@withContext SyncResult.Error("HTTP ${response.code}: Push to Google Sheets failed.")
                    }
                    val respText = response.body?.string().orEmpty().trim()
                    if (respText.isBlank()) {
                        return@withContext SyncResult.Error("Empty response from Google Apps Script doPost().")
                    }
                    if (respText.startsWith("<") || !respText.startsWith("{")) {
                        return@withContext SyncResult.Error(
                            "Apps Script doPost() returned HTML instead of JSON. Re-deploy Web App with Execute as: Me and Access: Anyone."
                        )
                    }
                    val obj = JSONObject(respText)
                    val status = obj.optString("status", "")
                    if (status.equals("error", ignoreCase = true) ||
                        (!status.equals("success", ignoreCase = true) && !status.equals("ok", ignoreCase = true))
                    ) {
                        return@withContext SyncResult.Error(
                            obj.optString("message", "Google Sheets rejected update (status: $status).")
                        )
                    }
                    SyncResult.Success(Unit)
                }
            } catch (e: IOException) {
                SyncResult.Error("Offline/Network error: ${e.localizedMessage ?: "Saved to queue"}")
            } catch (e: Exception) {
                SyncResult.Error("Sync error: ${e.localizedMessage ?: "Unexpected error"}")
            }
        }

    private fun parseSyncAllData(data: JSONObject): SyncAllPayload {
        val appConfig = parseArray(data.optJSONArray(ErpTabs.APP_CONFIG)) { obj ->
            val rawVal = if (obj.has("Config_Value") && !obj.isNull("Config_Value")) {
                obj.opt("Config_Value")?.toString() ?: ""
            } else ""
            AppConfigEntity(
                configKey = obj.optString("Config_Key"),
                configValue = rawVal,
                descriptionOrNotes = obj.optString("Description_Or_Notes")
            )
        }.filter { it.configKey.isNotBlank() }

        val projects = parseArray(data.optJSONArray(ErpTabs.PROJECTS)) { obj ->
            val area = obj.optDoubleSafe("Covered_Area_SqFt")
            val greyRate = obj.optDoubleSafe("Grey_Structure_Rate_PKR")
            val finRate = obj.optDoubleSafe("Finishing_Rate_PKR")
            val estGrey = obj.optDoubleSafe("Est_Grey_Cost_PKR", area * greyRate)
            val estFin = obj.optDoubleSafe("Est_Finishing_Cost_PKR", area * finRate)
            ProjectEntity(
                projectId = obj.optString("Project_ID"),
                projectName = obj.optString("Project_Name"),
                location = obj.optString("Location"),
                plotSizeMarla = obj.optDoubleSafe("Plot_Size_Marla"),
                coveredAreaSqFt = area,
                greyStructureRatePkr = greyRate,
                finishingRatePkr = finRate,
                estGreyCostPkr = estGrey,
                estFinishingCostPkr = estFin,
                totalEstBudgetPkr = obj.optDoubleSafe("Total_Est_Budget_PKR", estGrey + estFin),
                status = obj.optString("Status", "In Progress"),
                startDate = obj.optString("Start_Date")
            )
        }.filter { it.projectId.isNotBlank() }

        val users = parseArray(data.optJSONArray(ErpTabs.USERS)) { obj ->
            val rawPhone = obj.opt("Phone")?.toString()?.trim().orEmpty()
            val normalizedPhone = if (rawPhone.length == 10 && rawPhone.startsWith("3")) "0$rawPhone" else rawPhone
            val rawPin = obj.opt("PIN")?.toString()?.trim().orEmpty()
            UserEntity(
                userId = obj.optString("User_ID"),
                name = obj.optString("Name"),
                phone = normalizedPhone,
                role = obj.optString("Role", "Site Supervisor"),
                pin = rawPin,
                assignedProjectId = obj.optString("Assigned_Project_ID", "ALL"),
                status = obj.optString("Status", "Active")
            )
        }.filter { it.userId.isNotBlank() }

        val ledger = parseArray(data.optJSONArray(ErpTabs.CASH_EXPENSE_LEDGER)) { obj ->
            CashExpenseEntity(
                txnId = obj.optString("TXN_ID"),
                date = obj.optString("Date"),
                projectId = obj.optString("Project_ID"),
                type = obj.optString("Type", "Expense"),
                category = obj.optString("Category", "Others"),
                description = obj.optString("Description"),
                paymentAccount = obj.optString("Payment_Account", "Cash on Hand"),
                paymentMode = obj.optString("Payment_Mode", "Cash"),
                amountPkr = obj.optDoubleSafe("Amount_PKR"),
                vendorNotes = obj.optString("Vendor_Notes"),
                loggedBy = obj.optString("Logged_By"),
                approvalStatus = obj.optString("Approval_Status", "Approved")
            )
        }.filter { it.txnId.isNotBlank() }

        val material = parseArray(data.optJSONArray(ErpTabs.MATERIAL_VENDOR_KHATA)) { obj ->
            val qty = obj.optDoubleSafe("Quantity")
            val rate = obj.optDoubleSafe("Rate_PKR")
            val total = obj.optDoubleSafe("Total_Bill_PKR", qty * rate)
            val paid = obj.optDoubleSafe("Paid_Amount_PKR")
            val rem = obj.optDoubleSafe("Remaining_Udhaar_PKR", total - paid)
            MaterialKhataEntity(
                entryId = obj.optString("Entry_ID"),
                date = obj.optString("Date"),
                projectId = obj.optString("Project_ID"),
                supplierName = obj.optString("Supplier_Name"),
                materialItem = obj.optString("Material_Item"),
                quantity = qty,
                unit = obj.optString("Unit", "Bags"),
                ratePkr = rate,
                totalBillPkr = total,
                paidAmountPkr = paid,
                remainingUdhaarPkr = rem,
                paymentStatus = obj.optString("Payment_Status", computeKhataStatus(total, paid)),
                notes = obj.optString("Notes")
            )
        }.filter { it.entryId.isNotBlank() }

        val labor = parseArray(data.optJSONArray(ErpTabs.LABOR_THEKEDAR_LOG)) { obj ->
            val hazri = obj.optDoubleSafe("Attendance_Hazri", 1.0)
            val rate = obj.optDoubleSafe("Daily_Rate_Or_Milestone_PKR")
            val payable = obj.optDoubleSafe("Total_Payable_PKR", hazri * rate)
            val paid = obj.optDoubleSafe("Paid_PKR")
            LaborLogEntity(
                logId = obj.optString("Log_ID"),
                date = obj.optString("Date"),
                projectId = obj.optString("Project_ID"),
                workerOrThekedarName = obj.optString("Worker_Or_Thekedar_Name"),
                roleType = obj.optString("Role_Type", "Mistri"),
                attendanceHazri = hazri,
                dailyRateOrMilestonePkr = rate,
                totalPayablePkr = payable,
                paidPkr = paid,
                balancePkr = obj.optDoubleSafe("Balance_PKR", payable - paid),
                workDescription = obj.optString("Work_Description")
            )
        }.filter { it.logId.isNotBlank() }

        val boq = parseArray(data.optJSONArray(ErpTabs.BOQ_COST_ESTIMATOR)) { obj ->
            val qty = obj.optDoubleSafe("Estimated_Qty")
            val rate = obj.optDoubleSafe("Estimated_Rate_PKR")
            val budgeted = obj.optDoubleSafe("Budgeted_Cost_PKR", qty * rate)
            val actual = obj.optDoubleSafe("Actual_Spent_PKR")
            BoqItemEntity(
                boqId = obj.optString("BOQ_ID"),
                projectId = obj.optString("Project_ID"),
                phase = obj.optString("Phase", "Grey Structure"),
                categoryHead = obj.optString("Category_Head", "Others"),
                estimatedQty = qty,
                unit = obj.optString("Unit", "Nos"),
                estimatedRatePkr = rate,
                budgetedCostPkr = budgeted,
                actualSpentPkr = actual,
                variancePkr = obj.optDoubleSafe("Variance_PKR", budgeted - actual),
                status = obj.optString("Status", "On Track")
            )
        }.filter { it.boqId.isNotBlank() }

        val plot = parseArray(data.optJSONArray(ErpTabs.PLOT_PARTNERSHIP_LEDGER)) { obj ->
            PlotPartnershipEntity(
                recordId = obj.optString("Record_ID"),
                date = obj.optString("Date"),
                projectId = obj.optString("Project_ID"),
                entryCategory = obj.optString("Entry_Category", "Land Cost"),
                stakeholderName = obj.optString("Stakeholder_Name"),
                sharePercentage = obj.optDoubleSafe("Share_Percentage"),
                amountPkr = obj.optDoubleSafe("Amount_PKR"),
                paymentMode = obj.optString("Payment_Mode", "Bank Deposit"),
                referenceNo = obj.optString("Reference_No"),
                notes = obj.optString("Notes")
            )
        }.filter { it.recordId.isNotBlank() }

        return SyncAllPayload(
            appConfig = appConfig,
            projects = projects,
            users = users,
            ledger = ledger,
            materialKhata = material,
            laborLogs = labor,
            boqItems = boq,
            plotLedger = plot
        )
    }

    private fun <T> parseArray(array: JSONArray?, mapper: (JSONObject) -> T): List<T> {
        if (array == null) return emptyList()
        val list = ArrayList<T>(array.length())
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            list.add(mapper(item))
        }
        return list
    }

    private fun JSONObject.optDoubleSafe(key: String, fallback: Double = 0.0): Double {
        if (!has(key) || isNull(key)) return fallback
        val raw = opt(key)
        return when (raw) {
            is Number -> raw.toDouble()
            is String -> raw.replace(",", "").trim().toDoubleOrNull() ?: fallback
            else -> fallback
        }
    }

    companion object {
        fun computeKhataStatus(total: Double, paid: Double): String {
            return when {
                paid <= 0.0 -> "Unpaid"
                paid + 0.5 >= total -> "Paid"
                else -> "Partial"
            }
        }
    }
}
