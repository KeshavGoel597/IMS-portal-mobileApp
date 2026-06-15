package com.ims.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ims.app.data.db.AppDatabase
import com.ims.app.data.model.*
import com.ims.app.data.repository.HRRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HRViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: HRRepository

    val allEmployees: Flow<List<Employee>>
    val allPayroll: Flow<List<PayrollEntry>>
    val allLeaveRequests: Flow<List<LeaveRequest>>

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val searchResults: Flow<List<Employee>>

    private val _operationStatus = MutableStateFlow<String?>(null)
    val operationStatus: StateFlow<String?> = _operationStatus

    init {
        val db = AppDatabase.getDatabase(application)
        repository = HRRepository(
            db.employeeDao(), db.payrollDao(), db.leaveDao(), db.customFormDao()
        )
        allEmployees = repository.allEmployees
        allPayroll = repository.allPayroll
        allLeaveRequests = repository.allLeaveRequests
        searchResults = _searchQuery.flatMapLatest { query ->
            if (query.isBlank()) repository.allEmployees
            else repository.searchEmployees(query)
        }
    }

    fun updateSearchQuery(query: String) { _searchQuery.value = query }
    fun clearStatus() { _operationStatus.value = null }

    // Employee operations
    fun addEmployee(name: String, role: String, employeeId: String, department: String = "", salary: Double = 0.0) {
        viewModelScope.launch {
            repository.addEmployee(Employee(name = name, role = role, employeeId = employeeId, department = department, salary = salary))
            _operationStatus.value = "Employee added successfully!"
        }
    }

    fun updateEmployee(employee: Employee) {
        viewModelScope.launch {
            repository.updateEmployee(employee)
        }
    }

    fun deleteEmployee(id: Long) {
        viewModelScope.launch {
            repository.deleteEmployee(id)
            _operationStatus.value = "Employee removed"
        }
    }

    // Payroll operations
    fun addPayrollEntry(name: String, employeeId: String, salary: Double, month: String) {
        viewModelScope.launch {
            repository.addPayroll(PayrollEntry(employeeName = name, employeeId = employeeId, salary = salary, month = month))
            _operationStatus.value = "Payroll entry added"
        }
    }

    fun approvePayrollLevel1(entry: PayrollEntry) {
        viewModelScope.launch {
            val updated = entry.copy(
                approvedLevel1 = true,
                status = if (entry.approvedLevel2) "Approved" else entry.status
            )
            repository.updatePayroll(updated)
            _operationStatus.value = "Payroll approved at Level 1"
        }
    }

    fun approvePayrollLevel2(entry: PayrollEntry) {
        viewModelScope.launch {
            val updated = entry.copy(
                approvedLevel2 = true,
                status = if (entry.approvedLevel1) "Approved" else entry.status
            )
            repository.updatePayroll(updated)
            _operationStatus.value = "Payroll approved at Level 2"
        }
    }

    fun rejectPayroll(entry: PayrollEntry) {
        viewModelScope.launch {
            repository.updatePayroll(entry.copy(status = "Rejected", approvedLevel1 = false, approvedLevel2 = false))
            _operationStatus.value = "Payroll rejected"
        }
    }

    // Leave operations
    fun submitLeaveRequest(name: String, role: String, empId: String, from: String, to: String, remark: String) {
        viewModelScope.launch {
            repository.addLeaveRequest(LeaveRequest(
                employeeName = name, employeeRole = role, employeeId = empId,
                fromDate = from, toDate = to, remarkByApplier = remark
            ))
            _operationStatus.value = "Leave Submitted successfully !!"
        }
    }

    fun approveLeaveLevel1(request: LeaveRequest, replyRemark: String) {
        viewModelScope.launch {
            val updated = request.copy(
                solvedLevel1 = true,
                replyRemarkByAdmin = replyRemark,
                status = if (request.solvedLevel2) "Approved" else "Pending"
            )
            repository.updateLeaveRequest(updated)
            _operationStatus.value = "Reply Submitted successfully !!"
        }
    }

    fun approveLeaveLevel2(request: LeaveRequest) {
        viewModelScope.launch {
            val updated = request.copy(
                solvedLevel2 = true,
                status = if (request.solvedLevel1) "Approved" else "Pending"
            )
            repository.updateLeaveRequest(updated)
            _operationStatus.value = "Leave approved at Level 2"
        }
    }

    fun rejectLeave(request: LeaveRequest, remark: String) {
        viewModelScope.launch {
            repository.updateLeaveRequest(request.copy(status = "Rejected", replyRemarkByAdmin = remark))
            _operationStatus.value = "Leave rejected"
        }
    }

    fun deleteLeave(request: LeaveRequest) {
        viewModelScope.launch {
            repository.deleteLeaveRequest(request)
        }
    }

    // Custom form operations
    fun getCustomFormFields(formType: String) = repository.getCustomFormFields(formType)

    fun addCustomFormField(formType: String, fieldName: String, fieldType: String, isCompulsory: Boolean, order: Int) {
        viewModelScope.launch {
            repository.addCustomFormField(CustomFormField(
                formType = formType, fieldName = fieldName, fieldType = fieldType,
                isCompulsory = isCompulsory, fieldOrder = order
            ))
        }
    }

    fun updateCustomFormField(field: CustomFormField) {
        viewModelScope.launch {
            repository.updateCustomFormField(field)
        }
    }

    fun deleteCustomFormField(field: CustomFormField) {
        viewModelScope.launch {
            repository.deleteCustomFormField(field)
        }
    }
}
