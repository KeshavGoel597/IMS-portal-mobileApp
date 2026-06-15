package com.ims.app.ui.screens.attendance

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ims.app.ui.components.*
import com.ims.app.ui.theme.*
import com.ims.app.viewmodel.AttendanceViewModel

@Composable
fun ChooseStudentScreen(
    userName: String,
    subject: String,
    attendanceViewModel: AttendanceViewModel,
    onBack: () -> Unit,
    onStudentSelectedDayWise: (studentId: String) -> Unit = {},
    onStudentSelectedMonthWise: (studentId: String) -> Unit = {}
) {
    val records by attendanceViewModel.getAttendanceBySubject(subject).collectAsState(initial = emptyList())
    var searchQuery by remember { mutableStateOf("") }
    var selectedStudentId by remember { mutableStateOf<String?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    // Get unique students and filter by search
    val students = records
        .map { Triple(it.studentName, "S", it.studentId) }
        .distinct()
        .filter { (name, _, id) ->
            searchQuery.isBlank() || name.contains(searchQuery, ignoreCase = true) || id.contains(searchQuery, ignoreCase = true)
        }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Hello, $userName!", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            OutlinedButton(onClick = onBack) { Text("Back") }
        }
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(title = "ATTENDANCE")
            Spacer(modifier = Modifier.height(8.dp))
            SubSectionHeader(title = "CHOOSE STUDENT")
            Spacer(modifier = Modifier.height(12.dp))

            IMSSearchBar(query = searchQuery, onQueryChange = { searchQuery = it }, placeholder = "Search student name or ID...")
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFE0E0E0)).padding(8.dp)) {
                Text("Name", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1.2f))
                Text("Role", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(0.5f))
                Text("ID", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
            }

            students.forEach { (name, role, id) ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable {
                            selectedStudentId = id
                            showDialog = true
                        },
                    shape = RoundedCornerShape(8.dp),
                    color = IMSCyanLight.copy(alpha = 0.3f)
                ) {
                    Row(modifier = Modifier.padding(12.dp)) {
                        Text(name, fontSize = 12.sp, modifier = Modifier.weight(1.2f))
                        Text(role, fontSize = 12.sp, modifier = Modifier.weight(0.5f))
                        Text(id, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    }
                }
            }

            if (students.isEmpty()) {
                Text("No students found", color = TextSecondary, modifier = Modifier.padding(16.dp))
            }
        }
    }

    // Dialog to choose Day-wise or Month-wise after selecting student
    if (showDialog && selectedStudentId != null) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("View Attendance") },
            text = { Text("Choose how to view attendance for this student:") },
            confirmButton = {
                TextButton(onClick = {
                    showDialog = false
                    onStudentSelectedDayWise(selectedStudentId!!)
                }) {
                    Text("Day-Wise", color = IMSCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDialog = false
                    onStudentSelectedMonthWise(selectedStudentId!!)
                }) {
                    Text("Month-Wise", color = IMSCyan)
                }
            }
        )
    }
}
