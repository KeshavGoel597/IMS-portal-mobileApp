package com.ims.app.data.db

import androidx.room.*
import com.ims.app.data.model.AttendanceRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance_records WHERE subject = :subject ORDER BY date DESC")
    fun getBySubject(subject: String): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE subject = :subject AND date = :date")
    fun getBySubjectAndDate(subject: String, date: String): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE subject = :subject AND studentId = :studentId ORDER BY date DESC")
    fun getBySubjectAndStudent(subject: String, studentId: String): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE studentId = :studentId ORDER BY date DESC")
    fun getByStudent(studentId: String): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE subject = :subject AND date BETWEEN :startDate AND :endDate ORDER BY date")
    fun getBySubjectAndDateRange(subject: String, startDate: String, endDate: String): Flow<List<AttendanceRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: AttendanceRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<AttendanceRecord>)

    @Update
    suspend fun update(record: AttendanceRecord)

    @Delete
    suspend fun delete(record: AttendanceRecord)
}
