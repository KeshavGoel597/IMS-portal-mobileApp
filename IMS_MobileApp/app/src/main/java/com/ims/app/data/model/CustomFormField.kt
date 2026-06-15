package com.ims.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_form_fields")
data class CustomFormField(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val formType: String, // employee_admission, payroll
    val fieldName: String,
    val fieldType: String, // String, Integer, Dropdown
    val isCompulsory: Boolean = false,
    val fieldOrder: Int = 0
)
