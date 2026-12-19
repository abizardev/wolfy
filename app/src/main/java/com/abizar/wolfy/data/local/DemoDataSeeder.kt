package com.abizar.wolfy.data.local

import java.util.Calendar

object DemoDataSeeder {

    fun defaultCategories(): List<CategoryEntity> = listOf(
        // Expense categories
        CategoryEntity(name = "Foods", type = "EXPENSE", iconKey = "restaurant", colorHex = 0xFF141414),
        CategoryEntity(name = "Transport", type = "EXPENSE", iconKey = "directions_car", colorHex = 0xFF141414),
        CategoryEntity(name = "Household", type = "EXPENSE", iconKey = "home", colorHex = 0xFF141414),
        CategoryEntity(name = "Subscriptions", type = "EXPENSE", iconKey = "autorenew", colorHex = 0xFF141414),
        CategoryEntity(name = "Health", type = "EXPENSE", iconKey = "health", colorHex = 0xFF141414),
        CategoryEntity(name = "Fashion", type = "EXPENSE", iconKey = "checkroom", colorHex = 0xFF141414),
        CategoryEntity(name = "Travel", type = "EXPENSE", iconKey = "flight", colorHex = 0xFF141414),
        CategoryEntity(name = "Internet", type = "EXPENSE", iconKey = "wifi", colorHex = 0xFF141414),
        CategoryEntity(name = "Installment", type = "EXPENSE", iconKey = "payments", colorHex = 0xFF141414),
        CategoryEntity(name = "Entertainment", type = "EXPENSE", iconKey = "movie", colorHex = 0xFF141414),
        // Income categories
        CategoryEntity(name = "Salary", type = "INCOME", iconKey = "work", colorHex = 0xFF141414),
        CategoryEntity(name = "Freelance", type = "INCOME", iconKey = "laptop", colorHex = 0xFF141414),
        CategoryEntity(name = "Dividend", type = "INCOME", iconKey = "trending_up", colorHex = 0xFF141414),
        CategoryEntity(name = "Bonus", type = "INCOME", iconKey = "card_giftcard", colorHex = 0xFF141414),
        CategoryEntity(name = "Reimbursement", type = "INCOME", iconKey = "replay", colorHex = 0xFF141414),
        // Asset categories
        CategoryEntity(name = "Cash", type = "ASSET", iconKey = "payments", colorHex = 0xFF141414),
        CategoryEntity(name = "Savings", type = "ASSET", iconKey = "account_balance", colorHex = 0xFF141414),
        CategoryEntity(name = "Investment", type = "ASSET", iconKey = "trending_up", colorHex = 0xFF141414),
        CategoryEntity(name = "Stock", type = "ASSET", iconKey = "bar_chart", colorHex = 0xFF141414),
        CategoryEntity(name = "Bonds", type = "ASSET", iconKey = "description", colorHex = 0xFF141414),
        CategoryEntity(name = "Property", type = "ASSET", iconKey = "home", colorHex = 0xFF141414),
        CategoryEntity(name = "Vehicle", type = "ASSET", iconKey = "directions_car", colorHex = 0xFF141414)
    )

