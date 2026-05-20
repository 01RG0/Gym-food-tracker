package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.api.ParsedFood
import com.example.ui.LuminaViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.MacroProgressBar
import com.example.ui.theme.*

@Composable
fun AnalysisScreen(
    viewModel: LuminaViewModel,
    modifier: Modifier = Modifier
) {
    val foods by viewModel.analyzedFoods.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingIndex by remember { mutableStateOf<Int?>(null) }

    // Aggregate sums
    val totalCalories = foods.sumOf { it.calories }
    val totalProtein = foods.sumOf { it.proteinG }
    val totalCarbs = foods.sumOf { it.carbsG }
    val totalFats = foods.sumOf { it.fatsG }
    val totalFiber = foods.sumOf { it.fiberG }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundDark,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(64.dp)
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.navigateBack() },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0x15FFFFFF))
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Analysis",
                    style = TextStyleHeadlineMd,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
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
            // Detected Foods Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(text = "Detected Foods", style = TextStyleBodyLg, fontWeight = FontWeight.Bold, color = Color.White)
                    
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(PrimaryLimeDim.copy(alpha = 0.15f))
                            .border(0.5.dp, PrimaryLimeDim.copy(alpha = 0.3f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = PrimaryLime, modifier = Modifier.size(14.dp))
                        Text(text = "AI Scan", style = TextStyleLabelSm, color = PrimaryLime, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Food Items cards list
            if (foods.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0x0FFFFFFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "No custom items identified.", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                    }
                }
            } else {
                itemsIndexed(foods) { index, food ->
                    AnalysisFoodItemCard(
                        food = food,
                        onEditPortion = { editingIndex = index }
                    )
                }
            }

            // Add missing item button
            item {
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("add_missing_item_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = OnSurfaceVariantMuted),
                    border = BorderStroke(1.dp, color = OutlineVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                        Text(text = "Add missing item", style = TextStyleLabelMd, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Meal Breakdown aggregates title
            item {
                Text(
                    text = "Meal Breakdown",
                    style = TextStyleBodyLg,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // Total Calories Aggregate Card
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "analysis_totals_card"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Total Calories", style = TextStyleLabelMd, color = OnSurfaceVariantMuted)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "$totalCalories", style = TextStyleHeadlineLg, color = Color.White)
                        }

                        // Circular design placeholder representation inside Canvas
                        Box(
                            modifier = Modifier.size(64.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawArc(
                                    color = PrimaryLime.copy(alpha = 0.15f),
                                    startAngle = 0f,
                                    sweepAngle = sweepAngleForPercentage(1.0f),
                                    useCenter = false,
                                    style = Stroke(width = 16f)
                                )
                                drawArc(
                                    color = PrimaryLime,
                                    startAngle = -90f,
                                    sweepAngle = sweepAngleForPercentage(0.72f),
                                    useCenter = false,
                                    style = Stroke(width = 16f, cap = StrokeCap.Round)
                                )
                            }
                            Text(text = "kcal", style = TextStyleLabelSm, color = PrimaryLime, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Macros Linear Meters Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Protein
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0x0FFFFFFF))
                                .padding(16.dp)
                        ) {
                            MacroProgressBar(
                                label = "Protein",
                                currentValue = "${totalProtein}g",
                                progress = (totalProtein / 100f).coerceIn(0f, 1f),
                                barColor = SecondaryBlue
                            )
                        }

                        // Fats
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0x0FFFFFFF))
                                .padding(16.dp)
                        ) {
                            MacroProgressBar(
                                label = "Fats",
                                currentValue = "${totalFats}g",
                                progress = (totalFats / 60f).coerceIn(0f, 1f),
                                barColor = Color.Red
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Carbs
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0x0FFFFFFF))
                                .padding(16.dp)
                        ) {
                            MacroProgressBar(
                                label = "Carbs",
                                currentValue = "${totalCarbs}g",
                                progress = (totalCarbs / 150f).coerceIn(0f, 1f),
                                barColor = OnSurfaceWhite
                            )
                        }

                        // Fiber
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0x0FFFFFFF))
                                .padding(16.dp)
                        ) {
                            MacroProgressBar(
                                label = "Fiber",
                                currentValue = "${totalFiber}g",
                                progress = (totalFiber / 30f).coerceIn(0f, 1f),
                                barColor = PrimaryLime
                            )
                        }
                    }
                }
            }

            // Big Action Confirm Button
            item {
                Button(
                    onClick = { viewModel.confirmAddMealToDay() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("confirm_add_to_day_button")
                        .padding(bottom = 12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryLime, contentColor = OnPrimaryDark),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(text = "Confirm Add to Day", style = TextStyleBodyMd, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Edit Portion Dialog
    if (editingIndex != null) {
        val index = editingIndex!!
        val food = foods.getOrNull(index)
        if (food != null) {
            var inputScale by remember { mutableStateOf("1.0") }

            AlertDialog(
                onDismissRequest = { editingIndex = null },
                containerColor = SurfaceDark,
                title = {
                    Text(text = "Adjust Portion", style = TextStyleHeadlineMd, color = Color.White)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(text = food.name, style = TextStyleLabelMd, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(text = "Current portion: ${food.portion} (${food.weightG}g)", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = inputScale,
                            onValueChange = { inputScale = it },
                            label = { Text(text = "Portion multiplier (e.g. 1.5, 0.8)", color = OnSurfaceVariantMuted) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryLime,
                                unfocusedBorderColor = OutlineVariant,
                                cursorColor = PrimaryLime,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryLime),
                        onClick = {
                            val mult = inputScale.toFloatOrNull() ?: 1.0f
                            viewModel.updateAnalyzedFoodPortion(index, mult)
                            editingIndex = null
                        }
                    ) {
                        Text(text = "Apply", color = OnPrimaryDark)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteAnalyzedFood(index)
                            editingIndex = null
                        }
                    ) {
                        Text(text = "Remove", color = Color.Red)
                    }
                }
            )
        }
    }

    // Add Missing Custom Item Dialog
    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var portion by remember { mutableStateOf("1 serving") }
        var cals by remember { mutableStateOf("") }
        var protein by remember { mutableStateOf("") }
        var carbs by remember { mutableStateOf("") }
        var fats by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = SurfaceDark,
            title = {
                Text(text = "Add Custom Item", style = TextStyleHeadlineMd, color = Color.White)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(text = "Food Name *", color = OnSurfaceVariantMuted) },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryLime, unfocusedBorderColor = OutlineVariant, focusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = portion,
                        onValueChange = { portion = it },
                        label = { Text(text = "Portion", color = OnSurfaceVariantMuted) },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryLime, unfocusedBorderColor = OutlineVariant, focusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = cals,
                        onValueChange = { cals = it },
                        label = { Text(text = "Calories *", color = OnSurfaceVariantMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryLime, unfocusedBorderColor = OutlineVariant, focusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = protein,
                            onValueChange = { protein = it },
                            label = { Text(text = "Protein (g)", color = OnSurfaceVariantMuted) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryLime, unfocusedBorderColor = OutlineVariant, focusedTextColor = Color.White),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = carbs,
                            onValueChange = { carbs = it },
                            label = { Text(text = "Carbs (g)", color = OnSurfaceVariantMuted) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryLime, unfocusedBorderColor = OutlineVariant, focusedTextColor = Color.White),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = fats,
                        onValueChange = { fats = it },
                        label = { Text(text = "Fats (g)", color = OnSurfaceVariantMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryLime, unfocusedBorderColor = OutlineVariant, focusedTextColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryLime),
                    onClick = {
                        if (name.isNotEmpty() && cals.isNotEmpty()) {
                            viewModel.addAnalyzedFoodItem(
                                ParsedFood(
                                    name = name,
                                    portion = portion,
                                    weightG = 100,
                                    calories = cals.toIntOrNull() ?: 100,
                                    proteinG = protein.toIntOrNull() ?: 0,
                                    carbsG = carbs.toIntOrNull() ?: 0,
                                    fatsG = fats.toIntOrNull() ?: 0,
                                    fiberG = 0
                                )
                            )
                            showAddDialog = false
                        }
                    }
                ) {
                    Text(text = "Add Item", color = OnPrimaryDark)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(text = "Cancel", color = Color.White)
                }
            }
        )
    }
}

private fun sweepAngleForPercentage(percent: Float): Float {
    return (percent * 360f).coerceIn(0f, 360f)
}

@Composable
fun AnalysisFoodItemCard(
    food: ParsedFood,
    onEditPortion: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0x0FFFFFFF))
            .border(1.dp, Color(0x0AFFFFFF), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = food.name,
                    style = TextStyleHeadlineMd,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${food.portion} • ${food.weightG}g",
                    style = TextStyleLabelMd,
                    color = OnSurfaceVariantMuted
                )

                // Divider line
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).height(1.dp).background(Color(0x08FFFFFF)))

                // Macros row
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column {
                        Text(text = "Cals".uppercase(), style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                        Text(text = "${food.calories}", style = TextStyleLabelMd, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Column {
                        Text(text = "Pro".uppercase(), style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                        Text(text = "${food.proteinG}g", style = TextStyleLabelMd, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Column {
                        Text(text = "Carb".uppercase(), style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                        Text(text = "${food.carbsG}g", style = TextStyleLabelMd, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Column {
                        Text(text = "Fat".uppercase(), style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                        Text(text = "${food.fatsG}g", style = TextStyleLabelMd, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            Text(
                text = "Edit portion",
                style = TextStyleLabelSm,
                color = PrimaryLimeDim,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable { onEditPortion() }
                    .padding(4.dp)
            )
        }
    }
}
