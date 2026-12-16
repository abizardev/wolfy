package com.example.data.local

import java.util.Calendar

object DemoDataSeeder {

    fun defaultCategories(): List<CategoryEntity> = listOf(
        // Expense categories
        CategoryEntity(name = "Foods", type = "EXPENSE", iconKey = "restaurant", colorHex = 0xFFD98A16),
        CategoryEntity(name = "Transport", type = "EXPENSE", iconKey = "directions_car", colorHex = 0xFF1F9D4C),
        CategoryEntity(name = "Household", type = "EXPENSE", iconKey = "home", colorHex = 0xFF2B6CB0),
        CategoryEntity(name = "Subscriptions", type = "EXPENSE", iconKey = "autorenew", colorHex = 0xFFE5532E),
        CategoryEntity(name = "Health", type = "EXPENSE", iconKey = "health", colorHex = 0xFF16A085),
        CategoryEntity(name = "Fashion", type = "EXPENSE", iconKey = "checkroom", colorHex = 0xFFE06D2B),
        CategoryEntity(name = "Travel", type = "EXPENSE", iconKey = "flight", colorHex = 0xFFD64B8A),
        CategoryEntity(name = "Internet", type = "EXPENSE", iconKey = "wifi", colorHex = 0xFF4F5FD6),
        CategoryEntity(name = "Installment", type = "EXPENSE", iconKey = "payments", colorHex = 0xFF8A5A2B),
        CategoryEntity(name = "Entertainment", type = "EXPENSE", iconKey = "movie", colorHex = 0xFF7B4AC9),
        // Income categories
        CategoryEntity(name = "Salary", type = "INCOME", iconKey = "work", colorHex = 0xFF157A3D),
        CategoryEntity(name = "Freelance", type = "INCOME", iconKey = "laptop", colorHex = 0xFF2B6CB0),
        CategoryEntity(name = "Dividend", type = "INCOME", iconKey = "trending_up", colorHex = 0xFF16A085),
        CategoryEntity(name = "Bonus", type = "INCOME", iconKey = "card_giftcard", colorHex = 0xFFD98A16),
        CategoryEntity(name = "Reimbursement", type = "INCOME", iconKey = "replay", colorHex = 0xFF605796),
        // Asset categories
        CategoryEntity(name = "Cash", type = "ASSET", iconKey = "payments", colorHex = 0xFFE06D2B),
        CategoryEntity(name = "Savings", type = "ASSET", iconKey = "account_balance", colorHex = 0xFF5D4EA6),
        CategoryEntity(name = "Investment", type = "ASSET", iconKey = "trending_up", colorHex = 0xFF169C68),
        CategoryEntity(name = "Stock", type = "ASSET", iconKey = "bar_chart", colorHex = 0xFFE09F1F),
        CategoryEntity(name = "Bonds", type = "ASSET", iconKey = "description", colorHex = 0xFF1E8E3E),
        CategoryEntity(name = "Property", type = "ASSET", iconKey = "home", colorHex = 0xFF2B7CD3),
        CategoryEntity(name = "Vehicle", type = "ASSET", iconKey = "directions_car", colorHex = 0xFFD93F3F)
    )

