package com.ims.app.ui.screens.attendance

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ims.app.ui.components.*
import com.ims.app.ui.theme.*

@Composable
fun SubjectWiseScreen(
    userName: String,
    userRole: String = "Student",
    subject: String,
    onBack: () -> Unit,
    onDayWise: () -> Unit,
    onMonthWise: () -> Unit,
    onChooseStudent: () -> Unit
) {
    // For Admin/Faculty: must choose student first before day-wise/month-wise
    var showChooseStudentAlert by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Hello, $userName!", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            OutlinedButton(onClick = onBack) { Text("Back") }
        }
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(title = "ATTENDANCE")
            Spacer(modifier = Modifier.height(8.dp))
            SubSectionHeader(title = "Subject-wise")
            Spacer(modifier = Modifier.height(8.dp))
            SubSectionHeader(title = subject)
            Spacer(modifier = Modifier.height(24.dp))

            if (userRole == "Admin" || userRole == "Faculty") {
                // Admin/Faculty flow: Choose Student first, then Day/Month wise
                ModuleCard(title = "Choose Student", modifier = Modifier.fillMaxWidth().height(70.dp), onClick = onChooseStudent)
                Spacer(modifier = Modifier.height(16.dp))
                ModuleCard(title = "Day - Wise", modifier = Modifier.fillMaxWidth().height(70.dp), onClick = {
                    showChooseStudentAlert = true
                })
                Spacer(modifier = Modifier.height(16.dp))
                ModuleCard(title = "Month - Wise", modifier = Modifier.fillMaxWidth().height(70.dp), onClick = {
                    showChooseStudentAlert = true
                })
            } else {
                // Student flow: Day-Wise and Month-Wise directly
                ModuleCard(title = "Day - Wise", modifier = Modifier.fillMaxWidth().height(70.dp), onClick = onDayWise)
                Spacer(modifier = Modifier.height(16.dp))
                ModuleCard(title = "Month - Wise", modifier = Modifier.fillMaxWidth().height(70.dp), onClick = onMonthWise)
            }
        }
    }

    // Alert dialog for Admin/Faculty trying to access day/month wise without choosing student
    if (showChooseStudentAlert) {
        AlertDialog(
            onDismissRequest = { showChooseStudentAlert = false },
            confirmButton = {
                TextButton(onClick = { showChooseStudentAlert = false; onChooseStudent() }) {
                    Text("Choose Student", color = IMSCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = { showChooseStudentAlert = false }) {
                    Text("Cancel")
                }
            },
            title = { Text("Choose Student First") },
            text = { Text("Please select a student before viewing day-wise or month-wise attendance.") }
        )
    }
}
