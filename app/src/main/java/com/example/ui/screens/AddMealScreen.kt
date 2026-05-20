package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.ui.Screen
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMealScreen(
    viewModel: LuminaViewModel,
    modifier: Modifier = Modifier
) {
    var textInput by remember { mutableStateOf("") }
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()

    val recentFoods = listOf(
        "Avocado Toast",
        "Grilled Chicken Salad",
        "Protein Shake",
        "Black Coffee",
        "Oatmeal"
    )

    if (isAnalyzing) {
        // AI Scanning Processing Dialog
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xE60C0E12)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator(color = PrimaryLime, strokeWidth = 5.dp)
                Text(
                    text = "AI is analyzing your meal components...",
                    style = TextStyleBodyMd,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Consulting nutritional guidelines...",
                    style = TextStyleLabelSm,
                    color = OnSurfaceVariantMuted
                )
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(BackgroundDark)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Header back buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.navigateBack() },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0x15FFFFFF))
                        .testTag("back_button_add_meal")
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }

                Text(
                    text = "Add Meal",
                    style = TextStyleHeadlineMd,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                // Spacer to balance layout
                Spacer(modifier = Modifier.size(40.dp))
            }

            // Bento Grid for Dual Options
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // "Take Photo" option card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0x0EFFFFFF))
                        .border(1.dp, Color(0x12FFFFFF), RoundedCornerShape(24.dp))
                        .clickable { textInput = "1 fillet Grilled Salmon, 1 cup Quinoa Salad, 6 spears Steamed Asparagus" }
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Color(0x19FFFFFF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Text(
                            text = "Take Photo",
                            style = TextStyleBodyMd,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // "Type Meal" option card (Highlighting active selection in lime green)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(PrimaryLime)
                        .border(1.dp, PrimaryLime.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(OnPrimaryDark.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                tint = OnPrimaryDark,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Text(
                            text = "Type Meal",
                            style = TextStyleBodyMd,
                            color = OnPrimaryDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Glass Text Area Input Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0x0FFFFFFF))
                    .border(1.dp, Color(0x19FFFFFF), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.BottomEnd
            ) {
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = {
                        Text(
                            text = "e.g. 2 eggs, sourdough bread, and cheddar cheese...",
                            color = OnSurfaceVariantMuted.copy(alpha = 0.5f),
                            style = TextStyleBodyMd
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .testTag("meal_text_input"),
                    textStyle = TextStyleBodyMd.copy(color = Color.White),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        cursorColor = PrimaryLime
                    )
                )

                // "AI PARSE" label chip at the bottom-right
                Row(
                    modifier = Modifier
                        .padding(bottom = 12.dp, end = 12.dp)
                        .clip(CircleShape)
                        .background(SecondaryBlue.copy(alpha = 0.15f))
                        .border(0.5.dp, SecondaryBlue.copy(alpha = 0.3f), CircleShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = SecondaryBlue,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "AI PARSE",
                        style = TextStyleLabelSm,
                        color = SecondaryBlueDim,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Recent Chips Section
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Recent",
                    style = TextStyleLabelMd,
                    color = OnSurfaceVariantMuted,
                    modifier = Modifier.padding(start = 4.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    recentFoods.take(3).forEach { food ->
                        RecentFoodChip(label = food) {
                            textInput = if (textInput.isEmpty()) food else "$textInput, $food"
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    recentFoods.drop(3).forEach { food ->
                        RecentFoodChip(label = food) {
                            textInput = if (textInput.isEmpty()) food else "$textInput, $food"
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Primary Bottom Action: "Analyze Meal"
            Button(
                onClick = {
                    if (textInput.trim().isNotEmpty()) {
                        viewModel.analyzeMealInput(textInput)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("analyze_meal_button")
                    .padding(bottom = 4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryLime,
                    contentColor = OnPrimaryDark
                ),
                shape = RoundedCornerShape(16.dp),
                enabled = textInput.trim().isNotEmpty()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Analytics, contentDescription = null)
                    Text(text = "Analyze Meal", style = TextStyleBodyMd, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun RecentFoodChip(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color(0x0FFFFFFF))
            .border(1.dp, Color(0x19FFFFFF), CircleShape)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("recent_chip_$label"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (label == "Black Coffee") {
                Icon(
                    imageVector = Icons.Default.Coffee,
                    contentDescription = null,
                    tint = OnSurfaceVariantMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(text = label, style = TextStyleBodyMd, color = Color.White, fontSize = 14.sp)
        }
    }
}
