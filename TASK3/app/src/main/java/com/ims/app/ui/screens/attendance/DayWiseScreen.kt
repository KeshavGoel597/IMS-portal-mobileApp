package com.ims.app.ui.screens.attendance

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
    var dateFrom by remember { mutableStateOf("") }
    var dateTo by remember { mutableStateOf("") }

    // Mutable list for marking attendance
    var mutableRecords by remember(records) { mutableStateOf(records.map { it.copy() }) }

    LaunchedEffect(records) { mutableRecords = records.map { it.copy() } }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Hello, $userName!", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            OutlinedButton(onClick = onBack) { Text("Back") }
        }
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(title = "ATTENDANCE")
            Spacer(modifier = Modifier.height(8.dp))
            SubSectionHeader(title = "Subject-wise")
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                OutlinedButton(onClick = { filterExpanded = !filterExpanded }) { Text("Filter▼") }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Date : ", fontSize = 13.sp)
                    OutlinedTextField(value = dateFrom, onValueChange = { dateFrom = it }, modifier = Modifier.width(60.dp).height(40.dp), singleLine = true, textStyle = MaterialTheme.typography.labelSmall)
                    Text(" - ")
                    OutlinedTextField(value = dateTo, onValueChange = { dateTo = it }, modifier = Modifier.width(60.dp).height(40.dp), singleLine = true, textStyle = MaterialTheme.typography.labelSmall)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (userRole == "Admin" || userRole == "Faculty") {
                // Admin view: mark attendance with toggles
                Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFE0E0E0)).padding(8.dp)) {
                    Text("Date", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1.2f))
                    Text("Mark", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(0.6f))
                    Text("Remark", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text("Reply", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(0.8f))
                    Text("", modifier = Modifier.weight(0.4f))
                }

                mutableRecords.forEachIndexed { index, record ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp, horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(record.date, fontSize = 11.sp, modifier = Modifier.weight(1.2f))
                        Switch(
                            checked = record.isPresent,
                            onCheckedChange = { checked -> mutableRecords = mutableRecords.toMutableList().also { it[index] = record.copy(isPresent = checked) } },
                            colors = SwitchDefaults.colors(checkedThumbColor = IMSGreen, uncheckedThumbColor = IMSOrange),
                            modifier = Modifier.weight(0.6f).height(24.dp)
                        )
                        Text(if (record.remark.isEmpty()) "-" else record.remark, fontSize = 10.sp, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = record.reply, onValueChange = { reply -> mutableRecords = mutableRecords.toMutableList().also { it[index] = record.copy(reply = reply) } }, modifier = Modifier.weight(0.8f).height(36.dp), singleLine = true, textStyle = MaterialTheme.typography.labelSmall)
                        IconButton(onClick = { attendanceViewModel.deleteAttendance(record) }, modifier = Modifier.weight(0.4f).size(20.dp)) {
                            Icon(Icons.Default.Close, "Remove", tint = IMSRed, modifier = Modifier.size(14.dp))
                        }
                    }
                    HorizontalDivider()
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("Tap on the toggle to mark attendance", fontSize = 12.sp, color = TextSecondary, modifier = Modifier.align(Alignment.CenterHorizontally))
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
                records.forEach { record ->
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
        }
    }
}
