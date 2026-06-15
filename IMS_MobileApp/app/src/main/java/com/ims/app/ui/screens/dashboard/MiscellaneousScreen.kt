package com.ims.app.ui.screens.dashboard

import androidx.compose.foundation.clickable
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
import com.ims.app.data.model.NewsItem
import com.ims.app.ui.components.*
import com.ims.app.ui.theme.*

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
    onNavigateToGeneralRemarks: () -> Unit = {},
    onNavigateByRoute: (String) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredSearchItems = if (searchQuery.isBlank()) emptyList()
    else getSearchableItems(userRole).filter { it.label.contains(searchQuery, ignoreCase = true) }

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

            // Search results overlay
            if (filteredSearchItems.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    shadowElevation = 4.dp,
                    color = Color.White
                ) {
                    Column {
                        filteredSearchItems.forEach { item ->
                            Text(
                                text = item.label,
                                fontSize = 14.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        searchQuery = ""
                                        if (item.route != "stub") onNavigateByRoute(item.route)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                color = if (item.route == "stub") TextSecondary else TextPrimary
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickActionChip(text = "Student ID card", modifier = Modifier.weight(1f))
                QuickActionChip(text = "Grading system", modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Module cards - HR visible to all roles (students use it for leave)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModuleCard(title = "Admission form", emoji = "📝", modifier = Modifier.weight(1f).height(70.dp))
                ModuleCard(title = "Human resources", emoji = "👤", modifier = Modifier.weight(1f).height(70.dp), onClick = onNavigateToHR)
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
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFEEEEEE),
                onClick = onNavigateToGeneralRemarks
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("General remarks", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Write random remarks here and show to the masses",
                        color = TextSecondary, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            NewsSection(newsItems = newsItems)
        }
    }
}
