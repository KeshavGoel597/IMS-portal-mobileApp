package com.ims.app.ui.screens.hr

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
import com.ims.app.data.model.LeaveRequest
import com.ims.app.ui.components.*
import com.ims.app.ui.theme.*
import com.ims.app.viewmodel.HRViewModel

/**
 * Leave detail screen showing remark by applier and TWO-LEVEL approval.
 * Level 1: Faculty approves first with remark.
 * Level 2: Admin approves after L1 is done, with remark.
 * Both levels needed for full approval.
 * Faculty can only do L1. Admin can only do L2 (after L1 is approved).
 */
@Composable
fun LeaveDetailScreen(
    userName: String,
    userRole: String = "Admin",
    leaveId: Long,
    hrViewModel: HRViewModel,
    onBack: () -> Unit
) {
    var leaveRequest by remember { mutableStateOf<LeaveRequest?>(null) }
    var replyRemarkL1 by remember { mutableStateOf("") }
    var replyRemarkL2 by remember { mutableStateOf("") }
    val status by hrViewModel.operationStatus.collectAsState()

    LaunchedEffect(leaveId) {
        val app = (hrViewModel as androidx.lifecycle.AndroidViewModel).getApplication<android.app.Application>()
        val db = com.ims.app.data.db.AppDatabase.getDatabase(app)
        leaveRequest = db.leaveDao().getById(leaveId)
        replyRemarkL1 = leaveRequest?.replyRemarkByAdmin ?: ""
    }

    // Re-fetch when status changes (after approve/reject)
    LaunchedEffect(status) {
        if (status != null) {
            val app = (hrViewModel as androidx.lifecycle.AndroidViewModel).getApplication<android.app.Application>()
            val db = com.ims.app.data.db.AppDatabase.getDatabase(app)
            leaveRequest = db.leaveDao().getById(leaveId)
        }
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Hello, $userName!", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            OutlinedButton(onClick = onBack) { Text("Back") }
        }
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(title = "HUMAN RESOURCES")
            Spacer(modifier = Modifier.height(8.dp))
            SubSectionHeader(title = "Leave Management System")
            Spacer(modifier = Modifier.height(16.dp))

            if (leaveRequest != null) {
                val req = leaveRequest!!

                // Name and date display
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEEEEEE)) { Text(req.employeeName, modifier = Modifier.padding(12.dp)) }
                    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEEEEEE)) { Text("${req.fromDate} → ${req.toDate}", modifier = Modifier.padding(12.dp), fontSize = 13.sp) }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Remark by applier (read-only)
                OutlinedTextField(value = req.remarkByApplier, onValueChange = {}, readOnly = true, label = { Text("REMARK BY APPLIER") }, modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp), shape = RoundedCornerShape(8.dp))

                Spacer(modifier = Modifier.height(16.dp))

                // === LEVEL 1 APPROVAL (Faculty) ===
                Text("LEVEL 1 APPROVAL", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (req.solvedLevel1) IMSGreen else IMSOrange)
                Spacer(modifier = Modifier.height(4.dp))
                if (req.solvedLevel1) {
                    Text("✅ Approved by Authority Level 1", color = IMSGreen, fontSize = 13.sp)
                    OutlinedTextField(value = req.replyRemarkByAdmin, onValueChange = {}, readOnly = true, label = { Text("REMARK BY AUTHORITY L1") }, modifier = Modifier.fillMaxWidth().heightIn(min = 70.dp), shape = RoundedCornerShape(8.dp))
                } else if (userRole == "Faculty") {
                    // Only Faculty can approve L1
                    OutlinedTextField(value = replyRemarkL1, onValueChange = { replyRemarkL1 = it }, label = { Text("REPLY REMARK BY AUTHORITY L1") }, modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp), shape = RoundedCornerShape(8.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.align(Alignment.CenterHorizontally)) {
                        Button(onClick = { hrViewModel.approveLeaveLevel1(req, replyRemarkL1) }, colors = ButtonDefaults.buttonColors(containerColor = IMSGreen), shape = RoundedCornerShape(8.dp)) { Text("Approve L1", color = Color.White) }
                        Button(onClick = { hrViewModel.rejectLeave(req, replyRemarkL1) }, colors = ButtonDefaults.buttonColors(containerColor = IMSRed), shape = RoundedCornerShape(8.dp)) { Text("Reject", color = Color.White) }
                    }
                } else {
                    // Admin or Student viewing - L1 not yet approved
                    Text("⏳ Awaiting Faculty (Level 1) approval", color = TextSecondary, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // === LEVEL 2 APPROVAL (Admin) ===
                Text("LEVEL 2 APPROVAL", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (req.solvedLevel2) IMSGreen else if (req.solvedLevel1) IMSOrange else TextSecondary)
                Spacer(modifier = Modifier.height(4.dp))
                if (!req.solvedLevel1) {
                    Text("⏳ Awaiting Level 1 approval first", color = TextSecondary, fontSize = 13.sp)
                } else if (req.solvedLevel2) {
                    Text("✅ Approved by Authority Level 2", color = IMSGreen, fontSize = 13.sp)
                } else if (userRole == "Admin") {
                    // Only Admin can approve L2, and only after L1 is approved
                    OutlinedTextField(value = replyRemarkL2, onValueChange = { replyRemarkL2 = it }, label = { Text("REPLY REMARK BY AUTHORITY L2") }, modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp), shape = RoundedCornerShape(8.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.align(Alignment.CenterHorizontally)) {
                        Button(onClick = { hrViewModel.approveLeaveLevel2(req) }, colors = ButtonDefaults.buttonColors(containerColor = IMSGreen), shape = RoundedCornerShape(8.dp)) { Text("Approve L2", color = Color.White) }
                        Button(onClick = { hrViewModel.rejectLeave(req, replyRemarkL2) }, colors = ButtonDefaults.buttonColors(containerColor = IMSRed), shape = RoundedCornerShape(8.dp)) { Text("Reject", color = Color.White) }
                    }
                } else {
                    // Faculty or Student viewing - L2 awaiting admin
                    Text("⏳ Awaiting Admin (Level 2) approval", color = TextSecondary, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Overall status
                Surface(shape = RoundedCornerShape(8.dp), color = when(req.status) { "Approved" -> IMSGreenLight; "Rejected" -> Color(0xFFFFCDD2); else -> Color(0xFFFFF9C4) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Status: ${req.status}", fontWeight = FontWeight.Bold, modifier = Modifier.padding(12.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }

                if (status != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(status!!, color = IMSGreen, fontSize = 14.sp)
                    LaunchedEffect(status) {
                        kotlinx.coroutines.delay(2000)
                        hrViewModel.clearStatus()
                    }
                }
            } else {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally).padding(32.dp))
            }
        }
    }
}
