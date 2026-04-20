package com.ims.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ims.app.ui.theme.*

/**
 * Top bar matching the wireframe design.
 * Shows greeting, language, time/date, and currency dropdowns.
 */
@Composable
fun IMSTopBar(
    userName: String,
    userRole: String,
    onLanguageChange: (String) -> Unit = {},
    onCurrencyChange: (String) -> Unit = {}
) {
    var languageExpanded by remember { mutableStateOf(false) }
    var currencyExpanded by remember { mutableStateOf(false) }
    var timezoneExpanded by remember { mutableStateOf(false) }
    var countryExpanded by remember { mutableStateOf(false) }
    var selectedLanguage by remember { mutableStateOf("EN") }
    var selectedCurrency by remember { mutableStateOf("₹ INR") }
    var selectedTimezone by remember { mutableStateOf("IST") }
    var selectedCountry by remember { mutableStateOf("India") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF2C2C2C))
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Greeting chip
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF444444)
            ) {
                Text(
                    text = "HI, ${userRole.uppercase()}!",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                // Language dropdown
                TopBarDropdown(
                    label = "Language▾",
                    expanded = languageExpanded,
                    onToggle = { languageExpanded = it },
                    items = listOf("EN", "HI", "FR", "ES"),
                    onSelect = { selectedLanguage = it; onLanguageChange(it) }
                )

                // Country dropdown
                TopBarDropdown(
                    label = "$selectedCountry▾",
                    expanded = countryExpanded,
                    onToggle = { countryExpanded = it },
                    items = listOf("India", "USA", "UK", "Germany", "Japan"),
                    onSelect = { selectedCountry = it }
                )

                // Time zone dropdown
                TopBarDropdown(
                    label = "Time zone▾",
                    expanded = timezoneExpanded,
                    onToggle = { timezoneExpanded = it },
                    items = listOf("IST (UTC+5:30)", "EST (UTC-5)", "PST (UTC-8)", "GMT (UTC+0)", "JST (UTC+9)"),
                    onSelect = { selectedTimezone = it }
                )

                // Currency dropdown
                TopBarDropdown(
                    label = "Currency▾",
                    expanded = currencyExpanded,
                    onToggle = { currencyExpanded = it },
                    items = listOf("₹ INR", "$ USD", "€ EUR", "¥ JPY"),
                    onSelect = { selectedCurrency = it; onCurrencyChange(it) }
                )
            }
        }
    }
}

/** Reusable dark dropdown chip for the top bar. */
@Composable
private fun TopBarDropdown(
    label: String,
    expanded: Boolean,
    onToggle: (Boolean) -> Unit,
    items: List<String>,
    onSelect: (String) -> Unit
) {
    Box {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF444444),
            modifier = Modifier.clickable { onToggle(true) }
        ) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 9.sp,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp)
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { onToggle(false) }) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item, fontSize = 13.sp) },
                    onClick = { onSelect(item); onToggle(false) }
                )
            }
        }
    }
}

/**
 * Module card used on Dashboard, Academics, and Miscellaneous pages.
 */
@Composable
fun ModuleCard(
    title: String,
    emoji: String = "",
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = IMSCyan,
        shadowElevation = 4.dp
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = if (emoji.isNotEmpty()) "$title $emoji" else title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = TextOnCyan
            )
        }
    }
}

/**
 * News section shown at the bottom of dashboard pages.
 */
@Composable
fun NewsSection(
    newsItems: List<com.ims.app.data.model.NewsItem>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFEEEEEE)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Latest news",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                if (newsItems.isEmpty()) {
                    Text(
                        text = "No news available",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                } else {
                    newsItems.take(3).forEach { news ->
                        Text(
                            text = "• ${news.title}",
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Quick action chip buttons (Student ID card, Grading system).
 */
@Composable
fun QuickActionChip(
    text: String,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = IMSCyanLight,
        shadowElevation = 2.dp
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            color = TextOnCyan
        )
    }
}

/**
 * Search bar matching the wireframe style.
 */
@Composable
fun IMSSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search Modules...."
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(placeholder, fontSize = 14.sp) },
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(8.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = IMSCyan,
            unfocusedBorderColor = Color(0xFFBDBDBD)
        )
    )
}

/**
 * Section header with purple background for HR/Attendance modules.
 */
@Composable
fun SectionHeader(
    title: String,
    color: Color = IMSPurple,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = color
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Color.Black,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

/**
 * Subsection header with grey background.
 */
@Composable
fun SubSectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFFE0E0E0)
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = Color.Black,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
