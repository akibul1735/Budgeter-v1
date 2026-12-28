package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.Account
import com.example.data.model.BudgetAdjustment
import com.example.data.model.Category
import com.example.data.model.GoalAllocation
import com.example.data.model.ItemImageCache
import com.example.data.model.MonthlyBudget
import com.example.data.model.RecurringBill
import com.example.data.model.SavingsGoal
import com.example.data.model.Transaction
import com.example.data.model.WishlistItem
import com.example.data.model.TransactionLabel
import com.example.data.local.TransactionLabelDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Account::class,
        Category::class,
        Transaction::class,
        RecurringBill::class,
        MonthlyBudget::class,
        BudgetAdjustment::class,
        SavingsGoal::class,
        GoalAllocation::class,
        WishlistItem::class,
        ItemImageCache::class,
        TransactionLabel::class
    ],
    version = 13,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun recurringBillDao(): RecurringBillDao
    abstract fun monthlyBudgetDao(): MonthlyBudgetDao
    abstract fun budgetAdjustmentDao(): BudgetAdjustmentDao
    abstract fun savingsGoalDao(): SavingsGoalDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun itemImageCacheDao(): ItemImageCacheDao
    abstract fun transactionLabelDao(): TransactionLabelDao

    companion object {
        @Volatile
        private var REAL_INSTANCE: AppDatabase? = null

        @Volatile
        private var DEMO_INSTANCE: AppDatabase? = null

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN status TEXT NOT NULL DEFAULT 'NONE'")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `monthly_budgets` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `year` INTEGER NOT NULL,
                        `month` INTEGER NOT NULL,
                        `itemType` TEXT NOT NULL,
                        `itemId` INTEGER NOT NULL,
                        `budgetedAmount` REAL NOT NULL,
                        `isEnabled` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_monthly_budgets_year_month_itemType_itemId` ON `monthly_budgets` (`year`, `month`, `itemType`, `itemId`)"
                )
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `monthly_budgets` ADD COLUMN `previousAmount` REAL NOT NULL DEFAULT 0.0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `budget_adjustments` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `year` INTEGER NOT NULL,
                        `month` INTEGER NOT NULL,
                        `itemType` TEXT NOT NULL,
                        `itemId` INTEGER NOT NULL,
                        `previousAmount` REAL NOT NULL,
                        `adjustedAmount` REAL NOT NULL,
                        `difference` REAL NOT NULL DEFAULT 0.0,
                        `note` TEXT NOT NULL DEFAULT '',
                        `timestamp` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_budget_adjustments_year_month_itemType_itemId` ON `budget_adjustments` (`year`, `month`, `itemType`, `itemId`)"
                )
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_subCategoryId` ON `transactions` (`subCategoryId`)")
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `savings_goals` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `nameBn` TEXT NOT NULL DEFAULT '',
                        `targetAmount` REAL NOT NULL,
                        `targetDate` INTEGER NOT NULL DEFAULT 0,
                        `colorHex` TEXT NOT NULL DEFAULT '#10B981',
                        `iconName` TEXT NOT NULL DEFAULT 'Savings',
                        `notes` TEXT NOT NULL DEFAULT '',
                        `isCompleted` INTEGER NOT NULL DEFAULT 0,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `goal_allocations` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `goalId` INTEGER NOT NULL,
                        `accountId` INTEGER NOT NULL,
                        `allocatedAmount` REAL NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        FOREIGN KEY(`goalId`) REFERENCES `savings_goals`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`accountId`) REFERENCES `accounts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_goal_allocations_goalId` ON `goal_allocations` (`goalId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_goal_allocations_accountId` ON `goal_allocations` (`accountId`)")
            }
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `wishlist_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `estimatedAmount` REAL NOT NULL,
                        `categoryId` INTEGER,
                        `subCategoryId` INTEGER,
                        `targetType` TEXT NOT NULL DEFAULT 'NEXT_MONTH',
                        `targetYear` INTEGER,
                        `targetMonth` INTEGER,
                        `priority` TEXT NOT NULL DEFAULT 'MEDIUM',
                        `notes` TEXT NOT NULL DEFAULT '',
                        `url` TEXT NOT NULL DEFAULT '',
                        `isPurchased` INTEGER NOT NULL DEFAULT 0,
                        `isAddedToBudget` INTEGER NOT NULL DEFAULT 0,
                        `linkedGoalId` INTEGER,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        FOREIGN KEY(`categoryId`) REFERENCES `categories`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_wishlist_items_categoryId` ON `wishlist_items` (`categoryId`)")
            }
        }

        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `item_image_cache` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `itemName` TEXT NOT NULL,
                        `normalizedItemName` TEXT NOT NULL,
                        `iconKey` TEXT NOT NULL,
                        `source` TEXT NOT NULL DEFAULT 'AUTO_SELECTED',
                        `sourceTitle` TEXT NOT NULL DEFAULT '',
                        `originalQuery` TEXT NOT NULL DEFAULT '',
                        `lastUpdated` INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_item_image_cache_normalizedItemName` ON `item_image_cache` (`normalizedItemName`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_item_image_cache_itemName` ON `item_image_cache` (`itemName`)")
            }
        }

        val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `labels` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `normalizedName` TEXT NOT NULL,
                        `iconName` TEXT NOT NULL DEFAULT 'Label',
                        `colorHex` TEXT NOT NULL DEFAULT '#10B981',
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_labels_normalizedName` ON `labels` (`normalizedName`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_labels_name` ON `labels` (`name`)")
            }
        }

        val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN termType TEXT NOT NULL DEFAULT 'SHORT'")
            }
        }

        fun getDatabase(context: Context, scope: CoroutineScope = CoroutineScope(Dispatchers.IO), isDemoMode: Boolean = false): AppDatabase {
            return if (isDemoMode) {
                getDemoDatabase(context, scope)
            } else {
                getRealDatabase(context, scope)
            }
        }

        fun getRealDatabase(context: Context, scope: CoroutineScope = CoroutineScope(Dispatchers.IO)): AppDatabase {
            return REAL_INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "budgeter_double_entry_db"
                )
                    .addMigrations(MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            REAL_INSTANCE?.let { database ->
                                scope.launch(Dispatchers.IO) {
                                    DatabaseInitializer.seedInitialData(
                                        database.accountDao(),
                                        database.categoryDao(),
                                        database.transactionDao()
                                    )
                                }
                            }
                        }
                    })
                    .fallbackToDestructiveMigration(true)
                    .build()
                REAL_INSTANCE = instance
                instance
            }
        }

        fun getDemoDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return DEMO_INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "budgeter_demo_db"
                )
                    .addMigrations(MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            DEMO_INSTANCE?.let { database ->
                                scope.launch(Dispatchers.IO) {
                                    DemoDatabaseInitializer.seedDemoData(
                                        database.accountDao(),
                                        database.categoryDao(),
                                        database.transactionDao(),
                                        database.recurringBillDao(),
                                        database.monthlyBudgetDao()
                                    )
                                }
                            }
                        }
                    })
                    .fallbackToDestructiveMigration(true)
                    .build()
                DEMO_INSTANCE = instance

                // Verify demo data is populated
                scope.launch(Dispatchers.IO) {
                    DemoDatabaseInitializer.seedDemoData(
                        instance.accountDao(),
                        instance.categoryDao(),
                        instance.transactionDao(),
                        instance.recurringBillDao(),
                        instance.monthlyBudgetDao()
                    )
                }

                instance
            }
        }

        suspend fun resetDemoDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            val db = getDemoDatabase(context, scope)
            db.clearAllTables()
            DemoDatabaseInitializer.seedDemoData(
                db.accountDao(),
                db.categoryDao(),
                db.transactionDao(),
                db.recurringBillDao(),
                db.monthlyBudgetDao()
            )
            return db
        }
    }
}
