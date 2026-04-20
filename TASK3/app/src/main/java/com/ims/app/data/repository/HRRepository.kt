package com.ims.app.data.repository

import com.ims.app.data.db.*
import com.ims.app.data.model.*
import kotlinx.coroutines.flow.Flow

class HRRepository(
    private val employeeDao: EmployeeDao,
    private val payrollDao: PayrollDao,
    private val leaveDao: LeaveDao,
    private val customFormDao: CustomFormDao
) {
    // Employee operations
    val allEmployees: Flow<List<Employee>> = employeeDao.getAllEmployees()
    fun searchEmployees(query: String): Flow<List<Employee>> = employeeDao.searchEmployees(query)
    suspend fun addEmployee(employee: Employee) = employeeDao.insert(employee)
    suspend fun updateEmployee(employee: Employee) = employeeDao.update(employee)
    suspend fun deleteEmployee(id: Long) = employeeDao.deleteById(id)

    // Payroll operations
    val allPayroll: Flow<List<PayrollEntry>> = payrollDao.getAll()
    fun getPayrollByStatus(status: String) = payrollDao.getByStatus(status)
    suspend fun addPayroll(entry: PayrollEntry) = payrollDao.insert(entry)
    suspend fun updatePayroll(entry: PayrollEntry) = payrollDao.update(entry)
    suspend fun getPayrollById(id: Long) = payrollDao.getById(id)

    // Leave operations
    val allLeaveRequests: Flow<List<LeaveRequest>> = leaveDao.getAll()
    fun getLeaveByEmployee(name: String) = leaveDao.getByEmployee(name)
    suspend fun addLeaveRequest(request: LeaveRequest) = leaveDao.insert(request)
    suspend fun updateLeaveRequest(request: LeaveRequest) = leaveDao.update(request)
    suspend fun getLeaveById(id: Long) = leaveDao.getById(id)
    suspend fun deleteLeaveRequest(request: LeaveRequest) = leaveDao.delete(request)

    // Custom form operations
    fun getCustomFormFields(formType: String) = customFormDao.getByFormType(formType)
    suspend fun addCustomFormField(field: CustomFormField) = customFormDao.insert(field)
    suspend fun updateCustomFormField(field: CustomFormField) = customFormDao.update(field)
    suspend fun deleteCustomFormField(field: CustomFormField) = customFormDao.delete(field)
    suspend fun deleteAllCustomFormFields(formType: String) = customFormDao.deleteAllByFormType(formType)
}
