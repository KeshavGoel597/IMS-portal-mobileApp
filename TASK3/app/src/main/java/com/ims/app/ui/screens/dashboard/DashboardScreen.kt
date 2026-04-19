package com.ims.app.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ims.app.data.model.NewsItem
import com.ims.app.ui.components.*

/**
 * Main dashboard screen matching the wireframe home page.
 * Shows top bar, search, quick actions, Academics/Miscellaneous cards, and latest news.
 */
@Composable
fun DashboardScreen(
    userName: String,
    userRole: String,
    newsItems: List<NewsItem>,
    onNavigateToAcademics: () -> Unit,
    onNavigateToMiscellaneous: () -> Unit,
    onSearch: (String) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Top bar with greeting and settings
        IMSTopBar(userName = userName, userRole = userRole)

        Column(modifier = Modifier.padding(16.dp)) {
            // Search bar
            IMSSearchBar(query = searchQuery, onQueryChange = { searchQuery = it; onSearch(it) })

            Spacer(modifier = Modifier.height(12.dp))

            // Quick action chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionChip(text = "Student ID card", modifier = Modifier.weight(1f))
                QuickActionChip(text = "Grading system", modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main module cards
            ModuleCard(
                title = "Academics",
                modifier = Modifier.fillMaxWidth().height(80.dp),
                onClick = onNavigateToAcademics
            )

            Spacer(modifier = Modifier.height(12.dp))

            ModuleCard(
                title = "Miscellaneous",
                modifier = Modifier.fillMaxWidth().height(80.dp),
                onClick = onNavigateToMiscellaneous
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Latest news section
            NewsSection(newsItems = newsItems)
        }
    }
}
