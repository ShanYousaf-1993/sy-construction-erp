package com.example.data.model

object StarterData {
    val appConfig = listOf(
        AppConfigEntity("Latest_Version", "1.1.0", "Latest available app version"),
        AppConfigEntity("Min_Supported_Version", "1.0.0", "Minimum app version required to run without forced update"),
        AppConfigEntity("Force_Update", "false", "Set to TRUE to require users to update before continuing"),
        AppConfigEntity(
            "Release_Notes",
            "v1.1.0: Name + Phone + PIN Login & Sign Up with Owner Approval, Dual Mode (Light/Dark) Royal Navy & Gold UI, and Auto-Update Manager.",
            "Summary of changes in the latest release"
        ),
        AppConfigEntity(
            "APK_Or_PWA_Download_URL",
            ErpReleaseDefaults.DEFAULT_APK_DOWNLOAD_URL,
            "Admin updates this URL when publishing a new APK or PWA build"
        ),
        AppConfigEntity("Last_Updated", "2026-12-14", "Date of the last configuration update (YYYY-MM-DD)")
    )

    val projects = listOf(
        ProjectEntity(
            projectId = "PRJ-001",
            projectName = "8-Marla House Construction",
            location = "DHA Phase 6, Lahore",
            plotSizeMarla = 8.0,
            coveredAreaSqFt = 3200.0,
            greyStructureRatePkr = 2900.0,
            finishingRatePkr = 2500.0,
            estGreyCostPkr = 9_280_000.0,
            estFinishingCostPkr = 8_000_000.0,
            totalEstBudgetPkr = 17_280_000.0,
            status = "In Progress",
            startDate = "2026-10-01"
        ),
        ProjectEntity(
            projectId = "PRJ-002",
            projectName = "Commercial Shops Plaza",
            location = "Bahria Town Phase 8, Rawalpindi",
            plotSizeMarla = 10.0,
            coveredAreaSqFt = 4500.0,
            greyStructureRatePkr = 3200.0,
            finishingRatePkr = 2800.0,
            estGreyCostPkr = 14_400_000.0,
            estFinishingCostPkr = 12_600_000.0,
            totalEstBudgetPkr = 27_000_000.0,
            status = "In Progress",
            startDate = "2026-11-01"
        ),
        ProjectEntity(
            projectId = "PRJ-003",
            projectName = "Plot & Inheritance Ledger",
            location = "Gulberg III, Lahore",
            plotSizeMarla = 20.0,
            coveredAreaSqFt = 0.0,
            greyStructureRatePkr = 0.0,
            finishingRatePkr = 0.0,
            estGreyCostPkr = 0.0,
            estFinishingCostPkr = 0.0,
            totalEstBudgetPkr = 0.0,
            status = "Active",
            startDate = "2026-09-15"
        )
    )

    val users = listOf(
        UserEntity(
            userId = "USR-001",
            name = "Shan Yousaf",
            phone = "03234817434",
            role = ErpRoles.ADMIN,
            pin = "1122",
            assignedProjectId = "ALL",
            status = "Active"
        ),
        UserEntity(
            userId = "USR-002",
            name = "Imran Yousaf",
            phone = "03044117017",
            role = ErpRoles.SITE_SUPERVISOR,
            pin = "3344",
            assignedProjectId = "PRJ-001",
            status = "Active"
        )
    )

    val ledgerEntries = listOf(
        CashExpenseEntity("TXN-001", "2026-10-02", "PRJ-001", "Cash In", "Owner Equity", "Initial project capital deposit", "Bank Account", "Bank Deposit", 5_000_000.0, "Meezan Bank transfer", "Imran Malik", "Approved"),
        CashExpenseEntity("TXN-002", "2026-10-05", "PRJ-001", "Cash In", "Partner Share", "Partner contribution for grey structure", "Cash on Hand", "Cash", 1_500_000.0, "Received in site office", "Imran Malik", "Approved"),
        CashExpenseEntity("TXN-003", "2026-10-08", "PRJ-001", "Expense", "Cement & Concrete", "Maple Leaf Cement 300 bags", "Bank Account", "Online/Raast", 435_000.0, "Haji Building Material", "Usman Tariq", "Approved"),
        CashExpenseEntity("TXN-004", "2026-10-12", "PRJ-001", "Expense", "Steel / Saria", "Mughal Steel Saria 3.5 Tons", "Bank Account", "Cheque", 910_000.0, "Mughal Steel Traders", "Imran Malik", "Approved"),
        CashExpenseEntity("TXN-005", "2026-10-16", "PRJ-001", "Expense", "Bricks / Awwal Eintein", "20,000 Awwal bricks first batch", "Cash on Hand", "Cash", 360_000.0, "Al-Madina Bhatta", "Usman Tariq", "Approved"),
        CashExpenseEntity("TXN-006", "2026-10-20", "PRJ-001", "Expense", "Sand / Ravi & Lawrencepur Rait", "Lawrencepur & Ravi sand trolleys", "Cash on Hand", "Cash", 125_000.0, "Riaz Sand Supplier", "Usman Tariq", "Approved"),
        CashExpenseEntity("TXN-007", "2026-10-25", "PRJ-001", "Expense", "Crush / Sargodha Bajri", "Sargodha Margalla crush 2 trolleys", "Cash on Hand", "Cash", 180_000.0, "Sargodha Crush Plant", "Usman Tariq", "Approved"),
        CashExpenseEntity("TXN-008", "2026-11-02", "PRJ-002", "Cash In", "Biyana", "Shop #1 advance Biyana received", "Bank Account", "Online/Raast", 800_000.0, "Buyer: Dr. Azeem", "Imran Malik", "Approved"),
        CashExpenseEntity("TXN-009", "2026-11-05", "PRJ-002", "Expense", "Contractor / Thekedar Payment", "Grey structure milestone 1 payment", "Bank Account", "Cheque", 650_000.0, "Thekedar Haji Akram", "Bilal Ahmed", "Approved"),
        CashExpenseEntity("TXN-010", "2026-11-10", "PRJ-001", "Expense", "Labor / Mistri & Mazdoor", "Weekly Mistri & Mazdoor hazri", "Cash on Hand", "Cash", 95_000.0, "Site labor team", "Usman Tariq", "Approved"),
        CashExpenseEntity("TXN-011", "2026-11-15", "PRJ-002", "Expense", "Electrical & Plumbing", "UPVC pipes and electrical conduits", "Cash on Hand", "Cash", 145_000.0, "Sajjad Electric & Sanitary", "Bilal Ahmed", "Approved"),
        CashExpenseEntity("TXN-012", "2026-11-20", "PRJ-002", "Expense", "Woodwork & Marble/Tiles", "Main entrance marble & steps", "Bank Account", "Online/Raast", 210_000.0, "Pak Marble Works", "Bilal Ahmed", "Pending")
    )

