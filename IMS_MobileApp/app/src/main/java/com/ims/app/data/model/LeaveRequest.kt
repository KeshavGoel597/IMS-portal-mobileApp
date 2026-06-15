package com.ims.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leave_requests")
data class LeaveRequest(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val employeeName: String,
    val employeeRole: String = "",
    val employeeId: String = "",
    val fromDate: String,
    val toDate: String,
    val remarkByApplier: String = "",
    val replyRemarkByAdmin: String = "",
    val status: String = "Pending", // Pending, Approved, Rejected
    val solvedLevel1: Boolean = false,
    val solvedLevel2: Boolean = false
)
