package com.ims.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ims.app.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        User::class,
        Employee::class,
        AttendanceRecord::class,
        PayrollEntry::class,
        LeaveRequest::class,
        NewsItem::class,
        CustomFormField::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun employeeDao(): EmployeeDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun payrollDao(): PayrollDao
    abstract fun leaveDao(): LeaveDao
    abstract fun newsDao(): NewsDao
    abstract fun customFormDao(): CustomFormDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ims_database"
                )
                    .addCallback(SeedDatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedDatabaseCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    seedUsers(database.userDao())
                    seedEmployees(database.employeeDao())
                    seedNews(database.newsDao())
                    seedAttendance(database.attendanceDao())
                    seedPayroll(database.payrollDao())
                    seedLeaveRequests(database.leaveDao())
                    seedCustomFormFields(database.customFormDao())
                }
            }
        }

        private suspend fun seedUsers(dao: UserDao) {
            dao.insert(User(name = "Admin User", email = "admin@ims.edu", password = "admin123", role = "Admin"))
            dao.insert(User(name = "Aru Student", email = "student@ims.edu", password = "student123", role = "Student"))
            dao.insert(User(name = "Prof. Sharma", email = "faculty@ims.edu", password = "faculty123", role = "Faculty"))
            dao.insert(User(name = "John Employee", email = "employee@ims.edu", password = "emp123", role = "Faculty"))
        }

        private suspend fun seedEmployees(dao: EmployeeDao) {
            dao.insert(Employee(name = "ABC", role = "Faculty", employeeId = "EMP001", department = "CSE", salary = 100000.0))
            dao.insert(Employee(name = "XYZ", role = "Faculty", employeeId = "EMP002", department = "ECE", salary = 120000.0))
            dao.insert(Employee(name = "Prof. Sharma", role = "HOD", employeeId = "EMP003", department = "CSE", salary = 150000.0))
            dao.insert(Employee(name = "Dr. Gupta", role = "Faculty", employeeId = "EMP004", department = "Mathematics", salary = 110000.0))
        }

        private suspend fun seedNews(dao: NewsDao) {
            dao.insert(NewsItem(title = "Mid-Semester Exams Schedule Released", content = "The mid-semester examination schedule for Spring 2026 has been published. Please check the academic calendar.", date = "2026-04-15"))
            dao.insert(NewsItem(title = "Annual Sports Day", content = "Annual sports day will be held on April 25th. All students are encouraged to participate.", date = "2026-04-10"))
            dao.insert(NewsItem(title = "New Library Timings", content = "Library will remain open until 11 PM starting from this semester.", date = "2026-04-05"))
        }

        private suspend fun seedAttendance(dao: AttendanceDao) {
            val subjects = listOf("MDL", "DASS")
            val students = listOf(
                Pair("ABC", "2024101075"),
                Pair("Aru Student", "2024101051")
            )
            val dates = listOf("2026-01-21", "2026-01-22", "2026-01-23")

            for (subject in subjects) {
                for ((name, sid) in students) {
                    for ((i, date) in dates.withIndex()) {
                        dao.insert(
                            AttendanceRecord(
                                studentName = name,
                                studentId = sid,
                                subject = subject,
                                date = date,
                                isPresent = i != 2, // Last date marked absent for variety
                                remark = if (i == 2 && name == "ABC") "Proxy was detected" else ""
                            )
                        )
                    }
                }
            }
        }

        private suspend fun seedPayroll(dao: PayrollDao) {
            dao.insert(PayrollEntry(employeeName = "ABC", employeeId = "EMP001", salary = 100000.0, month = "April 2026", status = "Approved", approvedLevel1 = true, approvedLevel2 = true))
            dao.insert(PayrollEntry(employeeName = "XYZ", employeeId = "EMP002", salary = 120000.0, month = "April 2026", status = "Not Approved"))
        }

        private suspend fun seedLeaveRequests(dao: LeaveDao) {
            dao.insert(LeaveRequest(
                employeeName = "XYZ", employeeRole = "Faculty", employeeId = "EMP002",
                fromDate = "2026-04-21", toDate = "2026-04-25",
                remarkByApplier = "Family function", status = "Pending"
            ))
            dao.insert(LeaveRequest(
                employeeName = "ABC", employeeRole = "Faculty", employeeId = "EMP001",
                fromDate = "2026-04-15", toDate = "2026-04-16",
                remarkByApplier = "Medical leave", replyRemarkByAdmin = "Approved, take care",
                status = "Approved", solvedLevel1 = true, solvedLevel2 = true
            ))
        }

        private suspend fun seedCustomFormFields(dao: CustomFormDao) {
            dao.insert(CustomFormField(formType = "employee_admission", fieldName = "Name", fieldType = "String", isCompulsory = true, fieldOrder = 1))
            dao.insert(CustomFormField(formType = "employee_admission", fieldName = "Role", fieldType = "Dropdown", isCompulsory = true, fieldOrder = 2))
            dao.insert(CustomFormField(formType = "employee_admission", fieldName = "E.g.- ID", fieldType = "Integer", isCompulsory = false, fieldOrder = 3))
            dao.insert(CustomFormField(formType = "payroll", fieldName = "Name", fieldType = "String", isCompulsory = true, fieldOrder = 1))
            dao.insert(CustomFormField(formType = "payroll", fieldName = "Role", fieldType = "Dropdown", isCompulsory = true, fieldOrder = 2))
            dao.insert(CustomFormField(formType = "payroll", fieldName = "E.g.- ID", fieldType = "Integer", isCompulsory = false, fieldOrder = 3))
        }
    }
}
