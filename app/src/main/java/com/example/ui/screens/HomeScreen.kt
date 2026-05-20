package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BreakfastDining
import androidx.compose.material.icons.outlined.DinnerDining
import androidx.compose.material.icons.outlined.LunchDining
import androidx.compose.material.icons.outlined.NoFood
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MealEntry
import com.example.ui.LuminaViewModel
import com.example.ui.Screen
import com.example.ui.components.ConcentricMacroRings
import com.example.ui.components.GlassCard
import com.example.ui.components.WaterIntakeCard
import com.example.ui.theme.*
import java.util.Calendar

@Composable
fun HomeScreen(
    viewModel: LuminaViewModel,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.userProfile.collectAsState()
    val allMeals by viewModel.mealsList.collectAsState()
    val waterLogs by viewModel.waterLogs.collectAsState()

    // Calculate today's boundaries
    val todayStart = remember(allMeals) {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val todayEnd = remember(allMeals) {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
    }

    // Filter meals for today
    val todayMeals = remember(allMeals, todayStart, todayEnd) {
        allMeals.filter { it.timestamp in todayStart..todayEnd }
    }

    // Compute sums
    val caloriesEaten = todayMeals.sumOf { it.calories }
    val proteinEaten = todayMeals.sumOf { it.proteinG }

    val calorieProgress = if (profile.targetCalories > 0) caloriesEaten.toFloat() / profile.targetCalories else 0f
    val proteinProgress = if (profile.proteinTargetG > 0) proteinEaten.toFloat() / profile.proteinTargetG else 0f

    // Water calculations
    val todayWater = remember(waterLogs, todayStart, todayEnd) {
        waterLogs.filter { it.timestamp in todayStart..todayEnd }.sumOf { it.amountL.toDouble() }.toFloat()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundDark,
        floatingActionButton = {
            // Lime CTA floating adding button
            Button(
                onClick = { viewModel.navigateTo(Screen.Add) },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryLime, contentColor = OnPrimaryDark),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .padding(bottom = 16.dp, end = 8.dp)
                    .height(56.dp)
                    .testTag("floating_add_meal_button"),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                    Box(modifier = Modifier.size(width = 1.dp, height = 16.dp).background(OnPrimaryDark.copy(alpha = 0.2f)))
                    Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(text = "Add Meal", style = TextStyleLabelMd, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 1. Greeting message
            item {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Text(
                        text = "Good morning, ${profile.name}",
                        style = TextStyleHeadlineLg,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Here is your daily nutritional summary.",
                        style = TextStyleBodyMd,
                        color = OnSurfaceVariantMuted
                    )
                }
            }

            // 2. Concentric main nutritional dashboard card
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    padding = 24.dp,
                    testTag = "progress_dashboard"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Graph Ring
                        ConcentricMacroRings(
                            calorieProgress = calorieProgress,
                            proteinProgress = proteinProgress,
                            centerText = if (caloriesEaten >= 1000) {
                                String.format("%.1fk", caloriesEaten / 1000f)
                            } else {
                                caloriesEaten.toString()
                            },
                            subText = "Kcal Eaten"
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        // Stats side labels
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            // Calories progress details
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(PrimaryLime))
                                    Text(text = "Calories", style = TextStyleLabelSm, color = OnSurfaceWhite)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$caloriesEaten / ${profile.targetCalories}",
                                    style = TextStyleHeadlineMd,
                                    fontSize = 18.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(PrimaryLime.copy(alpha = 0.15f))
                                        .border(0.5.dp, PrimaryLime.copy(alpha = 0.3f), CircleShape)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "${(calorieProgress * 100).toInt()}%",
                                        style = TextStyleLabelSm,
                                        color = PrimaryLime,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Divider lines
                            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0x11FFFFFF)))

                            // Protein progress details
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(SecondaryBlue))
                                    Text(text = "Protein", style = TextStyleLabelSm, color = OnSurfaceWhite)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${proteinEaten}g / ${profile.proteinTargetG}g",
                                    style = TextStyleHeadlineMd,
                                    fontSize = 18.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(SecondaryBlue.copy(alpha = 0.15f))
                                        .border(0.5.dp, SecondaryBlue.copy(alpha = 0.3f), CircleShape)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "${(proteinProgress * 100).toInt()}%",
                                        style = TextStyleLabelSm,
                                        color = SecondaryBlue,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Left stats cards (Bento layout)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val caloriesLeft = (profile.targetCalories - caloriesEaten).coerceAtLeast(0)
                    val proteinLeft = (profile.proteinTargetG - proteinEaten).coerceAtLeast(0)

                    // Calories Left
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0x15FFFFFF))
                            .border(1.dp, Color(0x19FFFFFF), RoundedCornerShape(20.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = OnSurfaceVariantMuted, modifier = Modifier.size(16.dp))
                            Text(text = "Calories Left", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                        }
                        Column {
                            Text(text = caloriesLeft.toString(), style = TextStyleHeadlineLg, color = Color.White)
                            Text(text = "Kcal remaining", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                        }
                    }

                    // Protein Left
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0x15FFFFFF))
                            .border(1.dp, Color(0x19FFFFFF), RoundedCornerShape(20.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = SecondaryBlueDim, modifier = Modifier.size(16.dp))
                            Text(text = "Protein Left", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                        }
                        Column {
                            Text(text = "${proteinLeft}g", style = TextStyleHeadlineLg, color = SecondaryBlue)
                            Text(text = "Remaining", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                        }
                    }
                }
            }

            // Water intake row
            item {
                WaterIntakeCard(
                    currentL = todayWater,
                    targetL = 3.0f,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Logs 250ml water on Tap
                    viewModel.logWater(0.25f)
                }
            }

            // 4. Meal list
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Today's Meals",
                        style = TextStyleHeadlineMd,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    if (todayMeals.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0x0AFFFFFF))
                                .border(1.dp, Color(0x0FFFFFFF), RoundedCornerShape(20.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(imageVector = Icons.Outlined.NoFood, contentDescription = null, tint = OnSurfaceVariantMuted)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "No meals logged today yet.", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            todayMeals.forEach { meal ->
                                MealRowItem(meal = meal) {
                                    viewModel.deleteMeal(meal)
                                }
                            }
                        }
                    }
                }
            }

            // Smart protein warninginsight card
            item {
                val proteinDeficit = (profile.proteinTargetG - proteinEaten).coerceAtLeast(0)
                if (proteinDeficit > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0x334B8EFF))
                            .border(1.dp, Color(0x334B8EFF), RoundedCornerShape(24.dp))
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = SecondaryBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "You need ${proteinDeficit}g more protein for dinner to hit your goal.",
                                style = TextStyleLabelSm,
                                color = SecondaryBlueDim,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun MealRowItem(
    meal: MealEntry,
    onDeleteClick: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x0FFFFFFF))
            .border(1.dp, Color(0x08FFFFFF), RoundedCornerShape(16.dp))
            .clickable { showDialog = true }
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            // Food standard category icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x1AFFFFFF)),
                contentAlignment = Alignment.Center
            ) {
                val icon = when (meal.mealType) {
                    "Breakfast" -> Icons.Outlined.BreakfastDining
                    "Lunch" -> Icons.Outlined.LunchDining
                    else -> Icons.Outlined.DinnerDining
                }
                Icon(imageVector = icon, contentDescription = null, tint = PrimaryLime, modifier = Modifier.size(24.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = meal.name,
                    style = TextStyleLabelMd,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    modifier = Modifier.testTag("meal_item_title_${meal.id}")
                )
                Spacer(modifier = Modifier.height(4.dp))
                // Format relative time
                val hourFormat = remember(meal.timestamp) {
                    val cal = Calendar.getInstance()
                    cal.timeInMillis = meal.timestamp
                    val hour = cal.get(Calendar.HOUR)
                    val minute = String.format("%02d", cal.get(Calendar.MINUTE))
                    val ampm = if (cal.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"
                    val hrStr = if (hour == 0) "12" else hour.toString()
                    "$hrStr:$minute $ampm"
                }
                Text(
                    text = "${meal.mealType} • $hourFormat",
                    style = TextStyleLabelSm,
                    color = OnSurfaceVariantMuted
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${meal.calories} Kcal",
                style = TextStyleLabelMd,
                fontWeight = FontWeight.Bold,
                color = PrimaryLime
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${meal.proteinG}g Protein",
                style = TextStyleLabelSm,
                color = SecondaryBlueDim
            )
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = SurfaceDark,
            title = {
                Text(text = "Logged Meal Details", style = TextStyleHeadlineMd, color = Color.White)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = meal.name, style = TextStyleLabelMd, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Calories:", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                        Text(text = "${meal.calories} kcal", style = TextStyleLabelSm, color = Color.White)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Protein:", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                        Text(text = "${meal.proteinG}g", style = TextStyleLabelSm, color = Color.White)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Carbs:", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                        Text(text = "${meal.carbsG}g", style = TextStyleLabelSm, color = Color.White)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Fats:", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                        Text(text = "${meal.fatsG}g", style = TextStyleLabelSm, color = Color.White)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Fiber:", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                        Text(text = "${meal.fiberG}g", style = TextStyleLabelSm, color = Color.White)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(text = "Close", color = PrimaryLime)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onDeleteClick()
                        showDialog = false
                    }
                ) {
                    Text(text = "Delete Entry", color = Color.Red)
                }
            }
        )
    }
}
