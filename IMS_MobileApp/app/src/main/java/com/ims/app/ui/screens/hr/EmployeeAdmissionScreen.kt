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
 * Employee Admission screen.
 * Renders dynamic custom form fields from the database alongside default fields.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeAdmissionScreen(
    userName: String,
    hrViewModel: HRViewModel,
    onBack: () -> Unit,
    onCustomForm: () -> Unit
) {
    val customFields by hrViewModel.getCustomFormFields("employee_admission").collectAsState(initial = emptyList())
    val status by hrViewModel.operationStatus.collectAsState()

    // Dynamic field values: map of fieldName -> value
    val fieldValues = remember { mutableStateMapOf<String, String>() }

    // Default fields
    var name by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("") }
    var roleExpanded by remember { mutableStateOf(false) }
    val roles = listOf("Faculty", "HOD", "Staff", "Admin")

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
    ) {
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
            SubSectionHeader(title = "Employee Admission")
            Spacer(modifier = Modifier.height(16.dp))

            // Default Name field
            Text("Name:", fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                placeholder = { Text("E.g. - John Doe") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Default Role field
            Text("Role:", fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(4.dp))
            ExposedDropdownMenuBox(expanded = roleExpanded, onExpandedChange = { roleExpanded = it }) {
                OutlinedTextField(
                    value = selectedRole, onValueChange = {}, readOnly = true,
                    placeholder = { Text("E.g. - Student") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(), shape = RoundedCornerShape(8.dp)
                )
                ExposedDropdownMenu(expanded = roleExpanded, onDismissRequest = { roleExpanded = false }) {
                    roles.forEach { role ->
                        DropdownMenuItem(text = { Text(role) }, onClick = { selectedRole = role; roleExpanded = false })
                    }
                }
            }

            // Dynamic custom form fields rendered from DB
            customFields.filter { it.fieldName != "Name" && it.fieldName != "Role" }.forEach { field ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "${field.fieldName}:${if (field.isCompulsory) " *" else ""}",
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))

                when (field.fieldType) {
                    "Dropdown" -> {
                        var expanded by remember { mutableStateOf(false) }
                        val value = fieldValues[field.fieldName] ?: ""
                        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                            OutlinedTextField(
                                value = value, onValueChange = {}, readOnly = true,
                                placeholder = { Text("Select ${field.fieldName}") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                modifier = Modifier.fillMaxWidth().menuAnchor(), shape = RoundedCornerShape(8.dp)
                            )
                            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                listOf("Option 1", "Option 2", "Option 3").forEach { opt ->
                                    DropdownMenuItem(text = { Text(opt) }, onClick = { fieldValues[field.fieldName] = opt; expanded = false })
                                }
                            }
                        }
                    }
                    else -> {
                        OutlinedTextField(
                            value = fieldValues[field.fieldName] ?: "",
                            onValueChange = { fieldValues[field.fieldName] = it },
                            placeholder = { Text("Enter ${field.fieldName}") },
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), singleLine = true
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val empId = "EMP${(100..999).random()}"
                    hrViewModel.addEmployee(name, selectedRole, empId)
                    name = ""; selectedRole = ""; fieldValues.clear()
                },
                colors = ButtonDefaults.buttonColors(containerColor = IMSOrange),
                shape = RoundedCornerShape(8.dp),
                enabled = name.isNotBlank() && selectedRole.isNotBlank(),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("SUBMIT", fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(onClick = onCustomForm, modifier = Modifier.align(Alignment.Start), shape = RoundedCornerShape(8.dp)) {
                Text("Build custom form", fontSize = 12.sp)
            }

            if (status != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(status!!, color = IMSGreen, fontSize = 14.sp)
                LaunchedEffect(status) { kotlinx.coroutines.delay(2000); hrViewModel.clearStatus() }
            }
        }
    }
}
