package com.spendings.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.spendings.data.local.entity.ExpenseEntity
import com.spendings.data.local.entity.SavingsEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY epochDay DESC, createdAt DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Insert
    suspend fun insert(entity: ExpenseEntity)

    @Query(
        "UPDATE expenses SET amount = :amount, category = :category, epochDay = :epochDay, note = :note, cycleId = :cycleId WHERE id = :id",
    )
    suspend fun update(
        id: Long,
        amount: Long,
        category: String,
        epochDay: Long,
        note: String,
        cycleId: String,
    )

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM expenses")
    suspend fun listAll(): List<ExpenseEntity>

    @Query("UPDATE expenses SET cycleId = :cycleId WHERE id = :id")
    suspend fun updateCycleId(id: Long, cycleId: String)
}

@Dao
interface SavingsDao {
    @Query("SELECT * FROM savings_entries ORDER BY epochDay DESC, createdAt DESC")
    fun observeAll(): Flow<List<SavingsEntryEntity>>

    @Query(
        "SELECT * FROM savings_entries WHERE cycleId = :cycleId AND kind = 'RESERVED' LIMIT 1",
    )
    suspend fun findReserved(cycleId: String): SavingsEntryEntity?

    @Query("SELECT * FROM savings_entries WHERE cycleId = :cycleId AND kind = :kind")
    suspend fun findByCycleAndKind(cycleId: String, kind: String): List<SavingsEntryEntity>

    @Query("SELECT * FROM savings_entries WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): SavingsEntryEntity?

    @Insert
    suspend fun insert(entity: SavingsEntryEntity)

    @Query("UPDATE savings_entries SET amount = :amount WHERE id = :id")
    suspend fun updateAmount(id: Long, amount: Long)

    @Query("DELETE FROM savings_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM savings_entries")
    suspend fun listAll(): List<SavingsEntryEntity>

    @Query("UPDATE savings_entries SET cycleId = :cycleId, epochDay = :epochDay WHERE id = :id")
    suspend fun updatePlacement(id: Long, cycleId: String, epochDay: Long)
}
