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

    // Aggregate by month: extract YYYY-MM from date strings and compute present/absent/total
    data class MonthSummary(val month: String, val present: Int, val absent: Int, val total: Int)

    val monthSummaries = remember(filteredRecords) {
        filteredRecords
            .groupBy { rec ->
                // Extract month from date like "2026-01-23" -> "2026-01"
                val parts = rec.date.split("-")
                if (parts.size >= 2) "${parts[0]}-${parts[1]}" else rec.date
            }
            .map { (month, recs) ->
                val present = recs.count { it.isPresent }
                val absent = recs.count { !it.isPresent }
                MonthSummary(month, present, absent, present + absent)
            }
            .sortedBy { it.month }
    }

    // Convert YYYY-MM to display name
    fun monthDisplay(ym: String): String {
        val parts = ym.split("-")
        if (parts.size < 2) return ym
        val monthNames = listOf("", "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December")
        val monthNum = parts[1].toIntOrNull() ?: return ym
        return if (monthNum in 1..12) "${monthNames[monthNum]} ${parts[0]}" else ym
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
                    OutlinedTextField(value = dateFrom, onValueChange = { dateFrom = it }, modifier = Modifier.width(80.dp).height(48.dp), singleLine = true, textStyle = MaterialTheme.typography.labelSmall, placeholder = { Text("from", fontSize = 10.sp) })
                    Text(" - ")
                    OutlinedTextField(value = dateTo, onValueChange = { dateTo = it }, modifier = Modifier.width(80.dp).height(48.dp), singleLine = true, textStyle = MaterialTheme.typography.labelSmall, placeholder = { Text("to", fontSize = 10.sp) })
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Table header - monthly aggregation
            Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFE0E0E0)).padding(8.dp)) {
                Text("Month", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1.5f))
                Text("Present", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(0.8f))
                Text("Absent", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(0.8f))
                Text("Total", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(0.6f))
            }

            monthSummaries.forEach { summary ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 8.dp)) {
                    Text(monthDisplay(summary.month), fontSize = 12.sp, modifier = Modifier.weight(1.5f))
                    Text("${summary.present}", fontSize = 12.sp, modifier = Modifier.weight(0.8f), color = IMSGreen)
                    Text("${summary.absent}", fontSize = 12.sp, modifier = Modifier.weight(0.8f), color = IMSRed)
                    Text("${summary.total}", fontSize = 12.sp, modifier = Modifier.weight(0.6f))
                }
                HorizontalDivider()
            }

            if (monthSummaries.isEmpty()) {
                Text("No attendance records found for the selected filters", color = TextSecondary, modifier = Modifier.padding(16.dp))
            }
        }
    }
}