    fun demoCards(): List<CardEntity> = listOf(
        CardEntity(
            bankName = "BCA", productName = "Platinum Mastercard", cardType = "CREDIT",
            currency = "IDR", balanceOrLimit = 40_000_000L, usedAmount = 3_058_100L, installmentsAmount = 7_200_000L,
            designPreset = "ID_BCA_PLATINUM", accentHex = 0xFF1C1C1E, dueDay = 22, isPaidThisMonth = true, sortOrder = 0, usageCount = 18, isDemo = true
        ),
        CardEntity(
            bankName = "Mandiri", productName = "Visa Platinum (2026)", cardType = "CREDIT",
            currency = "IDR", balanceOrLimit = 25_000_000L, usedAmount = 4_501_300L, designPreset = "ID_MANDIRI_PLATINUM",
            accentHex = 0xFF2B241E, dueDay = 20, isPaidThisMonth = true, sortOrder = 1, usageCount = 14, isDemo = true
        ),
        CardEntity(
            bankName = "BNI", productName = "Visa Platinum", cardType = "CREDIT",
            currency = "IDR", balanceOrLimit = 18_000_000L, usedAmount = 3_702_700L, designPreset = "ID_BNI_PLATINUM",
            accentHex = 0xFF14181C, dueDay = 18, isPaidThisMonth = true, sortOrder = 2, usageCount = 12, isDemo = true
        ),
        CardEntity(
            bankName = "BRI", productName = "BritAma Debit Mastercard", cardType = "DEBIT",
            currency = "IDR", balanceOrLimit = 58_450_000L, usedAmount = 4_200_000L, designPreset = "ID_BRI_BRITAMA",
            accentHex = 0xFF1E2B42, sortOrder = 3, usageCount = 22, isDemo = true
        ),
        CardEntity(
            bankName = "blu", productName = "bluDebit Card", cardType = "DEBIT",
            currency = "IDR", balanceOrLimit = 31_250_000L, usedAmount = 1_850_000L, designPreset = "ID_BLU_DEBIT",
            accentHex = 0xFF00ACC1, sortOrder = 4, usageCount = 15, isDemo = true
        ),
        CardEntity(
            bankName = "Jago", productName = "Debit", cardType = "DEBIT",
            currency = "IDR", balanceOrLimit = 22_186_057L, usedAmount = 940_000L, designPreset = "ID_JAGO_DEBIT",
            accentHex = 0xFFF5A623, sortOrder = 5, usageCount = 10, isDemo = true
        ),
        CardEntity(
            bankName = "GoPay", productName = "E-Wallet", cardType = "EWALLET",
            currency = "IDR", balanceOrLimit = 1_062_500L, usedAmount = 480_000L, designPreset = "ID_GOPAY",
            accentHex = 0xFF00AED6, sortOrder = 6, usageCount = 19, isDemo = true
        ),
        CardEntity(
            bankName = "OVO", productName = "E-Wallet", cardType = "EWALLET",
            currency = "IDR", balanceOrLimit = 640_000L, usedAmount = 210_000L, designPreset = "ID_OVO",
            accentHex = 0xFF4C3494, sortOrder = 7, usageCount = 11, isDemo = true
        ),
        CardEntity(
            bankName = "DANA", productName = "E-Wallet", cardType = "EWALLET",
            currency = "IDR", balanceOrLimit = 850_000L, usedAmount = 195_000L, designPreset = "ID_DANA",
            accentHex = 0xFF118EEA, sortOrder = 8, usageCount = 9, isDemo = true
        ),
        CardEntity(
            bankName = "Shopee", productName = "SPayLater", cardType = "PAYLATER",
            currency = "IDR", balanceOrLimit = 12_000_000L, usedAmount = 2_207_850L, designPreset = "ID_SPAYLATER",
            accentHex = 0xFFEE4D2D, dueDay = 5, isPaidThisMonth = false, sortOrder = 9, usageCount = 8, isDemo = true
        ),
        CardEntity(
            bankName = "Cash", productName = "Daily Wallet", cardType = "CASH",
            currency = "IDR", balanceOrLimit = 5_991_850L, usedAmount = 540_000L, designPreset = "EMERALD_CASH",
            accentHex = 0xFF336652, sortOrder = 10, usageCount = 16, isDemo = true
        )
    )

