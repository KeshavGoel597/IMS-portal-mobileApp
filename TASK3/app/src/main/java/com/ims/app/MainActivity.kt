package com.ims.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.ims.app.ui.navigation.IMSNavGraph
import com.ims.app.ui.theme.IMSAppTheme
import com.ims.app.viewmodel.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IMSAppTheme {
                val navController = rememberNavController()
                val authViewModel: AuthViewModel = viewModel()
                val dashboardViewModel: DashboardViewModel = viewModel()
                val hrViewModel: HRViewModel = viewModel()
                val attendanceViewModel: AttendanceViewModel = viewModel()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        IMSNavGraph(
                            navController = navController,
                            authViewModel = authViewModel,
                            dashboardViewModel = dashboardViewModel,
                            hrViewModel = hrViewModel,
                            attendanceViewModel = attendanceViewModel
                        )
                    }
                }
            }
        }
    }
}
