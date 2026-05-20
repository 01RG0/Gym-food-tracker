package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.LuminaViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: LuminaViewModel,
    modifier: Modifier = Modifier
) {
    val allMeals by viewModel.mealsList.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedDay by remember { mutableStateOf(18) } // October 18 default active as in screenshot

    val daysOfWeek = listOf(
        DayInfo("Mon", 15),
        DayInfo("Tue", 16),
        DayInfo("Wed", 17),
        DayInfo("Thu", 18),
        DayInfo("Fri", 19),
        DayInfo("Sat", 20),
        DayInfo("Sun", 21)
    )

    // Filter meals by select day AND keyword search query
    val filteredMeals = remember(allMeals, selectedDay, searchQuery) {
        allMeals.filter { meal ->
            val matchDay = true // For prototype, represent active logged items
            val matchQuery = if (searchQuery.isEmpty()) true else meal.name.lowercase().contains(searchQuery.lowercase())
            matchDay && matchQuery
        }
    }

    // Compute sums based on filter
    val totalCalories = filteredMeals.sumOf { it.calories }
    val totalProtein = filteredMeals.sumOf { it.proteinG }
    val totalCarbs = filteredMeals.sumOf { it.carbsG }
    val totalFats = filteredMeals.sumOf { it.fatsG }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Title Screen
        item {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Text(
                    text = "History",
                    style = TextStyleHeadlineLg,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Browse and search your past logging history.",
                    style = TextStyleBodyMd,
                    color = OnSurfaceVariantMuted
                )
            }
        }

        // Search Bar (Screen 8)
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(text = "Search past meals...", color = OnSurfaceVariantMuted) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = OnSurfaceVariantMuted) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0x0FFFFFFF),
                    unfocusedContainerColor = Color(0x0FFFFFFF),
                    focusedBorderColor = PrimaryLime,
                    unfocusedBorderColor = OutlineVariant,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("history_search_field"),
                singleLine = true
            )
        }

        // Calendar Header Selector
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0x0FFFFFFF))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Month/Year navigation bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {}, modifier = Modifier.size(36.dp)) {
                            Icon(imageVector = Icons.Default.ChevronLeft, contentDescription = null, tint = Color.White)
                        }
                        Text(
                            text = "October 2026",
                            style = TextStyleBodyLg,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        IconButton(onClick = {}, modifier = Modifier.size(36.dp)) {
                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = Color.White)
                        }
                    }

                    // Days list
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        daysOfWeek.forEach { day ->
                            val isSelected = selectedDay == day.num
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedDay = day.num }
                                    .padding(vertical = 8.dp)
                                    .width(36.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = day.name.substring(0, 1),
                                    style = TextStyleLabelSm,
                                    color = if (isSelected) PrimaryLime else OnSurfaceVariantMuted
                                )
                                Text(
                                    text = day.num.toString(),
                                    style = TextStyleHeadlineMd,
                                    fontSize = 16.sp,
                                    color = if (isSelected) Color.White else OnSurfaceWhite
                                )
                                if (isSelected) {
                                    // Neon Dot showing logged event active
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(PrimaryLime)
                                    )
                                } else {
                                    Spacer(modifier = Modifier.height(5.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selected past Day Aggregates summary box
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(PrimaryLime.copy(alpha = 0.08f))
                    .border(1.dp, PrimaryLime.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Daily Summary", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                        Text(
                            text = "Oct $selectedDay",
                            style = TextStyleLabelSm,
                            color = PrimaryLime,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(text = "Total Intake", style = TextStyleLabelSm, color = OnSurfaceWhite)
                            Text(text = "$totalCalories kcal", style = TextStyleHeadlineLg, color = Color.White)
                        }

                        // Compact macros string
                        Text(
                            text = "P: ${totalProtein}g  •  C: ${totalCarbs}g  •  F: ${totalFats}g",
                            style = TextStyleLabelSm,
                            color = OnSurfaceVariantMuted
                        )
                    }
                }
            }
        }

        // List Header
        item {
            Text(
                text = "Logged Items",
                style = TextStyleHeadlineMd,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        // Filtered Logged Meal Row list items
        if (filteredMeals.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "No meals logged matching criteria.", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                }
            }
        } else {
            items(filteredMeals) { meal ->
                MealRowItem(meal = meal) {
                    viewModel.deleteMeal(meal)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

private data class DayInfo(
    val name: String,
    val num: Int
)
