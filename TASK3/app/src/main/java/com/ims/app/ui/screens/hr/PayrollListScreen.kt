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
import com.ims.app.data.model.PayrollEntry
import com.ims.app.ui.components.*
import com.ims.app.ui.theme.*
import com.ims.app.viewmodel.HRViewModel

@Composable
fun PayrollListScreen(
    userName: String,
    hrViewModel: HRViewModel,
    onBack: () -> Unit,
    onCustomForm: () -> Unit
) {
    val payrollEntries by hrViewModel.allPayroll.collectAsState(initial = emptyList())
    var filterExpanded by remember { mutableStateOf(false) }
    var filterStatus by remember { mutableStateOf("All") }

    val filteredEntries = if (filterStatus == "All") payrollEntries
    else payrollEntries.filter { it.status == filterStatus }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Hello, $userName!", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            OutlinedButton(onClick = onBack) { Text("Back") }
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(title = "HUMAN RESOURCES")
            Spacer(modifier = Modifier.height(8.dp))
            SubSectionHeader(title = "PAYROLL : List")
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Box {
                    OutlinedButton(onClick = { filterExpanded = true }) { Text("Filter▼") }
                    DropdownMenu(expanded = filterExpanded, onDismissRequest = { filterExpanded = false }) {
                        listOf("All", "Approved", "Not Approved", "Rejected").forEach { s ->
                            DropdownMenuItem(text = { Text(s) }, onClick = { filterStatus = s; filterExpanded = false })
                        }
                    }
                }
                OutlinedButton(onClick = onCustomForm, shape = RoundedCornerShape(8.dp)) {
                    Text("Build custom form", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFE0E0E0)).padding(8.dp)) {
                Text("Name", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1.2f))
                Text("Salary", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f))
                Text("Lvl1", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(0.6f))
                Text("Lvl2", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(0.6f))
                Text("Status", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f))
                Text("", modifier = Modifier.weight(0.5f))
            }

            filteredEntries.forEach { entry ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(entry.employeeName, fontSize = 12.sp, modifier = Modifier.weight(1.2f))
                    Text("${entry.salary.toLong()}", fontSize = 12.sp, modifier = Modifier.weight(1f))

                    Row(modifier = Modifier.weight(0.6f)) {
                        if (entry.approvedLevel1) {
                            Text("✅", fontSize = 14.sp)
                        } else {
                            Text("✅", fontSize = 14.sp, modifier = Modifier.clickable { hrViewModel.approvePayrollLevel1(entry) })
                            Text("❌", fontSize = 14.sp, modifier = Modifier.clickable { hrViewModel.rejectPayroll(entry) })
                        }
                    }

                    Row(modifier = Modifier.weight(0.6f)) {
                        if (entry.approvedLevel2) {
                            Text("✅", fontSize = 14.sp)
                        } else {
                            Text("✅", fontSize = 14.sp, modifier = Modifier.clickable { hrViewModel.approvePayrollLevel2(entry) })
                            Text("❌", fontSize = 14.sp, modifier = Modifier.clickable { hrViewModel.rejectPayroll(entry) })
                        }
                    }

                    Text(entry.status, fontSize = 11.sp, modifier = Modifier.weight(1f),
                        color = when(entry.status) { "Approved" -> IMSGreen; "Rejected" -> IMSRed; else -> TextSecondary })

                    IconButton(onClick = { }, modifier = Modifier.weight(0.5f).size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Remove", tint = IMSRed, modifier = Modifier.size(16.dp))
                    }
                }
                HorizontalDivider()
            }

            if (filteredEntries.isEmpty()) {
                Text("No payroll entries", color = TextSecondary, modifier = Modifier.padding(16.dp))
            }
        }
    }
}
