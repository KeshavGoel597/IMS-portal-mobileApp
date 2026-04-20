package com.ims.app.ui.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.ims.app.data.model.NewsItem
import com.ims.app.ui.screens.auth.*
import com.ims.app.ui.screens.dashboard.*
import com.ims.app.ui.screens.hr.*
import com.ims.app.ui.screens.attendance.*
import com.ims.app.viewmodel.*

object Routes {
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val DASHBOARD = "dashboard"
    const val ACADEMICS = "academics"
    const val MISCELLANEOUS = "miscellaneous"
    const val HR_HOME = "hr_home"
    const val EMPLOYEE_ADMISSION = "employee_admission"
    const val CUSTOM_FORM = "custom_form/{formType}"
    const val PAYROLL_HOME = "payroll_home"
    const val PAYROLL_FORM = "payroll_form"
    const val PAYROLL_LIST = "payroll_list"
    const val PAYROLL_APPROVAL = "payroll_approval"
    const val LEAVE_MANAGEMENT = "leave_management"
    const val LEAVE_FORM = "leave_form"
    const val LEAVE_DETAIL = "leave_detail/{leaveId}"
    const val ADVANCED_SEARCH = "advanced_search"
    const val ATTENDANCE_HOME = "attendance_home"
    const val SUBJECT_WISE = "subject_wise/{subject}"
    const val DAY_WISE = "day_wise/{subject}"
    const val MONTH_WISE = "month_wise/{subject}"
    const val CHOOSE_STUDENT = "choose_student/{subject}"
}

