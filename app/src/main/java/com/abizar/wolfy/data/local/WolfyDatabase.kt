package com.abizar.wolfy.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CardEntity::class,
        TransactionEntity::class,
        BillEntity::class,
        AssetEntity::class,
        GoalEntity::class,
        CategoryEntity::class,
        BillInsightEntity::class,
        MerchantCategoryRuleEntity::class,
        NotificationDedupEntity::class,
        PendingNotificationEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class WolfyDatabase : RoomDatabase() {
    abstract fun cardDao(): CardDao
    abstract fun transactionDao(): TransactionDao
    abstract fun billDao(): BillDao
    abstract fun assetDao(): AssetDao
    abstract fun goalDao(): GoalDao
    abstract fun categoryDao(): CategoryDao
    abstract fun billInsightDao(): BillInsightDao
    abstract fun merchantCategoryRuleDao(): MerchantCategoryRuleDao
    abstract fun notificationDedupDao(): NotificationDedupDao
    abstract fun pendingNotificationDao(): PendingNotificationDao

    companion object {
        @Volatile
        private var INSTANCE: WolfyDatabase? = null

        /**
         * Explicit non-destructive migration from v1 to v2.
         * Never wipes existing user data on app upgrade.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Cards upgrades
                db.execSQL("ALTER TABLE cards ADD COLUMN syncUuid TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE cards ADD COLUMN userId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE cards ADD COLUMN notes TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE cards ADD COLUMN updatedAtMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE cards ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")

                // Transactions upgrades
                db.execSQL("ALTER TABLE transactions ADD COLUMN syncUuid TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE transactions ADD COLUMN userId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE transactions ADD COLUMN isTransfer INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE transactions ADD COLUMN destinationCardId INTEGER")
                db.execSQL("ALTER TABLE transactions ADD COLUMN destinationCardName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE transactions ADD COLUMN receiptRemotePath TEXT")
                db.execSQL("ALTER TABLE transactions ADD COLUMN aiConfidence REAL")
                db.execSQL("ALTER TABLE transactions ADD COLUMN source TEXT NOT NULL DEFAULT 'MANUAL'")
                db.execSQL("ALTER TABLE transactions ADD COLUMN updatedAtMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE transactions ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")

                // Bills upgrades
                db.execSQL("ALTER TABLE bills ADD COLUMN syncUuid TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE bills ADD COLUMN userId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE bills ADD COLUMN lastPaidMonthKey TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE bills ADD COLUMN updatedAtMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE bills ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")

                // New tables
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS merchant_category_rules (
                        merchantKey TEXT NOT NULL PRIMARY KEY,
                        displayName TEXT NOT NULL,
                        category TEXT NOT NULL,
                        txType TEXT NOT NULL DEFAULT 'EXPENSE',
                        userId TEXT NOT NULL DEFAULT '',
                        updatedAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS notification_dedup (
                        dedupHash TEXT NOT NULL PRIMARY KEY,
                        sourceApp TEXT NOT NULL,
                        merchant TEXT NOT NULL,
                        amount INTEGER,
                        dateKey TEXT NOT NULL,
                        createdAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS pending_notifications (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        dedupHash TEXT NOT NULL,
                        sourceApp TEXT NOT NULL,
                        packageName TEXT NOT NULL,
                        rawTitle TEXT NOT NULL,
                        rawText TEXT NOT NULL,
                        merchant TEXT NOT NULL,
                        amount INTEGER,
                        isAmountHidden INTEGER NOT NULL DEFAULT 0,
                        txType TEXT NOT NULL DEFAULT 'EXPENSE',
                        suggestedCategory TEXT NOT NULL DEFAULT 'Foods',
                        matchedCardId INTEGER,
                        status TEXT NOT NULL DEFAULT 'PENDING',
                        timestampMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): WolfyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WolfyDatabase::class.java,
                    "wolfy_local.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
