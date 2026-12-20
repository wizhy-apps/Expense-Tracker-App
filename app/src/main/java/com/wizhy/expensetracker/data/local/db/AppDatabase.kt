package com.wizhy.expensetracker.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.wizhy.expensetracker.data.local.dao.AccountDao
import com.wizhy.expensetracker.data.local.dao.BackupDao
import com.wizhy.expensetracker.data.local.dao.BudgetDao
import com.wizhy.expensetracker.data.local.dao.CategoryDao
import com.wizhy.expensetracker.data.local.dao.GoalDao
import com.wizhy.expensetracker.data.local.dao.RecurringDao
import com.wizhy.expensetracker.data.local.dao.TransactionDao
import com.wizhy.expensetracker.data.local.entity.AccountEntity
import com.wizhy.expensetracker.data.local.entity.BudgetEntity
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.local.entity.GoalEntity
import com.wizhy.expensetracker.data.local.entity.RecurringRuleEntity
import com.wizhy.expensetracker.data.local.entity.TagEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.data.local.entity.TransactionTagCrossRef

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        TagEntity::class,
        TransactionTagCrossRef::class,
        BudgetEntity::class,
        RecurringRuleEntity::class,
        GoalEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun recurringDao(): RecurringDao
    abstract fun goalDao(): GoalDao
    abstract fun backupDao(): BackupDao

    companion object {
        private const val DB_NAME = "wizhy_expense.db"

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `goals` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `targetAmountMinor` INTEGER NOT NULL,
                        `savedAmountMinor` INTEGER NOT NULL,
                        `currencyCode` TEXT NOT NULL,
                        `iconName` TEXT NOT NULL,
                        `colorHex` INTEGER NOT NULL,
                        `targetDateEpochMs` INTEGER,
                        `isArchived` INTEGER NOT NULL,
                        `createdAtEpochMs` INTEGER NOT NULL,
                        `updatedAtEpochMs` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        fun create(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DB_NAME,
            ).addMigrations(MIGRATION_1_2).build()
        }
    }
}
