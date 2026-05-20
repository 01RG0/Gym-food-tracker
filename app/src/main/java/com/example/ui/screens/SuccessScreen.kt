package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.LuminaViewModel
import com.example.ui.Screen
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun SuccessScreen(
    viewModel: LuminaViewModel,
    modifier: Modifier = Modifier
) {
    val lastCals by viewModel.lastAddedCalories.collectAsState()
    val lastProtein by viewModel.lastAddedProtein.collectAsState()
    val lastCarbs by viewModel.lastAddedCarbs.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Spacer(modifier = Modifier.weight(0.4f))

        // Large Glowing Neon green check icon bubble
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(SuccessGreen.copy(alpha = 0.15f))
                .border(2.dp, SuccessGreen, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Success",
                tint = SuccessGreen,
                modifier = Modifier.size(48.dp)
            )
        }

        // Announcement Labels
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Meal Logged!",
                style = TextStyleHeadlineLg,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Your daily metrics have been successfully synchronized.",
                style = TextStyleBodyMd,
                color = OnSurfaceVariantMuted
            )
        }

        // Smart dynamic AI insight chip
        Row(
            modifier = Modifier
                .padding(vertical = 8.dp)
                .clip(CircleShape)
                .background(SecondaryBlue.copy(alpha = 0.12f))
                .border(0.5.dp, SecondaryBlue.copy(alpha = 0.3f), CircleShape)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = SecondaryBlueDim,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Great choice! This meal puts you closer to your target.",
                style = TextStyleLabelSm,
                color = SecondaryBlueDim,
                fontWeight = FontWeight.Bold
            )
        }

        // Meal impact metric reveal card
        GlassCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Meal Nutritional Contribution",
                style = TextStyleLabelSm,
                color = OnSurfaceVariantMuted
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Calories
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Calories", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "+$lastCals", style = TextStyleHeadlineMd, color = PrimaryLime)
                    Text(text = "kcal", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                }

                // Divider Line
                Box(modifier = Modifier.size(1.dp, 48.dp).background(Color(0x19FFFFFF)))

                // Protein
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Protein", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "+${lastProtein}g", style = TextStyleHeadlineMd, color = SecondaryBlue)
                    Text(text = "protein", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                }

                // Divider Line
                Box(modifier = Modifier.size(1.dp, 48.dp).background(Color(0x19FFFFFF)))

                // Carbs
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Carbs", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "+${lastCarbs}g", style = TextStyleHeadlineMd, color = Color.White)
                    Text(text = "carbs", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Done button to navigate back to dashboard
        Button(
            onClick = { viewModel.navigateTo(Screen.Home) },
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryLime, contentColor = OnPrimaryDark),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("success_done_button")
                .padding(bottom = 12.dp)
        ) {
            Text(text = "Done", style = TextStyleBodyMd, fontWeight = FontWeight.Bold)
        }
    }
}
