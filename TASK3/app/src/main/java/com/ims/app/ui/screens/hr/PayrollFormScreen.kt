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
 * Payroll Form screen. Renders dynamic custom form fields from the database
 * alongside default fields (Name, Role, Salary).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayrollFormScreen(
    userName: String,
    hrViewModel: HRViewModel,
    onBack: () -> Unit,
    onCustomForm: () -> Unit
) {
    val customFields by hrViewModel.getCustomFormFields("payroll").collectAsState(initial = emptyList())
    var name by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("") }
    var salary by remember { mutableStateOf("") }
    var roleExpanded by remember { mutableStateOf(false) }
    val roles = listOf("Faculty", "HOD", "Staff", "Admin")
    val status by hrViewModel.operationStatus.collectAsState()
    val fieldValues = remember { mutableStateMapOf<String, String>() }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Hello, $userName!", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            OutlinedButton(onClick = onBack) { Text("Back") }
        }
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(title = "HUMAN RESOURCES")
            Spacer(modifier = Modifier.height(8.dp))
            SubSectionHeader(title = "PAYROLL")
            Spacer(modifier = Modifier.height(16.dp))

            Text("Name:", fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(value = name, onValueChange = { name = it }, placeholder = { Text("E.g. - John Doe") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), singleLine = true)
            Spacer(modifier = Modifier.height(16.dp))

            Text("Role:", fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(4.dp))
            ExposedDropdownMenuBox(expanded = roleExpanded, onExpandedChange = { roleExpanded = it }) {
                OutlinedTextField(value = selectedRole, onValueChange = {}, readOnly = true, placeholder = { Text("E.g. - Student") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleExpanded) }, modifier = Modifier.fillMaxWidth().menuAnchor(), shape = RoundedCornerShape(8.dp))
                ExposedDropdownMenu(expanded = roleExpanded, onDismissRequest = { roleExpanded = false }) {
                    roles.forEach { role -> DropdownMenuItem(text = { Text(role) }, onClick = { selectedRole = role; roleExpanded = false }) }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            Text("Salary:", fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(value = salary, onValueChange = { salary = it }, placeholder = { Text("E.g. - 100000") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), singleLine = true)

            // Dynamic custom form fields from DB
            customFields.filter { it.fieldName != "Name" && it.fieldName != "Role" }.forEach { field ->
                Spacer(modifier = Modifier.height(12.dp))
                Text("${field.fieldName}:${if (field.isCompulsory) " *" else ""}", fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(4.dp))
                when (field.fieldType) {
                    "Dropdown" -> {
                        var exp by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded = exp, onExpandedChange = { exp = it }) {
                            OutlinedTextField(value = fieldValues[field.fieldName] ?: "", onValueChange = {}, readOnly = true, placeholder = { Text("Select") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = exp) }, modifier = Modifier.fillMaxWidth().menuAnchor(), shape = RoundedCornerShape(8.dp))
                            ExposedDropdownMenu(expanded = exp, onDismissRequest = { exp = false }) {
                                listOf("Option 1", "Option 2", "Option 3").forEach { o -> DropdownMenuItem(text = { Text(o) }, onClick = { fieldValues[field.fieldName] = o; exp = false }) }
                            }
                        }
                    }
                    else -> OutlinedTextField(value = fieldValues[field.fieldName] ?: "", onValueChange = { fieldValues[field.fieldName] = it }, placeholder = { Text("Enter ${field.fieldName}") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), singleLine = true)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = {
                hrViewModel.addPayrollEntry(name, "EMP${(100..999).random()}", salary.toDoubleOrNull() ?: 0.0, "April 2026")
                name = ""; selectedRole = ""; salary = ""; fieldValues.clear()
            }, colors = ButtonDefaults.buttonColors(containerColor = IMSOrange), shape = RoundedCornerShape(8.dp), enabled = name.isNotBlank() && salary.isNotBlank(), modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("SUBMIT", fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(onClick = onCustomForm, modifier = Modifier.align(Alignment.Start), shape = RoundedCornerShape(8.dp)) { Text("Build custom form", fontSize = 12.sp) }
            if (status != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(status!!, color = IMSGreen, fontSize = 14.sp)
                LaunchedEffect(status) { kotlinx.coroutines.delay(2000); hrViewModel.clearStatus() }
            }
        }
    }
}
