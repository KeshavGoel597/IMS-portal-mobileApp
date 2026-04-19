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

@Composable
fun LeaveDetailScreen(
    userName: String,
    leaveId: Long,
    hrViewModel: HRViewModel,
    onBack: () -> Unit
) {
    var leaveRequest by remember { mutableStateOf<LeaveRequest?>(null) }
    var replyRemark by remember { mutableStateOf("") }
    val status by hrViewModel.operationStatus.collectAsState()

    LaunchedEffect(leaveId) {
        val app = (hrViewModel as androidx.lifecycle.AndroidViewModel).getApplication<android.app.Application>()
        val db = com.ims.app.data.db.AppDatabase.getDatabase(app)
        leaveRequest = db.leaveDao().getById(leaveId)
        replyRemark = leaveRequest?.replyRemarkByAdmin ?: ""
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
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEEEEEE)) { Text(req.employeeName, modifier = Modifier.padding(12.dp)) }
                    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEEEEEE)) { Text(req.fromDate, modifier = Modifier.padding(12.dp)) }
                }
                Spacer(modifier = Modifier.height(20.dp))
                OutlinedTextField(value = req.remarkByApplier, onValueChange = {}, readOnly = true, label = { Text("REMARK BY APPLIER") }, modifier = Modifier.fillMaxWidth().height(120.dp), shape = RoundedCornerShape(8.dp))
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = replyRemark, onValueChange = { replyRemark = it }, label = { Text("REPLY REMARK BY ADMIN") }, modifier = Modifier.fillMaxWidth().height(120.dp), shape = RoundedCornerShape(8.dp))
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = { hrViewModel.approveLeaveLevel1(req, replyRemark) }, colors = ButtonDefaults.buttonColors(containerColor = IMSOrange), shape = RoundedCornerShape(8.dp), modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("SUBMIT", fontWeight = FontWeight.Bold, color = Color.White) }
                if (status != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(status!!, color = IMSGreen, fontSize = 14.sp)
                }
            } else {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally).padding(32.dp))
            }
        }
    }
}
