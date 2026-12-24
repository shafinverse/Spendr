package com.shafin.spendr.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [CategoryEntity::class, TransactionEntity::class, BudgetEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SpendrDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        @Volatile
        private var INSTANCE: SpendrDatabase? = null

        fun get(context: Context): SpendrDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SpendrDatabase::class.java,
                    "spendr.db"
                ).addCallback(SeedCallback).build().also { INSTANCE = it }
            }
    }
}

private object SeedCallback : RoomDatabase.Callback() {
    // name, nameBn, iconName, colorHex, type
    private val defaults = listOf(
        listOf("Food", "খাবার", "food", "#E8743B", TransactionType.EXPENSE),
        listOf("Transport", "যাতায়াত", "transport", "#3B82E8", TransactionType.EXPENSE),
        listOf("Groceries", "বাজার", "groceries", "#2E9E5B", TransactionType.EXPENSE),
        listOf("Bills", "বিল", "bills", "#8B5CF6", TransactionType.EXPENSE),
        listOf("Education", "শিক্ষা", "education", "#0EA5A4", TransactionType.EXPENSE),
        listOf("Medical", "চিকিৎসা", "medical", "#E5484D", TransactionType.EXPENSE),
        listOf("Entertainment", "বিনোদন", "entertainment", "#D6409F", TransactionType.EXPENSE),
        listOf("Others", "অন্যান্য", "other", "#78808C", TransactionType.EXPENSE),
        listOf("Salary", "বেতন", "salary", "#2E9E5B", TransactionType.INCOME),
        listOf("Business", "ব্যবসা", "business", "#3B82E8", TransactionType.INCOME),
        listOf("Gift", "উপহার", "gift", "#D6409F", TransactionType.INCOME),
        listOf("Other income", "অন্যান্য আয়", "other", "#78808C", TransactionType.INCOME)
    )

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        defaults.forEach { c ->
            db.execSQL(
                "INSERT INTO categories (name, nameBn, iconName, colorHex, type, isDefault) VALUES (?, ?, ?, ?, ?, 1)",
                arrayOf<Any>(c[0], c[1], c[2], c[3], c[4])
            )
        }
    }
}
