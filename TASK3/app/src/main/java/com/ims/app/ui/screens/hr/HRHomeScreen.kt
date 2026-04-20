package com.ims.app.ui.screens.hr

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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

/**
 * HR Home screen matching wireframe: Employee Admission, Payroll Management,
 * Batches, Batch Transfer, Leave Management, Advanced Employee Search, General Remarks.
 */
@Composable
fun HRHomeScreen(
    userName: String,
    onBack: () -> Unit,
    onEmployeeAdmission: () -> Unit,
    onPayroll: () -> Unit,
    onLeaveManagement: () -> Unit,
    onAdvancedSearch: () -> Unit,
    onGeneralRemarks: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Header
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

            Spacer(modifier = Modifier.height(16.dp))

            // Module cards in grid
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModuleCard(title = "Employee\nAdmission", modifier = Modifier.weight(1f).heightIn(min = 70.dp), onClick = onEmployeeAdmission)
                ModuleCard(title = "Payroll\nManagement", modifier = Modifier.weight(1f).heightIn(min = 70.dp), onClick = onPayroll)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModuleCard(title = "Batches", modifier = Modifier.weight(1f).heightIn(min = 70.dp))
                ModuleCard(title = "Batch Transfer", modifier = Modifier.weight(1f).heightIn(min = 70.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModuleCard(title = "Leave\nmanagement", modifier = Modifier.weight(1f).heightIn(min = 80.dp), onClick = onLeaveManagement)
                ModuleCard(title = "Advanced\nEmployee", modifier = Modifier.weight(1f).heightIn(min = 80.dp), onClick = onAdvancedSearch)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // General Remarks
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                color = Color(0xFFEEEEEE),
                onClick = onGeneralRemarks
            ) {
                Text(
                    "GENERAL REMARKS",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(16.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}