    val materialKhata = listOf(
        MaterialKhataEntity("MAT-001", "2026-10-08", "PRJ-001", "Haji Building Material", "Maple Leaf Cement", 300.0, "Bags", 1450.0, 435_000.0, 435_000.0, 0.0, "Paid", "Delivered at DHA site"),
        MaterialKhataEntity("MAT-002", "2026-10-12", "PRJ-001", "Mughal Steel Traders", "Mughal Steel Saria 60 Grade", 3.5, "Tons", 260_000.0, 910_000.0, 910_000.0, 0.0, "Paid", "12mm & 16mm bars"),
        MaterialKhataEntity("MAT-003", "2026-10-18", "PRJ-002", "Al-Madina Bhatta", "Awwal Bricks", 15000.0, "Nos", 18.0, 270_000.0, 150_000.0, 120_000.0, "Partial", "Remaining udhaar due next week"),
        MaterialKhataEntity("MAT-004", "2026-11-08", "PRJ-002", "Sargodha Crush Plant", "Sargodha Bajri 1/2 inch", 1200.0, "CFT", 150.0, 180_000.0, 100_000.0, 80_000.0, "Partial", "2 dumpers unloaded")
    )

    val laborLogs = listOf(
        LaborLogEntity("LAB-001", "2026-11-08", "PRJ-001", "Ustad Aslam", "Mistri", 6.0, 2500.0, 15_000.0, 15_000.0, 0.0, "Brickwork ground floor"),
        LaborLogEntity("LAB-002", "2026-11-08", "PRJ-001", "Rashid & Team (4)", "Mazdoor", 24.0, 1500.0, 36_000.0, 30_000.0, 6_000.0, "Mortar mixing & brick shifting"),
        LaborLogEntity("LAB-003", "2026-11-05", "PRJ-002", "Thekedar Haji Akram", "Thekedar", 1.0, 650_000.0, 650_000.0, 650_000.0, 0.0, "Plinth beam & slab milestone"),
        LaborLogEntity("LAB-004", "2026-11-12", "PRJ-002", "Kala Electrician", "Electrician", 4.0, 2500.0, 10_000.0, 8_000.0, 2_000.0, "Conduit piping in shops")
    )

    val boqItems = listOf(
        BoqItemEntity("BOQ-001", "PRJ-001", "Grey Structure", "Cement & Concrete", 1200.0, "Bags", 1450.0, 1_740_000.0, 435_000.0, 1_305_000.0, "Under Budget"),
        BoqItemEntity("BOQ-002", "PRJ-001", "Grey Structure", "Steel / Saria", 8.0, "Tons", 260_000.0, 2_080_000.0, 910_000.0, 1_170_000.0, "Under Budget"),
        BoqItemEntity("BOQ-003", "PRJ-001", "Grey Structure", "Bricks / Awwal Eintein", 75000.0, "Nos", 18.0, 1_350_000.0, 360_000.0, 990_000.0, "Under Budget"),
        BoqItemEntity("BOQ-004", "PRJ-002", "MEP", "Electrical & Plumbing", 1.0, "Lump Sum", 450_000.0, 450_000.0, 145_000.0, 305_000.0, "Under Budget"),
        BoqItemEntity("BOQ-005", "PRJ-002", "Finishing", "Woodwork & Marble/Tiles", 1800.0, "SqFt", 350.0, 630_000.0, 210_000.0, 420_000.0, "Under Budget")
    )

    val plotPartnershipLedger = listOf(
        PlotPartnershipEntity("PLT-001", "2026-09-15", "PRJ-003", "Land Cost", "Imran Malik", 0.5, 5_500_000.0, "Cheque", "CHQ-992101", "50% plot purchase share"),
        PlotPartnershipEntity("PLT-002", "2026-09-15", "PRJ-003", "Partner Equity", "Shan Raza", 0.5, 5_500_000.0, "Bank Deposit", "IBFT-44582", "50% plot purchase share"),
        PlotPartnershipEntity("PLT-003", "2026-09-22", "PRJ-003", "Transfer/Inteqal/Registry", "Sub-Registrar Gulberg", 0.0, 325_000.0, "Bank Deposit", "CHALLAN-771", "Stamp duty & registry fees")
    )
}
