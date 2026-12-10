package com.spendings.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.spendings.data.local.dao.ExpenseDao
import com.spendings.data.local.dao.SavingsDao
import com.spendings.data.local.entity.ExpenseEntity
import com.spendings.data.local.entity.SavingsEntryEntity

@Database(
    entities = [ExpenseEntity::class, SavingsEntryEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class SpendingsDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun savingsDao(): SavingsDao
}
