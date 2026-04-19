package com.ims.app.ui.screens.attendance

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ims.app.ui.components.*

@Composable
fun AttendanceHomeScreen(
    userName: String,
    onBack: () -> Unit,
    onSubjectSelected: (String) -> Unit
) {
    val subjects = listOf("MDL", "DASS", "IBC", "IHS", "Science-II", "IQIC")

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Hello, $userName!", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            OutlinedButton(onClick = onBack) { Text("Back") }
        }
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(title = "ATTENDANCE")
            Spacer(modifier = Modifier.height(8.dp))
            SubSectionHeader(title = "Choose subject")
            Spacer(modifier = Modifier.height(16.dp))

            // Subject grid (2 columns)
            for (i in subjects.indices step 2) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ModuleCard(title = subjects[i], modifier = Modifier.weight(1f).height(60.dp), onClick = { onSubjectSelected(subjects[i]) })
                    if (i + 1 < subjects.size) {
                        ModuleCard(title = subjects[i + 1], modifier = Modifier.weight(1f).height(60.dp), onClick = { onSubjectSelected(subjects[i + 1]) })
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
