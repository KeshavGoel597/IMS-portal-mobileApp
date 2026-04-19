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
    var selectedLanguage by remember { mutableStateOf("EN") }
    var selectedCurrency by remember { mutableStateOf("₹") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF2C2C2C))
            .padding(horizontal = 12.dp, vertical = 8.dp)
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
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // Language dropdown
                Box {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF444444),
                        modifier = Modifier.clickable { languageExpanded = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Language", color = Color.White, fontSize = 10.sp)
                            Text("▾", color = Color.White, fontSize = 10.sp)
                        }
                    }
                    DropdownMenu(expanded = languageExpanded, onDismissRequest = { languageExpanded = false }) {
                        listOf("EN", "HI", "FR").forEach { lang ->
                            DropdownMenuItem(
                                text = { Text(lang) },
                                onClick = {
                                    selectedLanguage = lang
                                    languageExpanded = false
                                    onLanguageChange(lang)
                                }
                            )
                        }
                    }
                }

                // Time and date chip
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF444444)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Time and date", color = Color.White, fontSize = 10.sp)
                        Text(" ▾", color = Color.White, fontSize = 10.sp)
                    }
                }

                // Currency dropdown
                Box {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF444444),
                        modifier = Modifier.clickable { currencyExpanded = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Currency", color = Color.White, fontSize = 10.sp)
                            Text("▾", color = Color.White, fontSize = 10.sp)
                        }
                    }
                    DropdownMenu(expanded = currencyExpanded, onDismissRequest = { currencyExpanded = false }) {
                        listOf("₹ INR", "$ USD", "€ EUR", "¥ JPY").forEach { cur ->
                            DropdownMenuItem(
                                text = { Text(cur) },
                                onClick = {
                                    selectedCurrency = cur.take(1)
                                    currencyExpanded = false
                                    onCurrencyChange(cur)
                                }
                            )
                        }
                    }
                }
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
            .height(48.dp),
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