    fun demoCards(): List<CardEntity> = listOf(
        // 7 Credit Cards (Bank Utama — real Indonesian card art)
        CardEntity(
            bankName = "BCA",
            productName = "Platinum Mastercard",
            cardType = "CREDIT",
            currency = "IDR",
            balanceOrLimit = 40_000_000L,
            usedAmount = 3_058_100L,
            installmentsAmount = 7_200_000L,
            designPreset = "ID_BCA_PLATINUM",
            accentHex = 0xFF1C1C1E,
            dueDay = 22,
            isPaidThisMonth = true,
            sortOrder = 0,
            usageCount = 18,
            isDemo = true
        ),
        CardEntity(
            bankName = "Mandiri",
            productName = "Visa Platinum (2026)",
            cardType = "CREDIT",
            currency = "IDR",
            balanceOrLimit = 25_000_000L,
            usedAmount = 4_501_300L,
            installmentsAmount = 0L,
            designPreset = "ID_MANDIRI_PLATINUM",
            accentHex = 0xFF2B241E,
            dueDay = 20,
            isPaidThisMonth = true,
            sortOrder = 1,
            usageCount = 14,
            isDemo = true
        ),
        CardEntity(
            bankName = "BNI",
            productName = "Visa Platinum",
            cardType = "CREDIT",
            currency = "IDR",
            balanceOrLimit = 18_000_000L,
            usedAmount = 3_702_700L,
            installmentsAmount = 0L,
            designPreset = "ID_BNI_PLATINUM",
            accentHex = 0xFF14181C,
            dueDay = 18,
            isPaidThisMonth = true,
            sortOrder = 2,
            usageCount = 12,
            isDemo = true
        ),
        CardEntity(
            bankName = "Danamon",
            productName = "JCB Precious",
            cardType = "CREDIT",
            currency = "IDR",
            balanceOrLimit = 15_000_000L,
            usedAmount = 3_021_700L,
            installmentsAmount = 0L,
            designPreset = "ID_DANAMON_JCB",
            accentHex = 0xFF14181C,
            dueDay = 15,
            isPaidThisMonth = true,
            sortOrder = 3,
            usageCount = 9,
            isDemo = true
        ),
        CardEntity(
            bankName = "BRI",
            productName = "Platinum Mastercard",
            cardType = "CREDIT",
            currency = "IDR",
            balanceOrLimit = 16_000_000L,
            usedAmount = 2_596_376L,
            installmentsAmount = 0L,
            designPreset = "ID_BRI_PLATINUM",
            accentHex = 0xFF6B7280,
            dueDay = 25,
            isPaidThisMonth = true,
            sortOrder = 4,
            usageCount = 7,
            isDemo = true
        ),
        CardEntity(
            bankName = "CIMB Niaga",
            productName = "Platinum Mastercard",
            cardType = "CREDIT",
            currency = "IDR",
            balanceOrLimit = 12_000_000L,
            usedAmount = 1_460_197L,
            installmentsAmount = 0L,
            designPreset = "ID_CIMB_PLATINUM",
            accentHex = 0xFF52525B,
            dueDay = 12,
            isPaidThisMonth = true,
            sortOrder = 5,
            usageCount = 11,
            isDemo = true
        ),
        CardEntity(
            bankName = "Permata",
            productName = "ME Credit",
            cardType = "CREDIT",
            currency = "IDR",
            balanceOrLimit = 12_000_000L,
            usedAmount = 1_460_198L,
            installmentsAmount = 0L,
            designPreset = "ID_PERMATA_CREDIT",
            accentHex = 0xFF0E0E10,
            dueDay = 20,
            isPaidThisMonth = true,
            sortOrder = 6,
            usageCount = 6,
            isDemo = true
        ),
        // 6 Debit Cards (Bank Utama, Bank Digital, Bank Lain)
        CardEntity(
            bankName = "BRI",
            productName = "BritAma Debit Mastercard",
            cardType = "DEBIT",
            currency = "IDR",
            balanceOrLimit = 58_450_000L,
            usedAmount = 4_200_000L,
            designPreset = "ID_BRI_BRITAMA",
            accentHex = 0xFF1E2B42,
            sortOrder = 7,
            usageCount = 22,
            isDemo = true
        ),
        CardEntity(
            bankName = "blu",
            productName = "bluDebit Card",
            cardType = "DEBIT",
            currency = "IDR",
            balanceOrLimit = 31_250_000L,
            usedAmount = 1_850_000L,
            designPreset = "ID_BLU_DEBIT",
            accentHex = 0xFF00ACC1,
            sortOrder = 8,
            usageCount = 15,
            isDemo = true
        ),
        CardEntity(
            bankName = "Jago",
            productName = "Debit",
            cardType = "DEBIT",
            currency = "IDR",
            balanceOrLimit = 22_186_057L,
            usedAmount = 940_000L,
            designPreset = "ID_JAGO_DEBIT",
            accentHex = 0xFFF5A623,
            sortOrder = 9,
            usageCount = 10,
            isDemo = true
        ),
        CardEntity(
            bankName = "OCBC",
            productName = "Nyala Global Debit",
            cardType = "DEBIT",
            currency = "IDR",
            balanceOrLimit = 14_500_000L,
            usedAmount = 620_000L,
            designPreset = "ID_OCBC_NYALA",
            accentHex = 0xFFD91E18,
            sortOrder = 10,
            usageCount = 8,
            isDemo = true
        ),
        CardEntity(
            bankName = "SeaBank",
            productName = "Debit",
            cardType = "DEBIT",
            currency = "IDR",
            balanceOrLimit = 9_400_000L,
            usedAmount = 410_000L,
            designPreset = "ID_SEABANK_DEBIT",
            accentHex = 0xFFFF6600,
            sortOrder = 11,
            usageCount = 6,
            isDemo = true
        ),
        CardEntity(
            bankName = "Jenius",
            productName = "Debit",
            cardType = "DEBIT",
            currency = "IDR",
            balanceOrLimit = 7_600_000L,
            usedAmount = 320_000L,
            designPreset = "ID_JENIUS_DEBIT",
            accentHex = 0xFFFF5722,
            sortOrder = 12,
            usageCount = 4,
            isDemo = true
        ),
        // 3 E-Wallets (GoPay, OVO, DANA)
        CardEntity(
            bankName = "GoPay",
            productName = "E-Wallet",
            cardType = "EWALLET",
            currency = "IDR",
            balanceOrLimit = 1_062_500L,
            usedAmount = 480_000L,
            designPreset = "ID_GOPAY",
            accentHex = 0xFF00AED6,
            sortOrder = 13,
            usageCount = 19,
            isDemo = true
        ),
        CardEntity(
            bankName = "OVO",
            productName = "E-Wallet",
            cardType = "EWALLET",
            currency = "IDR",
            balanceOrLimit = 640_000L,
            usedAmount = 210_000L,
            designPreset = "ID_OVO",
            accentHex = 0xFF4C3494,
            sortOrder = 14,
            usageCount = 11,
            isDemo = true
        ),
        CardEntity(
            bankName = "DANA",
            productName = "E-Wallet",
            cardType = "EWALLET",
            currency = "IDR",
            balanceOrLimit = 850_000L,
            usedAmount = 195_000L,
            designPreset = "ID_DANA",
            accentHex = 0xFF118EEA,
            sortOrder = 15,
            usageCount = 9,
            isDemo = true
        ),
        // Other: PayLater + Cash
        CardEntity(
            bankName = "Shopee",
            productName = "SPayLater",
            cardType = "PAYLATER",
            currency = "IDR",
            balanceOrLimit = 12_000_000L,
            usedAmount = 2_207_850L,
            designPreset = "ID_SPAYLATER",
            accentHex = 0xFFEE4D2D,
            dueDay = 5,
            isPaidThisMonth = false,
            sortOrder = 16,
            usageCount = 8,
            isDemo = true
        ),
        CardEntity(
            bankName = "GoPay",
            productName = "GoPay Later",
            cardType = "PAYLATER",
            currency = "IDR",
            balanceOrLimit = 6_000_000L,
            usedAmount = 750_000L,
            designPreset = "ID_GOPAY_LATER",
            accentHex = 0xFF008B8B,
            dueDay = 1,
            isPaidThisMonth = true,
            sortOrder = 17,
            usageCount = 5,
            isDemo = true
        ),
        CardEntity(
            bankName = "Cash",
            productName = "Daily Wallet",
            cardType = "CASH",
            currency = "IDR",
            balanceOrLimit = 5_991_850L,
            usedAmount = 540_000L,
            designPreset = "EMERALD_CASH",
            accentHex = 0xFF336652,
            sortOrder = 18,
            usageCount = 16,
            isDemo = true
        )
    )

