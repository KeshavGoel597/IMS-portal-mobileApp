package com.ims.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payroll_entries")
data class PayrollEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val employeeName: String,
    val employeeId: String = "",
    val salary: Double = 0.0,
    val month: String = "",
    val status: String = "Not Approved", // Not Approved, Approved, Rejected
    val approvedLevel1: Boolean = false,
    val approvedLevel2: Boolean = false,
    val remarkLevel1: String = "",
    val remarkLevel2: String = ""
)
