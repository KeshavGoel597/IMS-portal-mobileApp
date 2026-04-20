package com.ims.app.ui.screens.dashboard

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
import com.ims.app.data.model.NewsItem
import com.ims.app.ui.components.*
import com.ims.app.ui.theme.IMSPurple

/**
 * Miscellaneous page showing Admission form, Human resources, Graduation Facilities, Alert.
 * Also has a "General remarks" variant per wireframe.
 */
@Composable
fun MiscellaneousScreen(
    userName: String,
    userRole: String,
    newsItems: List<NewsItem>,
    onBack: () -> Unit,
    onNavigateToHR: () -> Unit,
    onNavigateToGeneralRemarks: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("MISCELLANEOUS PAGE", fontWeight = FontWeight.Bold, fontSize = 18.sp)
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

            // Module cards
            if (userRole == "Admin" || userRole == "Faculty") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ModuleCard(title = "Admission form", emoji = "📝", modifier = Modifier.weight(1f).height(70.dp))
                    ModuleCard(title = "Human resources", emoji = "👤", modifier = Modifier.weight(1f).height(70.dp), onClick = onNavigateToHR)
                }
            } else {
                ModuleCard(title = "Admission form", emoji = "📝", modifier = Modifier.fillMaxWidth().height(70.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModuleCard(title = "Graduation Facilities", emoji = "🎓", modifier = Modifier.weight(1f).height(70.dp))
                ModuleCard(title = "Alert", emoji = "🔔", modifier = Modifier.weight(1f).height(70.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // General remarks section
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                color = androidx.compose.ui.graphics.Color(0xFFEEEEEE),
                onClick = onNavigateToGeneralRemarks
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("General remarks", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Write random remarks here and show to the masses",
                        color = com.ims.app.ui.theme.TextSecondary, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            NewsSection(newsItems = newsItems)
        }
    }
}