    private fun dateMillis(year: Int, monthZeroBased: Int, day: Int, hour: Int = 12, min: Int = 0): Long {
        val c = Calendar.getInstance()
        c.set(year, monthZeroBased, day, hour, min, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    fun demoTransactions(): List<TransactionEntity> = listOf(
        // Dec 2026 transactions (current month matching screenshots 036 & 043)
        TransactionEntity(
            type = "EXPENSE", amount = 425_000L, currency = "IDR",
            description = "Dinner at Izakaya", cardName = "BCA", category = "Foods",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 14, 19, 30), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 385_000L, currency = "IDR",
            description = "Grocery run GrandLucky", cardName = "BCA Prioritas", category = "Household",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 14, 15, 10), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 166_800L, currency = "IDR",
            description = "Bluebird Airport Express", cardName = "DBS", category = "Transport",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 14, 9, 20), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 14_800_000L, currency = "IDR",
            description = "ANA Tokyo Flights & Hotel", cardName = "BCA", category = "Travel",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 12, 14, 0), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 3_600_000L, currency = "IDR",
            description = "MacBook Pro 0% Installment 4/12", cardName = "BCA", category = "Installment",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 11, 10, 0), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 2_890_000L, currency = "IDR",
            description = "IKEA Home Organizer & Linen", cardName = "OCBC", category = "Household",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 10, 16, 45), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 1_600_000L, currency = "IDR",
            description = "Team Offsite Lunch (Claimable)", cardName = "DBS", category = "Foods",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 9, 13, 15),
            isReimbursable = true, isReimbursed = false, isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 2_540_000L, currency = "IDR",
            description = "Sushi & Coffee Week", cardName = "BCA", category = "Foods",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 8, 18, 20), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 2_120_000L, currency = "IDR",
            description = "Uniqlo Winter Jacket", cardName = "Mandiri", category = "Fashion",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 7, 15, 0), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 1_450_000L, currency = "IDR",
            description = "Health Checkup Lab", cardName = "BRI", category = "Health",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 5, 11, 0), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 1_350_000L, currency = "IDR",
            description = "Shell V-Power & Toll Topup", cardName = "Danamon", category = "Transport",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 4, 8, 40), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 695_200L, currency = "IDR",
            description = "PLN Pascabayar Dec", cardName = "BCA Prioritas", category = "Household",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 3, 9, 0), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 548_038L, currency = "IDR",
            description = "Cloud & Streaming Subscriptions", cardName = "DBS", category = "Subscriptions",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 2, 7, 30), isDemo = true
        ),
        // Foreign currency transaction for "By currency" section
        TransactionEntity(
            type = "EXPENSE", amount = 105_300L, currency = "JPY",
            description = "JR Pass & Shibuya Hotel Deposit", cardName = "OCBC", category = "Travel",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 6, 17, 15), isDemo = true
        ),
        // Income Dec 2026
        TransactionEntity(
            type = "INCOME", amount = 21_500_000L, currency = "IDR",
            description = "Monthly Salary", cardName = "BCA Prioritas", category = "Salary",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 1, 9, 0), isDemo = true
        ),
        TransactionEntity(
            type = "INCOME", amount = 2_512_500L, currency = "IDR",
            description = "Design Advisory Retainer", cardName = "blu by BCA", category = "Freelance",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 6, 14, 0), isDemo = true
        ),
        // Nov 2026 transactions (for Trend comparison & Heatmap)
        TransactionEntity(
            type = "EXPENSE", amount = 4_200_000L, currency = "IDR",
            description = "Monthly Groceries & Dining", cardName = "BCA", category = "Foods",
            timestampMillis = dateMillis(2026, Calendar.NOVEMBER, 24, 19, 0), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 3_600_000L, currency = "IDR",
            description = "MacBook Pro 0% Installment 3/12", cardName = "BCA", category = "Installment",
            timestampMillis = dateMillis(2026, Calendar.NOVEMBER, 18, 10, 0), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 5_100_000L, currency = "IDR",
            description = "Bali Weekend Retreat", cardName = "OCBC", category = "Travel",
            timestampMillis = dateMillis(2026, Calendar.NOVEMBER, 14, 12, 0), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 2_800_000L, currency = "IDR",
            description = "Household & Utilities Nov", cardName = "BCA Prioritas", category = "Household",
            timestampMillis = dateMillis(2026, Calendar.NOVEMBER, 8, 9, 30), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 1_900_000L, currency = "IDR",
            description = "Transport & Commute Nov", cardName = "GoPay", category = "Transport",
            timestampMillis = dateMillis(2026, Calendar.NOVEMBER, 3, 18, 0), isDemo = true
        ),
        TransactionEntity(
            type = "INCOME", amount = 24_000_000L, currency = "IDR",
            description = "Monthly Salary Nov", cardName = "BCA Prioritas", category = "Salary",
            timestampMillis = dateMillis(2026, Calendar.NOVEMBER, 1, 9, 0), isDemo = true
        ),
        // Oct 2026 transactions (for Heatmap)
        TransactionEntity(
            type = "EXPENSE", amount = 3_150_000L, currency = "IDR",
            description = "Dining & Coffee Oct", cardName = "BCA", category = "Foods",
            timestampMillis = dateMillis(2026, Calendar.OCTOBER, 22, 13, 0), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 2_450_000L, currency = "IDR",
            description = "Utilities & Internet Oct", cardName = "BCA Prioritas", category = "Household",
            timestampMillis = dateMillis(2026, Calendar.OCTOBER, 10, 9, 0), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 1_850_000L, currency = "IDR",
            description = "Gym & Wellness Oct", cardName = "DBS", category = "Health",
            timestampMillis = dateMillis(2026, Calendar.OCTOBER, 5, 17, 0), isDemo = true
        )
    )

    fun demoBills(): List<BillEntity> = listOf(
        BillEntity(
            name = "Shopee PayLater", amount = 866_000L, currency = "IDR",
            frequency = "Monthly", dueDay = 5, startMonthLabel = "Dec 2026",
            category = "Installment", cardName = "BCA Prioritas Debit",
            isPaidThisMonth = false, isOverdue = true, iconKey = "shopee",
            colorHex = 0xFF28282C, isDemo = true
        ),
        BillEntity(
            name = "Netflix Standard", amount = 120_000L, currency = "IDR",
            frequency = "Monthly", dueDay = 25, startMonthLabel = "Dec 2026",
            category = "Subscriptions", cardName = "DBS Live Fresh", autoDebit = true,
            isPaidThisMonth = false, isOverdue = false, iconKey = "netflix",
            colorHex = 0xFFB71C1C, isDemo = true
        ),
        BillEntity(
            name = "Spotify Duo", amount = 79_900L, currency = "IDR",
            frequency = "Monthly", dueDay = 26, startMonthLabel = "Dec 2026",
            category = "Subscriptions", cardName = "DBS Live Fresh", autoDebit = true,
            isPaidThisMonth = false, isOverdue = false, iconKey = "spotify",
            colorHex = 0xFF1B7D3A, isDemo = true
        ),
        BillEntity(
            name = "ChatGPT Plus", amount = 329_000L, currency = "IDR",
            frequency = "Monthly", dueDay = 27, startMonthLabel = "Dec 2026",
            category = "Subscriptions", cardName = "BCA Black", autoDebit = true,
            isPaidThisMonth = false, isOverdue = false, iconKey = "chatgpt",
            colorHex = 0xFF147A5E, isDemo = true
        ),
        BillEntity(
            name = "YouTube Premium", amount = 139_000L, currency = "IDR",
            frequency = "Monthly", dueDay = 28, startMonthLabel = "Dec 2026",
            category = "Subscriptions", cardName = "BCA Black", autoDebit = true,
            isPaidThisMonth = false, isOverdue = false, iconKey = "youtube",
            colorHex = 0xFFC62828, isDemo = true
        ),
        BillEntity(
            name = "iCloud+ 2TB", amount = 149_000L, currency = "IDR",
            frequency = "Monthly", dueDay = 29, startMonthLabel = "Dec 2026",
            category = "Subscriptions", cardName = "OCBC Premier", autoDebit = true,
            isPaidThisMonth = false, isOverdue = false, iconKey = "icloud",
            colorHex = 0xFF1E70D4, isDemo = true
        ),
        BillEntity(
            name = "Google One 2TB", amount = 238_900L, currency = "IDR",
            frequency = "Monthly", dueDay = 30, startMonthLabel = "Dec 2026",
            category = "Subscriptions", cardName = "OCBC Premier", autoDebit = true,
            isPaidThisMonth = false, isOverdue = false, iconKey = "googleone",
            colorHex = 0xFF2B6CB0, isDemo = true
        ),
        BillEntity(
            name = "PLN pascabayar", amount = 640_000L, currency = "IDR",
            frequency = "Monthly", dueDay = 20, startMonthLabel = "Dec 2026",
            category = "Household", cardName = "BCA Prioritas Debit",
            isPaidThisMonth = true, isOverdue = false, iconKey = "pln",
            colorHex = 0xFF0E6FA6, isDemo = true
        ),
        BillEntity(
            name = "PDAM Tirta Patriot", amount = 165_000L, currency = "IDR",
            frequency = "Monthly", dueDay = 10, startMonthLabel = "Dec 2026",
            category = "Household", cardName = "BCA Prioritas Debit",
            isPaidThisMonth = true, isOverdue = false, iconKey = "pdam",
            colorHex = 0xFF1D7A8A, isDemo = true
        ),
        BillEntity(
            name = "Biznet Home Fiber", amount = 475_000L, currency = "IDR",
            frequency = "Monthly", dueDay = 10, startMonthLabel = "Dec 2026",
            category = "Internet", cardName = "BCA Prioritas Debit",
            isPaidThisMonth = true, isOverdue = false, iconKey = "biznet",
            colorHex = 0xFF4B5AD6, isDemo = true
        ),
        BillEntity(
            name = "BPJS Kesehatan", amount = 300_000L, currency = "IDR",
            frequency = "Monthly", dueDay = 10, startMonthLabel = "Dec 2026",
            category = "Health", cardName = "BCA Prioritas Debit", autoDebit = true,
            isPaidThisMonth = true, isOverdue = false, iconKey = "bpjs",
            colorHex = 0xFF147D54, isDemo = true
        ),
        BillEntity(
            name = "KPR Rumah (Mortgage)", amount = 8_950_000L, currency = "IDR",
            frequency = "Monthly", dueDay = 2, startMonthLabel = "Dec 2026",
            category = "Household", cardName = "BCA Prioritas Debit", autoDebit = true,
            isPaidThisMonth = true, isOverdue = false, iconKey = "home",
            colorHex = 0xFF5D4EA6, isDemo = true
        ),
        BillEntity(
            name = "BCA Credit Statement", amount = 10_258_100L, currency = "IDR",
            frequency = "Monthly", dueDay = 22, startMonthLabel = "Dec 2026",
            category = "Installment", cardName = "BCA Prioritas Debit",
            isPaidThisMonth = true, isOverdue = false, iconKey = "credit_card",
            colorHex = 0xFF23252A, isDemo = true
        ),
        BillEntity(
            name = "Telkomsel Halo", amount = 225_000L, currency = "IDR",
            frequency = "Monthly", dueDay = 18, startMonthLabel = "Dec 2026",
            category = "Internet", cardName = "BCA Prioritas Debit", autoDebit = true,
            isPaidThisMonth = true, isOverdue = false, iconKey = "telkomsel",
            colorHex = 0xFFC81E1E, isDemo = true
        )
    )

    fun demoBillInsights(): List<BillInsightEntity> = listOf(
        BillInsightEntity(
            kind = "RECURRING_SUGGESTION",
            title = "Kiriman untuk Ibu",
            subtitle = "1,000,000 monthly for 7 months.",
            targetBillName = "Kiriman untuk Ibu",
            suggestedAmount = 1_000_000L,
            suggestedCategory = "Household",
            isDemo = true
        ),
        BillInsightEntity(
            kind = "AMOUNT_UP",
            title = "PLN pascabayar went up",
            subtitle = "BCA Prioritas Debit paid 695,200 on Dec 10. The bill says 640,000.",
            targetBillName = "PLN pascabayar",
            suggestedAmount = 695_200L,
            suggestedCategory = "Household",
            isDemo = true
        ),
        BillInsightEntity(
            kind = "AMOUNT_DOWN",
            title = "PDAM Tirta Patriot went down",
            subtitle = "BCA Prioritas Debit paid 161,800 on Dec 10. The bill says 165,000.",
            targetBillName = "PDAM Tirta Patriot",
            suggestedAmount = 161_800L,
            suggestedCategory = "Household",
            isDemo = true
        )
    )

    fun demoAssets(): List<AssetEntity> = listOf(
        // Property & Non-liquid
        AssetEntity(
            name = "BSD City Residence", category = "Property", accountGroup = "Property",
            value = 1_150_000_000L, costBasis = 980_000_000L, currency = "IDR",
            valuationMode = "MANUAL", isLiquid = false, isLiability = false,
            colorHex = 0xFF605796, isDemo = true
        ),
        AssetEntity(
            name = "Honda CR-V Hybrid", category = "Vehicle", accountGroup = "Other assets",
            value = 188_700_000L, costBasis = 210_000_000L, currency = "IDR",
            valuationMode = "MANUAL", isLiquid = false, isLiability = false,
            colorHex = 0xFFD93F3F, isDemo = true
        ),
        AssetEntity(
            name = "Logam Mulia 25g", category = "Investment", accountGroup = "Other assets",
            value = 40_000_000L, costBasis = 31_000_000L, currency = "IDR",
            valuationMode = "MARKET", isLiquid = false, isLiability = false,
            colorHex = 0xFF8C6214, isDemo = true
        ),
        // Savings & Liquid Holdings (Portfolio matching screenshot 047)
        AssetEntity(
            name = "BCA Deposito 6M", category = "Savings", accountGroup = "Savings",
            value = 75_000_000L, costBasis = 72_500_000L, realizedPnL = 1_850_000L, currency = "IDR",
            valuationMode = "MANUAL", isLiquid = true, colorHex = 0xFF605796, isDemo = true
        ),
        AssetEntity(
            name = "bluDeposit Emergency", category = "Savings", accountGroup = "Savings",
            value = 40_379_664L, costBasis = 39_000_000L, realizedPnL = 620_000L, currency = "IDR",
            valuationMode = "MANUAL", isLiquid = true, colorHex = 0xFF605796, isDemo = true
        ),
        AssetEntity(
            name = "Bibit S&P 500 & RDPT", category = "Investment", accountGroup = "Investment",
            value = 109_909_038L, costBasis = 85_790_000L, realizedPnL = 1_200_000L, currency = "IDR",
            valuationMode = "MARKET", isLiquid = true, colorHex = 0xFF1E7B52, isDemo = true
        ),
        AssetEntity(
            name = "Ajaib BBCA & BBRI", category = "Stock", accountGroup = "Ajaib",
            value = 27_982_219L, costBasis = 23_173_506L, realizedPnL = 450_000L, currency = "IDR",
            valuationMode = "MARKET", isLiquid = true, colorHex = 0xFF6750A4, isDemo = true
        ),
        AssetEntity(
            name = "Stockbit US ETF VOO", category = "Stock", accountGroup = "Stockbit",
            value = 17_845_000L, costBasis = 16_359_000L, realizedPnL = 214_457L, currency = "USD",
            valuationMode = "MARKET", isLiquid = true, colorHex = 0xFF2B6CB0, isDemo = true
        ),
        AssetEntity(
            name = "SBN ORI025 Government Bond", category = "Bonds", accountGroup = "Bonds",
            value = 10_015_484L, costBasis = 10_000_000L, currency = "IDR",
            valuationMode = "MARKET", isLiquid = true, colorHex = 0xFF1B7D1B, isDemo = true
        ),
        // Foreign Currency Holdings (matching screenshot 046)
        AssetEntity(
            name = "US Dollar Pocket", category = "Cash", accountGroup = "Cash",
            value = 85_900_000L, costBasis = 82_000_000L, currency = "USD",
            valuationMode = "MARKET", isLiquid = true, colorHex = 0xFF1E7B52, isDemo = true
        ),
        AssetEntity(
            name = "Singapore Dollar Pocket", category = "Cash", accountGroup = "Cash",
            value = 37_200_000L, costBasis = 36_000_000L, currency = "SGD",
            valuationMode = "MARKET", isLiquid = true, colorHex = 0xFF9E4E1E, isDemo = true
        ),
        AssetEntity(
            name = "Japanese Yen Travel Cash", category = "Cash", accountGroup = "Cash",
            value = 3_541_800L, costBasis = 3_500_000L, currency = "JPY",
            valuationMode = "MARKET", isLiquid = true, colorHex = 0xFF2B6CB0, isDemo = true
        ),
        // Receivables
        AssetEntity(
            name = "Client Invoice & Reimbursements", category = "Receivables", accountGroup = "Receivables",
            value = 20_659_179L, costBasis = 20_659_179L, currency = "IDR",
            valuationMode = "MANUAL", isLiquid = false, isLiability = false,
            colorHex = 0xFFAE4B1C, isDemo = true
        ),
        // Liabilities (for Wealth Net Worth screenshot 050)
        AssetEntity(
            name = "KPR BCA Home Mortgage", category = "Mortgage", accountGroup = "Mortgage",
            value = 438_000_000L, currency = "IDR",
            valuationMode = "MANUAL", isLiquid = false, isLiability = true,
            colorHex = 0xFF9E4444, isDemo = true
        ),
        AssetEntity(
            name = "Vehicle & Gadget Installments", category = "Installment", accountGroup = "Installment",
            value = 76_670_000L, currency = "IDR",
            valuationMode = "MANUAL", isLiquid = false, isLiability = true,
            colorHex = 0xFF8C4E5A, isDemo = true
        )
    )

    fun demoGoals(): List<GoalEntity> = listOf(
        GoalEntity(
            name = "Liburan Jepang 2027",
            subtitle = "By Dec 2027 · blu · Liburan",
            savedAmount = 10_500_000L, targetAmount = 45_000_000L,
            addedThisMonth = 1_500_000L, targetDateLabel = "Dec 2027",
            iconKey = "flight", colorHex = 0xFF9B375F, isDemo = true
        ),
        GoalEntity(
            name = "Dana Pensiun",
            subtitle = "By Feb 2051 · 4 assets",
            savedAmount = 105_344_713L, targetAmount = 1_000_000_000L,
            addedThisMonth = 2_500_000L, targetDateLabel = "Feb 2051",
            iconKey = "umbrella", colorHex = 0xFF1E7B52, isDemo = true
        ),
        GoalEntity(
            name = "Liburan akhir tahun ke Bali",
            subtitle = "Tabungan liburan",
            savedAmount = 17_000_000L, targetAmount = 25_000_000L,
            addedThisMonth = 1_000_000L, targetDateLabel = "Dec 2026",
            iconKey = "target", colorHex = 0xFF9B375F, isDemo = true
        ),
        GoalEntity(
            name = "Dana darurat 6 bulan",
            subtitle = "Tabungan dana darurat",
            savedAmount = 34_000_000L, targetAmount = 90_000_000L,
            addedThisMonth = 1_250_000L, targetDateLabel = "Dec 2027",
            iconKey = "target", colorHex = 0xFFA34B1D, isDemo = true
        ),
        GoalEntity(
            name = "Renovasi dapur",
            subtitle = "Manual",
            savedAmount = 12_250_000L, targetAmount = 35_000_000L,
            addedThisMonth = 500_000L, targetDateLabel = "Aug 2027",
            iconKey = "target", colorHex = 0xFF147D18, isDemo = true
        ),
        GoalEntity(
            name = "Umroh untuk Bapak dan Ibu",
            subtitle = "Manual",
            savedAmount = 22_500_000L, targetAmount = 70_000_000L,
            addedThisMonth = 500_000L, targetDateLabel = "Jun 2028",
            iconKey = "target", colorHex = 0xFF9B375F, isDemo = true
        ),
        GoalEntity(
            name = "Pendidikan Alva",
            subtitle = "Manual",
            savedAmount = 21_000_000L, targetAmount = 150_000_000L,
            addedThisMonth = 500_000L, targetDateLabel = "Jul 2032",
            iconKey = "target", colorHex = 0xFF5D5394, isDemo = true
        )
    )
}
