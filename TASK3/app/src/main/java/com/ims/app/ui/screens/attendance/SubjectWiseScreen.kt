package com.ims.app.ui.screens.attendance

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ims.app.ui.components.*
import com.ims.app.ui.theme.IMSPurple

@Composable
fun SubjectWiseScreen(
    userName: String,
    userRole: String = "Student",
    subject: String,
    onBack: () -> Unit,
    onDayWise: () -> Unit,
    onMonthWise: () -> Unit,
    onChooseStudent: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Hello, $userName!", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            OutlinedButton(onClick = onBack) { Text("Back") }
        }
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(title = "ATTENDANCE")
            Spacer(modifier = Modifier.height(8.dp))
            SubSectionHeader(title = "Subject-wise")
            Spacer(modifier = Modifier.height(8.dp))
            SubSectionHeader(title = subject)
            Spacer(modifier = Modifier.height(24.dp))

            ModuleCard(title = "Day - Wise", modifier = Modifier.fillMaxWidth().height(70.dp), onClick = onDayWise)
            Spacer(modifier = Modifier.height(16.dp))
            ModuleCard(title = "Month - Wise", modifier = Modifier.fillMaxWidth().height(70.dp), onClick = onMonthWise)
            // Only show Choose Student for Admin and Faculty
            if (userRole == "Admin" || userRole == "Faculty") {
                Spacer(modifier = Modifier.height(16.dp))
                ModuleCard(title = "Choose Student", modifier = Modifier.fillMaxWidth().height(70.dp), onClick = onChooseStudent)
            }
        }
    }
}