    private fun dateMillis(year: Int, monthZeroBased: Int, day: Int, hour: Int = 12, min: Int = 0): Long {
        val c = Calendar.getInstance()
        c.set(year, monthZeroBased, day, hour, min, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    fun demoTransactions(): List<TransactionEntity> = listOf(
        TransactionEntity(
            type = "EXPENSE", amount = 425_000L, currency = "IDR",
            description = "Dinner at Izakaya", cardName = "BCA", category = "Foods",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 14, 19, 30), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 385_000L, currency = "IDR",
            description = "Grocery run GrandLucky", cardName = "BCA", category = "Household",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 14, 15, 10), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 166_800L, currency = "IDR",
            description = "Bluebird Airport Express", cardName = "GoPay", category = "Transport",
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
            description = "IKEA Home Organizer & Linen", cardName = "Jago", category = "Household",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 10, 16, 45), isDemo = true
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
            type = "EXPENSE", amount = 695_200L, currency = "IDR",
            description = "PLN Pascabayar Dec", cardName = "BCA", category = "Household",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 3, 9, 0), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 548_038L, currency = "IDR",
            description = "Streaming Subscriptions", cardName = "blu", category = "Subscriptions",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 2, 7, 30), isDemo = true
        ),
        TransactionEntity(
            type = "INCOME", amount = 21_500_000L, currency = "IDR",
            description = "Monthly Salary", cardName = "BRI", category = "Salary",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 1, 9, 0), isDemo = true
        ),
        TransactionEntity(
            type = "INCOME", amount = 2_512_500L, currency = "IDR",
            description = "Design Advisory Retainer", cardName = "blu", category = "Freelance",
            timestampMillis = dateMillis(2026, Calendar.DECEMBER, 6, 14, 0), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 4_200_000L, currency = "IDR",
            description = "Monthly Groceries & Dining", cardName = "BCA", category = "Foods",
            timestampMillis = dateMillis(2026, Calendar.NOVEMBER, 24, 19, 0), isDemo = true
        ),
        TransactionEntity(
            type = "EXPENSE", amount = 5_100_000L, currency = "IDR",
            description = "Bali Weekend Retreat", cardName = "Jago", category = "Travel",
            timestampMillis = dateMillis(2026, Calendar.NOVEMBER, 14, 12, 0), isDemo = true
        ),
        TransactionEntity(
            type = "INCOME", amount = 24_000_000L, currency = "IDR",
            description = "Monthly Salary Nov", cardName = "BRI", category = "Salary",
            timestampMillis = dateMillis(2026, Calendar.NOVEMBER, 1, 9, 0), isDemo = true
        )
    )

    fun demoBills(): List<BillEntity> = listOf(
        BillEntity(
            name = "Shopee PayLater", amount = 866_000L, currency = "IDR",
            frequency = "Monthly", dueDay = 5, startMonthLabel = "Dec 2026",
            category = "Installment", cardName = "BRI",
            isPaidThisMonth = false, isOverdue = true, iconKey = "shopee",
            colorHex = 0xFF28282C, isDemo = true
        ),
        BillEntity(
            name = "Netflix Standard", amount = 120_000L, currency = "IDR",
            frequency = "Monthly", dueDay = 25, startMonthLabel = "Dec 2026",
            category = "Subscriptions", cardName = "blu", autoDebit = true,
            isPaidThisMonth = false, isOverdue = false, iconKey = "netflix",
            colorHex = 0xFFB71C1C, isDemo = true
        ),
        BillEntity(
            name = "Spotify Duo", amount = 79_900L, currency = "IDR",
            frequency = "Monthly", dueDay = 26, startMonthLabel = "Dec 2026",
            category = "Subscriptions", cardName = "blu", autoDebit = true,
            isPaidThisMonth = false, isOverdue = false, iconKey = "spotify",
            colorHex = 0xFF1B7D3A, isDemo = true
        ),
        BillEntity(
            name = "ChatGPT Plus", amount = 329_000L, currency = "IDR",
            frequency = "Monthly", dueDay = 27, startMonthLabel = "Dec 2026",
            category = "Subscriptions", cardName = "BCA", autoDebit = true,
            isPaidThisMonth = false, isOverdue = false, iconKey = "chatgpt",
            colorHex = 0xFF147A5E, isDemo = true
        ),
        BillEntity(
            name = "PLN pascabayar", amount = 640_000L, currency = "IDR",
            frequency = "Monthly", dueDay = 20, startMonthLabel = "Dec 2026",
            category = "Household", cardName = "BRI",
            isPaidThisMonth = true, lastPaidMonthKey = "2026-12", isOverdue = false, iconKey = "pln",
            colorHex = 0xFF0E6FA6, isDemo = true
        ),
        BillEntity(
            name = "Biznet Home Fiber", amount = 475_000L, currency = "IDR",
            frequency = "Monthly", dueDay = 10, startMonthLabel = "Dec 2026",
            category = "Internet", cardName = "BRI",
            isPaidThisMonth = true, lastPaidMonthKey = "2026-12", isOverdue = false, iconKey = "biznet",
            colorHex = 0xFF4B5AD6, isDemo = true
        )
    )

    fun demoBillInsights(): List<BillInsightEntity> = listOf(
        BillInsightEntity(
            kind = "AMOUNT_UP",
            title = "PLN pascabayar went up",
            subtitle = "BRI paid 695,200 on Dec 10. The bill says 640,000.",
            targetBillName = "PLN pascabayar",
            suggestedAmount = 695_200L,
            suggestedCategory = "Household",
            isDemo = true
        )
    )

    fun demoAssets(): List<AssetEntity> = emptyList()
    fun demoGoals(): List<GoalEntity> = emptyList()
}
