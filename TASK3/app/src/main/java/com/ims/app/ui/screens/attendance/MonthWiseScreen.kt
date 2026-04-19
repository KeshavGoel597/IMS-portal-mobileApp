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
fun MonthWiseScreen(
    userName: String,
    subject: String,
    attendanceViewModel: AttendanceViewModel,
    onBack: () -> Unit
) {
    val records by attendanceViewModel.getAttendanceBySubject(subject).collectAsState(initial = emptyList())
    var filterExpanded by remember { mutableStateOf(false) }
    var filterType by remember { mutableStateOf("All") }
    var dateFrom by remember { mutableStateOf("") }
    var dateTo by remember { mutableStateOf("") }

    // Functional filtering: date range + presence filter
    val filteredRecords = records.filter { rec ->
        val matchDate = (dateFrom.isBlank() || rec.date >= dateFrom) && (dateTo.isBlank() || rec.date <= dateTo)
        val matchFilter = when (filterType) {
            "Present" -> rec.isPresent
            "Absent" -> !rec.isPresent
            else -> true
        }
        matchDate && matchFilter
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Hello, $userName!", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            OutlinedButton(onClick = onBack) { Text("Back") }
        }
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(title = "ATTENDANCE")
            Spacer(modifier = Modifier.height(8.dp))
            SubSectionHeader(title = "Subject-wise : Month-wise")
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Box {
                    OutlinedButton(onClick = { filterExpanded = !filterExpanded }) { Text("Filter▼") }
                    DropdownMenu(expanded = filterExpanded, onDismissRequest = { filterExpanded = false }) {
                        listOf("All", "Present", "Absent").forEach { f ->
                            DropdownMenuItem(text = { Text(f) }, onClick = { filterType = f; filterExpanded = false })
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Date : ", fontSize = 13.sp)
                    OutlinedTextField(value = dateFrom, onValueChange = { dateFrom = it }, modifier = Modifier.width(70.dp).height(40.dp), singleLine = true, textStyle = MaterialTheme.typography.labelSmall, placeholder = { Text("from", fontSize = 10.sp) })
                    Text(" - ")
                    OutlinedTextField(value = dateTo, onValueChange = { dateTo = it }, modifier = Modifier.width(70.dp).height(40.dp), singleLine = true, textStyle = MaterialTheme.typography.labelSmall, placeholder = { Text("to", fontSize = 10.sp) })
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFE0E0E0)).padding(8.dp)) {
                Text("Date/month", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1.2f))
                Text("A/P", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(0.5f))
                Text("Remark", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
            }

            filteredRecords.forEach { record ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 8.dp)) {
                    Text(record.date, fontSize = 12.sp, modifier = Modifier.weight(1.2f))
                    Text(if (record.isPresent) "P" else "A", fontSize = 12.sp, modifier = Modifier.weight(0.5f), color = if (record.isPresent) IMSGreen else IMSRed)
                    Text(if (record.remark.isEmpty()) "-" else record.remark, fontSize = 12.sp, modifier = Modifier.weight(1f))
                }
                HorizontalDivider()
            }

            if (filteredRecords.isEmpty()) {
                Text("No attendance records found for the selected filters", color = TextSecondary, modifier = Modifier.padding(16.dp))
            }
        }
    }
}
