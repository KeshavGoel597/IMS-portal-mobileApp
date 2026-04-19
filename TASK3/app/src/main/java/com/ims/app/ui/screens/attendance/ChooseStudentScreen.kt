package com.ims.app.ui.screens.attendance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
    onBack: () -> Unit
) {
    val records by attendanceViewModel.getAttendanceBySubject(subject).collectAsState(initial = emptyList())
    var filterExpanded by remember { mutableStateOf(false) }
    var dateFrom by remember { mutableStateOf("") }
    var dateTo by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }

    // Apply date and name filtering
    val filteredRecords = records.filter { rec ->
        val matchDate = (dateFrom.isBlank() || rec.date >= dateFrom) && (dateTo.isBlank() || rec.date <= dateTo)
        val matchSearch = searchQuery.isBlank() || rec.studentName.contains(searchQuery, ignoreCase = true) || rec.studentId.contains(searchQuery, ignoreCase = true)
        matchDate && matchSearch
    }

    // Get unique students from filtered records
    val students = filteredRecords.map { Triple(it.studentName, "S", it.studentId) }.distinct()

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

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Box {
                    OutlinedButton(onClick = { filterExpanded = !filterExpanded }) { Text("Filter▼") }
                    DropdownMenu(expanded = filterExpanded, onDismissRequest = { filterExpanded = false }) {
                        DropdownMenuItem(text = { Text("Clear filters") }, onClick = { dateFrom = ""; dateTo = ""; searchQuery = ""; filterExpanded = false })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Date : ", fontSize = 13.sp)
                    OutlinedTextField(value = dateFrom, onValueChange = { dateFrom = it }, modifier = Modifier.width(70.dp).height(40.dp), singleLine = true, textStyle = MaterialTheme.typography.labelSmall, placeholder = { Text("from", fontSize = 10.sp) })
                    Text(" - ")
                    OutlinedTextField(value = dateTo, onValueChange = { dateTo = it }, modifier = Modifier.width(70.dp).height(40.dp), singleLine = true, textStyle = MaterialTheme.typography.labelSmall, placeholder = { Text("to", fontSize = 10.sp) })
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            IMSSearchBar(query = searchQuery, onQueryChange = { searchQuery = it }, placeholder = "Search student name or ID...")
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFE0E0E0)).padding(8.dp)) {
                Text("Name", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1.2f))
                Text("Role", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(0.5f))
                Text("ID", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
            }

            students.forEach { (name, role, id) ->
                Surface(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp), color = IMSCyanLight.copy(alpha = 0.3f)) {
                    Row(modifier = Modifier.padding(12.dp)) {
                        Text(name, fontSize = 12.sp, modifier = Modifier.weight(1.2f))
                        Text(role, fontSize = 12.sp, modifier = Modifier.weight(0.5f))
                        Text(id, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    }
                }
            }

            if (students.isEmpty()) {
                Text("No students found for the selected filters", color = TextSecondary, modifier = Modifier.padding(16.dp))
            }
        }
    }
}
