package com.spendings.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "expenses",
    indices = [Index("cycleId"), Index("epochDay")],
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Long,
    val category: String,
    val epochDay: Long,
    val note: String,
    val cycleId: String,
    val createdAt: Long,
)

@Entity(
    tableName = "savings_entries",
    indices = [Index("cycleId"), Index("kind")],
)
data class SavingsEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Long,
    val epochDay: Long,
    val cycleId: String,
    val kind: String,
    val createdAt: Long,
)
