package com.ims.app.data.db

import androidx.room.*
import com.ims.app.data.model.PayrollEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface PayrollDao {
    @Query("SELECT * FROM payroll_entries")
    fun getAll(): Flow<List<PayrollEntry>>

    @Query("SELECT * FROM payroll_entries WHERE status = :status")
    fun getByStatus(status: String): Flow<List<PayrollEntry>>

    @Query("SELECT * FROM payroll_entries WHERE id = :id")
    suspend fun getById(id: Long): PayrollEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: PayrollEntry): Long

    @Update
    suspend fun update(entry: PayrollEntry)

    @Delete
    suspend fun delete(entry: PayrollEntry)
}