@Composable
fun IMSNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    dashboardViewModel: DashboardViewModel,
    hrViewModel: HRViewModel,
    attendanceViewModel: AttendanceViewModel
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val userName = currentUser?.name ?: "User"
    val userRole = currentUser?.role ?: "Admin"
    val newsItems by dashboardViewModel.allNews.collectAsState(initial = emptyList())

    NavHost(navController = navController, startDestination = Routes.LOGIN) {

        composable(Routes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToSignUp = { navController.navigate(Routes.SIGNUP) },
                onLoginSuccess = { navController.navigate(Routes.DASHBOARD) { popUpTo(Routes.LOGIN) { inclusive = true } } }
            )
        }

        composable(Routes.SIGNUP) {
            SignUpScreen(
                authViewModel = authViewModel,
                onNavigateToLogin = { navController.popBackStack() },
                onSignUpSuccess = { navController.navigate(Routes.DASHBOARD) { popUpTo(Routes.LOGIN) { inclusive = true } } }
            )
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(
                userName = userName, userRole = userRole, newsItems = newsItems,
                onNavigateToAcademics = { navController.navigate(Routes.ACADEMICS) },
                onNavigateToMiscellaneous = { navController.navigate(Routes.MISCELLANEOUS) },
                onNavigateByRoute = { route -> navController.navigate(route) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.ACADEMICS) {
            AcademicsScreen(
                userName = userName, userRole = userRole, newsItems = newsItems,
                onBack = { navController.popBackStack() },
                onNavigateToAttendance = { navController.navigate(Routes.ATTENDANCE_HOME) },
                onNavigateByRoute = { route -> navController.navigate(route) },
                onNavigateToLeaveForm = { navController.navigate(Routes.LEAVE_FORM) }
            )
        }

        composable(Routes.MISCELLANEOUS) {
            MiscellaneousScreen(
                userName = userName, userRole = userRole, newsItems = newsItems,
                onBack = { navController.popBackStack() },
                onNavigateToHR = { navController.navigate(Routes.HR_HOME) },
                onNavigateByRoute = { route -> navController.navigate(route) }
            )
        }

        // HR Screens
        composable(Routes.HR_HOME) {
            HRHomeScreen(userName = userName, userRole = userRole, onBack = { navController.popBackStack() },
                onEmployeeAdmission = { navController.navigate(Routes.EMPLOYEE_ADMISSION) },
                onPayroll = { navController.navigate(Routes.PAYROLL_HOME) },
                onLeaveManagement = { navController.navigate(Routes.LEAVE_MANAGEMENT) },
                onAdvancedSearch = { navController.navigate(Routes.ADVANCED_SEARCH) })
        }

        composable(Routes.EMPLOYEE_ADMISSION) {
            EmployeeAdmissionScreen(userName = userName, hrViewModel = hrViewModel,
                onBack = { navController.popBackStack() },
                onCustomForm = { navController.navigate("custom_form/employee_admission") })
        }

        composable(Routes.CUSTOM_FORM, arguments = listOf(navArgument("formType") { type = NavType.StringType })) {
            val formType = it.arguments?.getString("formType") ?: "employee_admission"
            CustomFormBuilderScreen(userName = userName, formType = formType, hrViewModel = hrViewModel, onBack = { navController.popBackStack() })
        }

        composable(Routes.PAYROLL_HOME) {
            PayrollScreen(userName = userName, onBack = { navController.popBackStack() },
                onPayrollList = { navController.navigate(Routes.PAYROLL_LIST) },
                onPayrollForm = { navController.navigate(Routes.PAYROLL_FORM) },
                onPayrollApproval = { navController.navigate(Routes.PAYROLL_APPROVAL) })
        }

        composable(Routes.PAYROLL_FORM) {
            PayrollFormScreen(userName = userName, hrViewModel = hrViewModel,
                onBack = { navController.popBackStack() },
                onCustomForm = { navController.navigate("custom_form/payroll") })
        }

        composable(Routes.PAYROLL_LIST) {
            PayrollListScreen(userName = userName, hrViewModel = hrViewModel,
                onBack = { navController.popBackStack() },
                onCustomForm = { navController.navigate("custom_form/payroll") })
        }

        composable(Routes.PAYROLL_APPROVAL) {
            PayrollApprovalScreen(userName = userName, hrViewModel = hrViewModel, onBack = { navController.popBackStack() })
        }

        composable(Routes.LEAVE_MANAGEMENT) {
            LeaveManagementScreen(userName = userName, userRole = userRole, hrViewModel = hrViewModel,
                onBack = { navController.popBackStack() },
                onLeaveForm = { navController.navigate(Routes.LEAVE_FORM) },
                onLeaveDetail = { id -> navController.navigate("leave_detail/$id") })
        }

        composable(Routes.LEAVE_FORM) {
            LeaveFormScreen(userName = userName, hrViewModel = hrViewModel, onBack = { navController.popBackStack() })
        }

        composable(Routes.LEAVE_DETAIL, arguments = listOf(navArgument("leaveId") { type = NavType.LongType })) {
            val leaveId = it.arguments?.getLong("leaveId") ?: 0L
            LeaveDetailScreen(userName = userName, userRole = userRole, leaveId = leaveId, hrViewModel = hrViewModel, onBack = { navController.popBackStack() })
        }

        composable(Routes.ADVANCED_SEARCH) {
            AdvancedSearchScreen(userName = userName, hrViewModel = hrViewModel, onBack = { navController.popBackStack() })
        }

        // Attendance Screens
        composable(Routes.ATTENDANCE_HOME) {
            AttendanceHomeScreen(userName = userName, onBack = { navController.popBackStack() },
                onSubjectSelected = { subject -> navController.navigate("subject_wise/$subject") })
        }

        composable(Routes.SUBJECT_WISE, arguments = listOf(navArgument("subject") { type = NavType.StringType })) {
            val subject = it.arguments?.getString("subject") ?: ""
            SubjectWiseScreen(userName = userName, userRole = userRole, subject = subject, onBack = { navController.popBackStack() },
                onDayWise = { navController.navigate("day_wise/$subject") },
                onMonthWise = { navController.navigate("month_wise/$subject") },
                onChooseStudent = { navController.navigate("choose_student/$subject") })
        }

        composable(Routes.DAY_WISE, arguments = listOf(navArgument("subject") { type = NavType.StringType })) {
            val subject = it.arguments?.getString("subject") ?: ""
            DayWiseScreen(userName = userName, userRole = userRole, subject = subject, attendanceViewModel = attendanceViewModel, onBack = { navController.popBackStack() })
        }

        composable(Routes.MONTH_WISE, arguments = listOf(navArgument("subject") { type = NavType.StringType })) {
            val subject = it.arguments?.getString("subject") ?: ""
            MonthWiseScreen(userName = userName, subject = subject, attendanceViewModel = attendanceViewModel, onBack = { navController.popBackStack() })
        }

        composable(Routes.CHOOSE_STUDENT, arguments = listOf(navArgument("subject") { type = NavType.StringType })) {
            val subject = it.arguments?.getString("subject") ?: ""
            ChooseStudentScreen(
                userName = userName, subject = subject, attendanceViewModel = attendanceViewModel,
                onBack = { navController.popBackStack() },
                onStudentSelectedDayWise = { _ ->
                    navController.navigate("day_wise/$subject")
                },
                onStudentSelectedMonthWise = { _ ->
                    navController.navigate("month_wise/$subject")
                }
            )
        }
    }
}
