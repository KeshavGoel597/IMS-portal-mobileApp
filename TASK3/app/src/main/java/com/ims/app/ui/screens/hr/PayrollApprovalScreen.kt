package com.ims.app.ui.screens.hr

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
import com.ims.app.data.model.PayrollEntry
import com.ims.app.ui.components.*
import com.ims.app.ui.theme.*
import com.ims.app.viewmodel.HRViewModel

/**
 * Payroll Approval screen with two-level approval checkmarks.
 * Each level can approve independently; both must approve for final approval.
 */
@Composable
fun PayrollApprovalScreen(
    userName: String,
    hrViewModel: HRViewModel,
    onBack: () -> Unit
) {
    val payrollEntries by hrViewModel.allPayroll.collectAsState(initial = emptyList())
    val status by hrViewModel.operationStatus.collectAsState()
    var filterExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Hello, $userName!", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            OutlinedButton(onClick = onBack) { Text("Back") }
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(title = "HUMAN RESOURCES")
            Spacer(modifier = Modifier.height(8.dp))
            SubSectionHeader(title = "PAYROLL : Approval")
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(onClick = { filterExpanded = !filterExpanded }) { Text("Filter▼") }

            Spacer(modifier = Modifier.height(12.dp))

            // Table header
            Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFE0E0E0)).padding(8.dp)) {
                Text("Name", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1.2f))
                Text("Salary", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Text("Approve", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(0.8f))
                Text("Reject", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(0.6f))
                Text("Status", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(0.8f))
            }

            payrollEntries.forEach { entry ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(entry.employeeName, fontSize = 12.sp, modifier = Modifier.weight(1.2f))
                    Text("${entry.salary.toLong()}", fontSize = 12.sp, modifier = Modifier.weight(1f))

                    // Approve buttons (green checkmarks)
                    Row(modifier = Modifier.weight(0.8f), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (entry.approvedLevel1) "✅" else "☐",
                            fontSize = 16.sp,
                            modifier = Modifier.clickable {
                                if (!entry.approvedLevel1) hrViewModel.approvePayrollLevel1(entry)
                            }
                        )
                        Text(
                            text = if (entry.approvedLevel2) "✅" else "☐",
                            fontSize = 16.sp,
                            modifier = Modifier.clickable {
                                if (!entry.approvedLevel2) hrViewModel.approvePayrollLevel2(entry)
                            }
                        )
                    }

                    // Reject
                    Text(
                        text = "❌",
                        fontSize = 16.sp,
                        modifier = Modifier.weight(0.6f).clickable { hrViewModel.rejectPayroll(entry) }
                    )

                    Text(
                        entry.status, fontSize = 11.sp, modifier = Modifier.weight(0.8f),
                        color = when (entry.status) {
                            "Approved" -> IMSGreen
                            "Rejected" -> IMSRed
                            else -> TextSecondary
                        }
                    )
                }
                HorizontalDivider()
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(containerColor = IMSOrange),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("SUBMIT", fontWeight = FontWeight.Bold, color = Color.White)
            }

            if (status != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(status!!, color = IMSGreen, fontSize = 14.sp)
                LaunchedEffect(status) {
                    kotlinx.coroutines.delay(2000)
                    hrViewModel.clearStatus()
                }
            }

            // Success message matching wireframe
            if (payrollEntries.any { it.status == "Approved" }) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Payroll Submitted successfully !!", color = IMSGreen, fontSize = 14.sp)
            }
        }
    }
}
