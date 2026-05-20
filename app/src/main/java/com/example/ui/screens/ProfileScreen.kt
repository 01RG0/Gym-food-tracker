package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Save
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
import com.example.data.UserProfile
import com.example.ui.LuminaViewModel
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: LuminaViewModel,
    modifier: Modifier = Modifier
) {
    val savedProfile by viewModel.userProfile.collectAsState()

    // Local ephemeral states for biometric editing
    var name by remember(savedProfile) { mutableStateOf(savedProfile.name) }
    var weightStr by remember(savedProfile) { mutableStateOf(savedProfile.weightLbs.toString()) }
    var heightStr by remember(savedProfile) { mutableStateOf(savedProfile.heightIn.toString()) }
    var ageStr by remember(savedProfile) { mutableStateOf(savedProfile.ageYrs.toString()) }
    var selectedActivity by remember(savedProfile) { mutableStateOf(savedProfile.activityLevel) }
    var selectedGoal by remember(savedProfile) { mutableStateOf(savedProfile.primaryGoal) }

    // Live intermediate computations matching the profile logic
    val weightVal = weightStr.toIntOrNull() ?: 165
    val heightVal = heightStr.toIntOrNull() ?: 70
    val ageVal = ageStr.toIntOrNull() ?: 32

    val weightKg = weightVal / 2.2f
    val heightCm = heightVal * 2.54f
    val computedBmr = (10 * weightKg + 6.25f * heightCm - 5 * ageVal + 5).toInt()
    
    val multiplier = when (selectedActivity) {
        "Sedentary" -> 1.2f
        "Active" -> 1.55f
        "Athletic" -> 1.725f
        else -> 1.4f
    }
    val computedTdee = (computedBmr * multiplier).toInt()

    val computedTargetCals = when (selectedGoal) {
        "Fat loss" -> computedTdee - 500
        "Muscle gain" -> computedTdee + 250
        else -> computedTdee
    }.coerceAtLeast(1200)

    val computedProteinTarget = when (selectedGoal) {
        "Muscle gain" -> (weightVal * 1.1f).toInt()
        "Fat loss" -> (weightVal * 1.0f).toInt()
        else -> (weightVal * 0.82f).toInt()
    }.coerceAtLeast(60)

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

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
                        .testTag("back_button_profile")
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Profile Config",
                    style = TextStyleHeadlineMd,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Profile baseline instruction
            item {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Text(
                        text = "Physiological Baseline",
                        style = TextStyleHeadlineMd,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Configure your biological biometrics to calibrate target formulas and dynamic AI parameters.",
                        style = TextStyleBodyMd,
                        color = OnSurfaceVariantMuted
                    )
                }
            }

            // Name Input field
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name", color = OnSurfaceVariantMuted) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryLime,
                        unfocusedBorderColor = OutlineVariant,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_field"),
                    singleLine = true
                )
            }

            // Biometrics Bento Grid (Weight, Height, Age)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Weight Lbs
                    OutlinedTextField(
                        value = weightStr,
                        onValueChange = { weightStr = it },
                        label = { Text("Weight", color = OnSurfaceVariantMuted) },
                        suffix = { Text("lbs", color = OnSurfaceVariantMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryLime, unfocusedBorderColor = OutlineVariant, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f).testTag("weight_input_field"),
                        singleLine = true
                    )

                    // Height In
                    OutlinedTextField(
                        value = heightStr,
                        onValueChange = { heightStr = it },
                        label = { Text("Height", color = OnSurfaceVariantMuted) },
                        suffix = { Text("in", color = OnSurfaceVariantMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryLime, unfocusedBorderColor = OutlineVariant, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    // Age Yrs
                    OutlinedTextField(
                        value = ageStr,
                        onValueChange = { ageStr = it },
                        label = { Text("Age", color = OnSurfaceVariantMuted) },
                        suffix = { Text("yrs", color = OnSurfaceVariantMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryLime, unfocusedBorderColor = OutlineVariant, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
            }

            // Segmented active baseline option control (Sedentary, Active, Athletic)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Activity Level", style = TextStyleLabelMd, color = OnSurfaceWhite)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0x0FFFFFFF))
                            .border(1.dp, Color(0x19FFFFFF), RoundedCornerShape(16.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val activities = listOf("Sedentary", "Active", "Athletic")
                        activities.forEach { act ->
                            val isActive = selectedActivity == act
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isActive) PrimaryLime else Color.Transparent)
                                    .clickable { selectedActivity = act }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = act,
                                    style = TextStyleBodyMd,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) OnPrimaryDark else Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Primary Goal cards (Fat loss, Muscle gain, Maintain weight)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "Primary Goal", style = TextStyleLabelMd, color = OnSurfaceWhite)

                    // Card options
                    val goals = listOf(
                        GoalCardProps("Fat loss", "Optimize for lean mass retention.", "Optimize for fat burning"),
                        GoalCardProps("Muscle gain", "Surplus tailored for hypertrophy.", "Optimize for growth"),
                        GoalCardProps("Maintain weight", "Isocaloric baseline tracking.", "Stable weight management")
                    )

                    goals.forEach { goal ->
                        val isSelected = selectedGoal == goal.title
                        val borderCol = if (isSelected) PrimaryLime else Color.Transparent
                        val textCol = if (isSelected) PrimaryLime else Color.White

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0x0EFFFFFF))
                                .border(1.dp, if (isSelected) borderCol else Color(0x15FFFFFF), RoundedCornerShape(20.dp))
                                .clickable { selectedGoal = goal.title }
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = goal.title,
                                        style = TextStyleHeadlineMd,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textCol
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = goal.desc,
                                        style = TextStyleLabelSm,
                                        color = OnSurfaceVariantMuted
                                    )
                                }

                                if (isSelected) {
                                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = PrimaryLime)
                                }
                            }
                        }
                    }
                }
            }

            // Real-time formula targets computed layout (BMR, TDEE, Calories target, Protein target)
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Computed AI Macro Targets", style = TextStyleLabelSm, color = PrimaryLime, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "BMR Baseline", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                            Text(text = "$computedBmr kcal", style = TextStyleHeadlineMd, color = Color.White)
                        }

                        Column {
                            Text(text = "TDEE Expended", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                            Text(text = "$computedTdee kcal", style = TextStyleHeadlineMd, color = Color.White)
                        }
                    }

                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).height(1.dp).background(Color(0x19FFFFFF)))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Target Intake", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                            Text(text = "$computedTargetCals kcal", style = TextStyleHeadlineLg, color = PrimaryLime)
                        }

                        Column {
                            Text(text = "Protein Target", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                            Text(text = "$computedProteinTarget g", style = TextStyleHeadlineLg, color = SecondaryBlue)
                        }
                    }
                }
            }

            // Save baseline details trigger
            item {
                Button(
                    onClick = {
                        if (name.trim().isNotEmpty()) {
                            viewModel.saveProfile(
                                UserProfile(
                                    name = name,
                                    weightLbs = weightVal,
                                    heightIn = heightVal,
                                    ageYrs = ageVal,
                                    activityLevel = selectedActivity,
                                    primaryGoal = selectedGoal
                                )
                            )
                            viewModel.navigateBack()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("save_profile_button")
                        .padding(bottom = 12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryLime, contentColor = OnPrimaryDark),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = null)
                        Text(text = "Save Configuration", style = TextStyleBodyMd, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private data class GoalCardProps(
    val title: String,
    val desc: String,
    val code: String
)
