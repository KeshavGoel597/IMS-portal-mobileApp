package com.ims.app.data.repository

import com.ims.app.data.db.AttendanceDao
import com.ims.app.data.db.NewsDao
import com.ims.app.data.model.AttendanceRecord
import com.ims.app.data.model.NewsItem
import kotlinx.coroutines.flow.Flow

class AttendanceRepository(
    private val attendanceDao: AttendanceDao,
    private val newsDao: NewsDao
) {
    // Attendance
    fun getBySubject(subject: String) = attendanceDao.getBySubject(subject)
    fun getBySubjectAndDate(subject: String, date: String) = attendanceDao.getBySubjectAndDate(subject, date)
    fun getBySubjectAndStudent(subject: String, studentId: String) = attendanceDao.getBySubjectAndStudent(subject, studentId)
    fun getByStudent(studentId: String) = attendanceDao.getByStudent(studentId)
    fun getBySubjectAndDateRange(subject: String, startDate: String, endDate: String) =
        attendanceDao.getBySubjectAndDateRange(subject, startDate, endDate)
    suspend fun markAttendance(record: AttendanceRecord) = attendanceDao.insert(record)
    suspend fun markAttendanceBatch(records: List<AttendanceRecord>) = attendanceDao.insertAll(records)
    suspend fun updateAttendance(record: AttendanceRecord) = attendanceDao.update(record)
    suspend fun deleteAttendance(record: AttendanceRecord) = attendanceDao.delete(record)

    // News
    val allNews: Flow<List<NewsItem>> = newsDao.getAll()
    suspend fun addNews(item: NewsItem) = newsDao.insert(item)
}
