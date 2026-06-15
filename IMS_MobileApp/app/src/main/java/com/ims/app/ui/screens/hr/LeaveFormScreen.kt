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
import com.ims.app.ui.components.*
import com.ims.app.ui.theme.*
import com.ims.app.viewmodel.HRViewModel

/**
 * Leave form screen for submitting new leave requests.
 * Fields: Name, Role, ID, From date, To date, Remark.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaveFormScreen(
    userName: String,
    hrViewModel: HRViewModel,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var empId by remember { mutableStateOf("") }
    var fromDate by remember { mutableStateOf("") }
    var toDate by remember { mutableStateOf("") }
    var remark by remember { mutableStateOf("") }
    val status by hrViewModel.operationStatus.collectAsState()
    var roleExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {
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
            SubSectionHeader(title = "Leave Management System : form")
            Spacer(modifier = Modifier.height(16.dp))

            Text("Name:", fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(value = name, onValueChange = { name = it },
                placeholder = { Text("E.g. - John Doe") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), singleLine = true)

            Spacer(modifier = Modifier.height(12.dp))

            Text("Role:", fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(4.dp))
            ExposedDropdownMenuBox(expanded = roleExpanded, onExpandedChange = { roleExpanded = it }) {
                OutlinedTextField(
                    value = role, onValueChange = {}, readOnly = true,
                    placeholder = { Text("E.g. Student") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(), shape = RoundedCornerShape(8.dp)
                )
                ExposedDropdownMenu(expanded = roleExpanded, onDismissRequest = { roleExpanded = false }) {
                    listOf("Student", "Faculty", "HOD", "Staff").forEach { r ->
                        DropdownMenuItem(text = { Text(r) }, onClick = { role = r; roleExpanded = false })
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text("ID :", fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(value = empId, onValueChange = { empId = it },
                placeholder = { Text("E.g. 2024101075") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), singleLine = true)

            Spacer(modifier = Modifier.height(12.dp))

            // Date fields
            Text("From:", fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(4.dp))
            Surface(shape = RoundedCornerShape(8.dp), color = IMSCyanLight, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Date : ", fontWeight = FontWeight.Medium)
                    OutlinedTextField(value = fromDate, onValueChange = { fromDate = it },
                        placeholder = { Text("dd/mm/yyyy") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        shape = RoundedCornerShape(8.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text("To :", fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(4.dp))
            Surface(shape = RoundedCornerShape(8.dp), color = IMSCyanLight, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Date : ", fontWeight = FontWeight.Medium)
                    OutlinedTextField(value = toDate, onValueChange = { toDate = it },
                        placeholder = { Text("dd/mm/yyyy") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        shape = RoundedCornerShape(8.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Remark
            OutlinedTextField(
                value = remark, onValueChange = { remark = it },
                placeholder = { Text("REPLY REMARK BY APPLIER") },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                shape = RoundedCornerShape(8.dp), maxLines = 4
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    hrViewModel.submitLeaveRequest(name, role, empId, fromDate, toDate, remark)
                    name = ""; role = ""; empId = ""; fromDate = ""; toDate = ""; remark = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = IMSOrange),
                shape = RoundedCornerShape(8.dp),
                enabled = name.isNotBlank() && fromDate.isNotBlank() && toDate.isNotBlank(),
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
        }
    }
}
