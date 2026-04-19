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

/**
 * Payroll home screen with navigation to Payroll list, Payroll Form, Payroll Approvals.
 */
@Composable
fun PayrollScreen(
    userName: String,
    onBack: () -> Unit,
    onPayrollList: () -> Unit,
    onPayrollForm: () -> Unit,
    onPayrollApproval: () -> Unit,
    onGeneralRemarks: () -> Unit = {}
) {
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
            SubSectionHeader(title = "PAYROLL")
            Spacer(modifier = Modifier.height(16.dp))

            ModuleCard(title = "Payroll list", modifier = Modifier.fillMaxWidth().height(60.dp), onClick = onPayrollList)
            Spacer(modifier = Modifier.height(12.dp))
            ModuleCard(title = "Payroll Form", modifier = Modifier.fillMaxWidth().height(60.dp), onClick = onPayrollForm)
            Spacer(modifier = Modifier.height(12.dp))
            ModuleCard(title = "Payroll Approvals", modifier = Modifier.fillMaxWidth().height(60.dp), onClick = onPayrollApproval)

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFEEEEEE),
                onClick = onGeneralRemarks
            ) {
                Text("GENERAL REMARKS", fontWeight = FontWeight.Bold, fontSize = 16.sp,
                    modifier = Modifier.padding(16.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
    }
}
