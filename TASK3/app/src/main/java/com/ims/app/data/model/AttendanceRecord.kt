package com.ims.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance_records")
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentName: String,
    val studentId: String,
    val subject: String,
    val date: String,
    val isPresent: Boolean = false,
    val remark: String = "",
    val reply: String = ""
)
