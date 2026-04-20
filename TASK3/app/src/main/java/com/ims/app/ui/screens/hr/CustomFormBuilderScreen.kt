package com.ims.app.ui.screens.hr

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ims.app.data.model.CustomFormField
import com.ims.app.ui.components.*
import com.ims.app.ui.theme.*
import com.ims.app.viewmodel.HRViewModel

/**
 * Custom Form Builder screen matching wireframe.
 * Shows a table with Field, Compulsory toggle, Field type, Remove columns.
 * Used for both employee_admission and payroll forms.
 */
@Composable
fun CustomFormBuilderScreen(
    userName: String,
    formType: String,
    hrViewModel: HRViewModel,
    onBack: () -> Unit
) {
    val fields by hrViewModel.getCustomFormFields(formType).collectAsState(initial = emptyList())

    // Local state for new fields being added
    var newFieldName by remember { mutableStateOf("") }
    var newFieldType by remember { mutableStateOf("String") }
    var newIsCompulsory by remember { mutableStateOf(false) }
    var filterExpanded by remember { mutableStateOf(false) }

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
            SubSectionHeader(title = "Custom form")
            Spacer(modifier = Modifier.height(12.dp))

            // Filter dropdown
            Box {
                OutlinedButton(onClick = { filterExpanded = !filterExpanded }) {
                    Text("Filter▼")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Table header
            Row(
                modifier = Modifier.fillMaxWidth().background(Color(0xFFE0E0E0)).padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Field", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1.5f))
                Text("Compulsory", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Text("Field type", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Text("Remove", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(0.7f))
            }

            // Existing fields
            fields.forEach { field ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Editable field name
                    OutlinedTextField(
                        value = field.fieldName,
                        onValueChange = { newName ->
                            hrViewModel.updateCustomFormField(field.copy(fieldName = newName))
                        },
                        modifier = Modifier.weight(1.5f).height(40.dp),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.labelSmall
                    )
                    // Toggleable compulsory switch
                    Box(modifier = Modifier.weight(1f)) {
                        Switch(
                            checked = field.isCompulsory,
                            onCheckedChange = { checked ->
                                hrViewModel.updateCustomFormField(field.copy(isCompulsory = checked))
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = IMSOrange, uncheckedThumbColor = IMSYellow),
                            modifier = Modifier.height(24.dp)
                        )
                    }
                    // Field type dropdown
                    var typeExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        TextButton(onClick = { typeExpanded = true }) {
                            Text(field.fieldType, fontSize = 13.sp)
                        }
                        DropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                            listOf("String", "Integer", "Dropdown").forEach { t ->
                                DropdownMenuItem(text = { Text(t) }, onClick = {
                                    hrViewModel.updateCustomFormField(field.copy(fieldType = t))
                                    typeExpanded = false
                                })
                            }
                        }
                    }
                    IconButton(
                        onClick = { hrViewModel.deleteCustomFormField(field) },
                        modifier = Modifier.weight(0.7f).size(24.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Remove", tint = IMSRed, modifier = Modifier.size(18.dp))
                    }
                }
                HorizontalDivider()
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Add new field button
            IconButton(
                onClick = {
                    val order = fields.size + 1
                    hrViewModel.addCustomFormField(formType, "New Field", "String", false, order)
                },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(48.dp)
                    .background(Color(0xFFE0E0E0), CircleShape)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add field")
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
        }
    }
}
