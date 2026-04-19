package com.ims.app.data.db

import androidx.room.*
import com.ims.app.data.model.LeaveRequest
import kotlinx.coroutines.flow.Flow

@Dao
interface LeaveDao {
    @Query("SELECT * FROM leave_requests ORDER BY id DESC")
    fun getAll(): Flow<List<LeaveRequest>>

    @Query("SELECT * FROM leave_requests WHERE employeeName = :name ORDER BY id DESC")
    fun getByEmployee(name: String): Flow<List<LeaveRequest>>

    @Query("SELECT * FROM leave_requests WHERE id = :id")
    suspend fun getById(id: Long): LeaveRequest?

    @Query("SELECT * FROM leave_requests WHERE fromDate >= :startDate AND toDate <= :endDate")
    fun getByDateRange(startDate: String, endDate: String): Flow<List<LeaveRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(request: LeaveRequest): Long

    @Update
    suspend fun update(request: LeaveRequest)

    @Delete
    suspend fun delete(request: LeaveRequest)
}
