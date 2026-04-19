package com.ims.app.ui.screens.hr

import androidx.compose.foundation.background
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
import com.ims.app.ui.components.*
import com.ims.app.ui.theme.*
import com.ims.app.viewmodel.HRViewModel

@Composable
fun AdvancedSearchScreen(
    userName: String,
    hrViewModel: HRViewModel,
    onBack: () -> Unit
) {
    val searchQuery by hrViewModel.searchQuery.collectAsState()
    val employees by hrViewModel.searchResults.collectAsState(initial = emptyList())
    var filterExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Hello, $userName!", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            OutlinedButton(onClick = onBack) { Text("Back") }
        }
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(title = "HUMAN RESOURCES")
            Spacer(modifier = Modifier.height(8.dp))
            SubSectionHeader(title = "Advanced Employee Search")
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(onClick = { filterExpanded = !filterExpanded }) { Text("Filter▼") }
            Spacer(modifier = Modifier.height(8.dp))
            IMSSearchBar(query = searchQuery, onQueryChange = { hrViewModel.updateSearchQuery(it) }, placeholder = "Search employees...")
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFE0E0E0)).padding(8.dp)) {
                Text("Name", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1.2f))
                Text("Role", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(0.8f))
                Text("ID", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Text("Remove", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(0.6f))
            }

            employees.forEach { emp ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(emp.name, fontSize = 12.sp, modifier = Modifier.weight(1.2f))
                    Text(emp.role, fontSize = 12.sp, modifier = Modifier.weight(0.8f))
                    Text(emp.employeeId, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = { hrViewModel.deleteEmployee(emp.id) }, modifier = Modifier.weight(0.6f).size(24.dp)) {
                        Icon(Icons.Default.Close, "Remove", tint = IMSRed, modifier = Modifier.size(16.dp))
                    }
                }
                HorizontalDivider()
            }

            Spacer(modifier = Modifier.height(16.dp))
            IconButton(onClick = { hrViewModel.addEmployee("New Employee", "Staff", "EMP${(100..999).random()}") }, modifier = Modifier.align(Alignment.CenterHorizontally).size(48.dp).background(Color(0xFFE0E0E0), CircleShape)) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = IMSOrange), shape = RoundedCornerShape(8.dp), modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("SUBMIT", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
