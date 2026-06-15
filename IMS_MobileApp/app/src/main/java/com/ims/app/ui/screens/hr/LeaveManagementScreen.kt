package com.ims.app.ui.screens.hr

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
import com.ims.app.data.model.LeaveRequest
import com.ims.app.ui.components.*
import com.ims.app.ui.theme.*
import com.ims.app.viewmodel.HRViewModel

@Composable
fun LeaveManagementScreen(
    userName: String,
    userRole: String,
    hrViewModel: HRViewModel,
    onBack: () -> Unit,
    onLeaveForm: () -> Unit,
    onLeaveDetail: (Long) -> Unit
) {
    val leaveRequests by hrViewModel.allLeaveRequests.collectAsState(initial = emptyList())
    var filterExpanded by remember { mutableStateOf(false) }
    var filterStatus by remember { mutableStateOf("All") }
    var dateFrom by remember { mutableStateOf("") }
    var dateTo by remember { mutableStateOf("") }

    // Functional filtering by status and date range
    val filteredRequests = leaveRequests.filter { req ->
        val matchStatus = filterStatus == "All" || req.status == filterStatus
        val matchDateFrom = dateFrom.isBlank() || req.fromDate >= dateFrom
        val matchDateTo = dateTo.isBlank() || req.toDate <= dateTo
        matchStatus && matchDateFrom && matchDateTo
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Hello, $userName!", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            OutlinedButton(onClick = onBack) { Text("Back") }
        }
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(title = "HUMAN RESOURCES")
            Spacer(modifier = Modifier.height(8.dp))
            if (userRole == "Admin") SubSectionHeader(title = "Leave Management System : ADMIN")
            else SubSectionHeader(title = "Leave Management System : Applier")
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Box {
                    OutlinedButton(onClick = { filterExpanded = !filterExpanded }) { Text("Filter▼") }
                    DropdownMenu(expanded = filterExpanded, onDismissRequest = { filterExpanded = false }) {
                        listOf("All", "Pending", "Approved", "Rejected").forEach { s ->
                            DropdownMenuItem(text = { Text(s) }, onClick = { filterStatus = s; filterExpanded = false })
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

            if (userRole == "Admin") {
                Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFE0E0E0)).padding(8.dp)) {
                    Text("Name", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text("Date", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text("Remark", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Text("Solved", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(0.6f))
                    Text("Remove", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(0.5f))
                }
                filteredRequests.forEach { request ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp, horizontal = 8.dp).clickable { onLeaveDetail(request.id) }, verticalAlignment = Alignment.CenterVertically) {
                        Text(request.employeeName, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        Text(request.fromDate, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        Text(if (request.remarkByApplier.length > 12) request.remarkByApplier.take(12) + "..." else request.remarkByApplier, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        Text(text = if (request.solvedLevel1 && request.solvedLevel2) "✅" else if (request.solvedLevel1) "🟡" else "❌", fontSize = 14.sp, modifier = Modifier.weight(0.6f))
                        IconButton(onClick = { hrViewModel.deleteLeave(request) }, modifier = Modifier.weight(0.5f).size(24.dp)) { Icon(Icons.Default.Close, "Remove", tint = IMSRed, modifier = Modifier.size(16.dp)) }
                    }
                    HorizontalDivider()
                }
            } else {
                filteredRequests.forEach { request ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp, horizontal = 8.dp).clickable { onLeaveDetail(request.id) }, verticalAlignment = Alignment.CenterVertically) {
                        Text(request.employeeName, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Text(request.fromDate, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Text(request.status, fontSize = 12.sp, modifier = Modifier.weight(0.8f), color = when(request.status) { "Approved" -> IMSGreen; "Rejected" -> IMSRed; else -> IMSYellow })
                        IconButton(onClick = { hrViewModel.deleteLeave(request) }, modifier = Modifier.weight(0.5f).size(24.dp)) { Icon(Icons.Default.Close, "Remove", tint = IMSRed, modifier = Modifier.size(16.dp)) }
                    }
                    HorizontalDivider()
                }
            }

            if (filteredRequests.isEmpty()) {
                Text("No leave requests matching filters", color = TextSecondary, modifier = Modifier.padding(16.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))
            // Only students can apply for leave
            if (userRole == "Student") {
                Button(onClick = onLeaveForm, colors = ButtonDefaults.buttonColors(containerColor = IMSCyan), shape = RoundedCornerShape(8.dp), modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Apply for Leave", fontWeight = FontWeight.Bold) }
            }
        }
    }
}
