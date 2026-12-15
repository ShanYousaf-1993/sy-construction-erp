package com.example.data.model

/**
 * Minimal offline-only fallback config and default users before the first Google Sheet sync runs.
 * Projects, Ledger, Material Khata, Labor, BOQ, and Plot records are loaded 100% live from Google Sheets.
 */
object StarterData {
    val appConfig = listOf(
        AppConfigEntity("Latest_Version", "1.0.0", "Latest available app version"),
        AppConfigEntity("Min_Supported_Version", "1.0.0", "Minimum app version required to run without forced update"),
        AppConfigEntity("Force_Update", "false", "Set to TRUE to require users to update before continuing"),
        AppConfigEntity(
            "Release_Notes",
            "Initial release of SY Construction & Real Estate ERP with offline sync, Material Khata, Labor Hazri, BOQ, and Cashflow Dashboard.",
            "Summary of changes in the latest release"
        ),
        AppConfigEntity(
            "APK_Or_PWA_Download_URL",
            ErpReleaseDefaults.DEFAULT_APK_DOWNLOAD_URL,
            "Admin updates this URL when publishing a new APK or PWA build"
        ),
        AppConfigEntity("Last_Updated", "2026-12-14", "Date of the last configuration update (YYYY-MM-DD)")
    )

    val users = listOf(
        UserEntity(
            userId = "USR-001",
            name = "Shan Yousaf",
            phone = "03234817434",
            role = ErpRoles.ADMIN,
            pin = "1122",
            assignedProjectId = "ALL",
            status = ErpUserStatuses.ACTIVE
        ),
        UserEntity(
            userId = "USR-002",
            name = "Imran Yousaf",
            phone = "03044117017",
            role = ErpRoles.SITE_SUPERVISOR,
            pin = "3344",
            assignedProjectId = "PRJ-001",
            status = ErpUserStatuses.ACTIVE
        )
    )
}
