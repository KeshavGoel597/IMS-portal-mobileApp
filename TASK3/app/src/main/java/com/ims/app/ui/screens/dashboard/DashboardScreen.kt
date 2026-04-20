package com.ims.app.ui.screens.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ims.app.data.model.NewsItem
import com.ims.app.ui.components.*
import com.ims.app.ui.theme.*

/**
 * Searchable navigation items — maps keywords to route identifiers
 * so the search bar provides instant navigation across the entire system.
 */
data class SearchableItem(val label: String, val route: String, val adminOnly: Boolean = false)

val SEARCHABLE_ITEMS = listOf(
    SearchableItem("Academics", "academics"),
    SearchableItem("Miscellaneous", "miscellaneous"),
    SearchableItem("Attendance", "attendance_home"),
    SearchableItem("Human Resources", "hr_home", adminOnly = true),
    SearchableItem("Employee Admission", "employee_admission", adminOnly = true),
    SearchableItem("Payroll Management", "payroll_home", adminOnly = true),
    SearchableItem("Payroll List", "payroll_list", adminOnly = true),
    SearchableItem("Payroll Form", "payroll_form", adminOnly = true),
    SearchableItem("Payroll Approval", "payroll_approval", adminOnly = true),
    SearchableItem("Leave Management", "leave_management"),
    SearchableItem("Leave Form", "leave_form"),
    SearchableItem("Advanced Employee Search", "advanced_search", adminOnly = true),
    SearchableItem("Time Table", "stub"),
    SearchableItem("Subjects", "stub"),
    SearchableItem("Batches", "stub"),
    SearchableItem("Batch Transfer", "stub"),
    SearchableItem("Student Categories", "stub"),
    SearchableItem("Graduation Facilities", "stub"),
    SearchableItem("Admission Form", "stub"),
    SearchableItem("Grading System", "stub"),
    SearchableItem("Student ID Card", "stub"),
    SearchableItem("Alert", "stub")
)

/** Get searchable items filtered by user role */
fun getSearchableItems(userRole: String): List<SearchableItem> {
    return if (userRole == "Student") {
        SEARCHABLE_ITEMS.filter { !it.adminOnly }
    } else {
        SEARCHABLE_ITEMS
    }
}

/**
 * Main dashboard screen matching the wireframe home page.
 * Shows top bar, search with instant navigation, quick actions,
 * Academics/Miscellaneous cards, and latest news.
 */
@Composable
fun DashboardScreen(
    userName: String,
    userRole: String,
    newsItems: List<NewsItem>,
    onNavigateToAcademics: () -> Unit,
    onNavigateToMiscellaneous: () -> Unit,
    onNavigateByRoute: (String) -> Unit = {},
    onSearch: (String) -> Unit = {},
    onLogout: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredSearchItems = if (searchQuery.isBlank()) emptyList()
    else getSearchableItems(userRole).filter { it.label.contains(searchQuery, ignoreCase = true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Logout button row
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onLogout) {
                Text("LOG OUT", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }
        }

        // Top bar with greeting and settings
        IMSTopBar(userName = userName, userRole = userRole)

        Column(modifier = Modifier.padding(16.dp)) {
            // Search bar
            IMSSearchBar(query = searchQuery, onQueryChange = { searchQuery = it; onSearch(it) })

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
