package com.ims.app.ui.screens.attendance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ims.app.data.model.AttendanceRecord
import com.ims.app.ui.components.*
import com.ims.app.ui.theme.*
import com.ims.app.viewmodel.AttendanceViewModel

@Composable
fun DayWiseScreen(
    userName: String,
    userRole: String,
    subject: String,
    attendanceViewModel: AttendanceViewModel,
    onBack: () -> Unit
) {
    val records by attendanceViewModel.getAttendanceBySubject(subject).collectAsState(initial = emptyList())
    val status by attendanceViewModel.operationStatus.collectAsState()
    var filterExpanded by remember { mutableStateOf(false) }
    var filterType by remember { mutableStateOf("All") }
    var dateFrom by remember { mutableStateOf("") }
    var dateTo by remember { mutableStateOf("") }

    // Apply date and presence filtering
    val filteredRecords = records.filter { rec ->
        val matchFrom = dateFrom.isBlank() || rec.date >= dateFrom
        val matchTo = dateTo.isBlank() || rec.date <= dateTo
        val matchFilter = when (filterType) {
            "Present" -> rec.isPresent
            "Absent" -> !rec.isPresent
            else -> true
        }
        matchFrom && matchTo && matchFilter
    }

    // Mutable list for marking attendance
    var mutableRecords by remember(filteredRecords) { mutableStateOf(filteredRecords.map { it.copy() }) }
    LaunchedEffect(filteredRecords) { mutableRecords = filteredRecords.map { it.copy() } }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Hello, $userName!", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            OutlinedButton(onClick = onBack) { Text("Back") }
        }
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(title = "ATTENDANCE")
            Spacer(modifier = Modifier.height(8.dp))
            SubSectionHeader(title = "Subject-wise : Day-wise")
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Box {
                    OutlinedButton(onClick = { filterExpanded = !filterExpanded }) { Text("Filter▼") }
                    DropdownMenu(expanded = filterExpanded, onDismissRequest = { filterExpanded = false }) {
                        DropdownMenuItem(text = { Text("All") }, onClick = { filterType = "All"; dateFrom = ""; dateTo = ""; filterExpanded = false })
                        DropdownMenuItem(text = { Text("Present only") }, onClick = { filterType = "Present"; filterExpanded = false })
                        DropdownMenuItem(text = { Text("Absent only") }, onClick = { filterType = "Absent"; filterExpanded = false })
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

            if (userRole == "Admin" || userRole == "Faculty") {
                // Admin view: mark attendance with toggles and EDITABLE remarks
                Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFE0E0E0)).padding(8.dp)) {
                    Text("Date", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text("Mark", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(0.5f))
                    Text("Remark", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text("Reply", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(0.8f))
                    Text("", modifier = Modifier.weight(0.3f))
                }

                mutableRecords.forEachIndexed { index, record ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(record.date, fontSize = 10.sp, modifier = Modifier.weight(1f))
                        Switch(
                            checked = record.isPresent,
                            onCheckedChange = { checked -> mutableRecords = mutableRecords.toMutableList().also { it[index] = record.copy(isPresent = checked) } },
                            colors = SwitchDefaults.colors(checkedThumbColor = IMSGreen, uncheckedThumbColor = IMSOrange),
                            modifier = Modifier.weight(0.5f).height(24.dp)
                        )
                        // EDITABLE remark (was read-only, now allows faculty/admin to add notes)
                        OutlinedTextField(
                            value = record.remark,
                            onValueChange = { remark -> mutableRecords = mutableRecords.toMutableList().also { it[index] = record.copy(remark = remark) } },
                            modifier = Modifier.weight(1f).height(36.dp),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.labelSmall,
                            placeholder = { Text("note", fontSize = 9.sp) }
                        )
                        OutlinedTextField(
                            value = record.reply,
                            onValueChange = { reply -> mutableRecords = mutableRecords.toMutableList().also { it[index] = record.copy(reply = reply) } },
                            modifier = Modifier.weight(0.8f).height(36.dp),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.labelSmall,
                            placeholder = { Text("reply", fontSize = 9.sp) }
                        )
                        IconButton(onClick = { attendanceViewModel.deleteAttendance(record) }, modifier = Modifier.weight(0.3f).size(20.dp)) {
                            Icon(Icons.Default.Close, "Remove", tint = IMSRed, modifier = Modifier.size(14.dp))
                        }
                    }
                    HorizontalDivider()
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("Toggle = mark present/absent  |  Remark = optional note", fontSize = 11.sp, color = TextSecondary, modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { attendanceViewModel.submitAttendanceBatch(mutableRecords) },
                    colors = ButtonDefaults.buttonColors(containerColor = IMSOrange),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) { Text("SUBMIT", fontWeight = FontWeight.Bold, color = Color.White) }
            } else {
                // Student view: read-only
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
            }

            if (status != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(status!!, color = IMSGreen, fontSize = 14.sp)
                LaunchedEffect(status) { kotlinx.coroutines.delay(2000); attendanceViewModel.clearStatus() }
            }

            if (filteredRecords.isEmpty()) {
                Text("No records found for the selected date range", color = TextSecondary, modifier = Modifier.padding(16.dp))
            }
        }
    }
}
