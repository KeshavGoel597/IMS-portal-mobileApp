package com.ims.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ims.app.data.db.AppDatabase
import com.ims.app.data.model.AttendanceRecord
import com.ims.app.data.repository.AttendanceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AttendanceViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: AttendanceRepository

    private val _operationStatus = MutableStateFlow<String?>(null)
    val operationStatus: StateFlow<String?> = _operationStatus

    private val _selectedSubject = MutableStateFlow("")
    val selectedSubject: StateFlow<String> = _selectedSubject

    init {
        val db = AppDatabase.getDatabase(application)
        repository = AttendanceRepository(db.attendanceDao(), db.newsDao())
    }

    fun selectSubject(subject: String) { _selectedSubject.value = subject }
    fun clearStatus() { _operationStatus.value = null }

    fun getAttendanceBySubject(subject: String): Flow<List<AttendanceRecord>> =
        repository.getBySubject(subject)

    fun getAttendanceBySubjectAndDate(subject: String, date: String): Flow<List<AttendanceRecord>> =
        repository.getBySubjectAndDate(subject, date)

    fun getAttendanceByStudent(studentId: String): Flow<List<AttendanceRecord>> =
        repository.getByStudent(studentId)

    fun getAttendanceBySubjectAndStudent(subject: String, studentId: String): Flow<List<AttendanceRecord>> =
        repository.getBySubjectAndStudent(subject, studentId)

    fun markAttendance(record: AttendanceRecord) {
        viewModelScope.launch {
            repository.markAttendance(record)
        }
    }

    fun submitAttendanceBatch(records: List<AttendanceRecord>) {
        viewModelScope.launch {
            repository.markAttendanceBatch(records)
            _operationStatus.value = "Attendance Submitted successfully !!"
        }
    }

    fun updateAttendance(record: AttendanceRecord) {
        viewModelScope.launch {
            repository.updateAttendance(record)
        }
    }

    fun deleteAttendance(record: AttendanceRecord) {
        viewModelScope.launch {
            repository.deleteAttendance(record)
        }
    }
}
