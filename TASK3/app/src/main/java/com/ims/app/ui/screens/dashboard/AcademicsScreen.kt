package com.ims.app.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ims.app.data.model.NewsItem
import com.ims.app.ui.components.*

/**
 * Academics page showing Attendance, Time Table, Subjects, Batches, etc.
 */
@Composable
fun AcademicsScreen(
    userName: String,
    userRole: String,
    newsItems: List<NewsItem>,
    onBack: () -> Unit,
    onNavigateToAttendance: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Header with Back button
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("ACADEMICS PAGE", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            OutlinedButton(onClick = onBack) { Text("Back") }
        }

        IMSTopBar(userName = userName, userRole = userRole)

        Column(modifier = Modifier.padding(16.dp)) {
            IMSSearchBar(query = searchQuery, onQueryChange = { searchQuery = it })

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickActionChip(text = "Student ID card", modifier = Modifier.weight(1f))
                QuickActionChip(text = "Grading system", modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Module cards in grid
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModuleCard(title = "Attendance", emoji = "✅", modifier = Modifier.weight(1f).height(70.dp), onClick = onNavigateToAttendance)
                ModuleCard(title = "Time Table", emoji = "📅", modifier = Modifier.weight(1f).height(70.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModuleCard(title = "Subjects", emoji = "📚", modifier = Modifier.weight(1f).height(70.dp))
                ModuleCard(title = "Batches", emoji = "🎓", modifier = Modifier.weight(1f).height(70.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModuleCard(title = "Batch Transfer", emoji = "🔄", modifier = Modifier.weight(1f).height(70.dp))
                ModuleCard(title = "Student Categories", emoji = "👥", modifier = Modifier.weight(1f).height(70.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            ModuleCard(title = "Alert", emoji = "🔔", modifier = Modifier.fillMaxWidth(0.5f).height(70.dp))

            Spacer(modifier = Modifier.height(16.dp))

            NewsSection(newsItems = newsItems)
        }
    }
}
