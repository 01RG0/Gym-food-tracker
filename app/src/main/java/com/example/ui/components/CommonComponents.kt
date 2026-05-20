package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.Screen
import com.example.ui.theme.*

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    padding: Dp = 16.dp,
    testTag: String = "",
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0x15FFFFFF)) // Semi-translucent glass overlay
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x33FFFFFF), // 20% white top edge
                        Color(0x0AFFFFFF)  // 4% white bottom edge
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(padding)
    ) {
        Column {
            content()
        }
    }
}

@Composable
fun HeaderAppBar(
    title: String = "Lumina",
    avatarUrl: String = "",
    onProfileClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(64.dp)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // User profile avatar
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color(0x22FFFFFF))
                .clickable(onClick = onProfileClick)
                ,
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = "Profile",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }

        // Center Title
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            fontFamily = MaterialTheme.typography.bodyLarge.fontFamily
        )

        // Trailing Settings Icon
        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier.testTag("settings_button")
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Settings",
                tint = OnSurfaceWhite
            )
        }
    }
}

@Composable
fun BottomNavBar(
    currentScreen: Screen,
    onTabSelected: (Screen) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bottom_nav_bar")
            .navigationBarsPadding(),
        color = BackgroundLowest,
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tabs = listOf(
                TabItem(Screen.Home, Icons.Outlined.Home, Icons.Default.Home, "Home"),
                TabItem(Screen.Add, Icons.Outlined.AddCircle, Icons.Default.AddCircle, "Add"),
                TabItem(Screen.Analysis, Icons.Outlined.QueryStats, Icons.Default.QueryStats, "Analysis"),
                TabItem(Screen.Analytics, Icons.Outlined.Leaderboard, Icons.Default.Leaderboard, "Analytics"),
                TabItem(Screen.History, Icons.Outlined.CalendarMonth, Icons.Default.CalendarMonth, "History")
            )

            tabs.forEach { tab ->
                val selected = currentScreen == tab.screen
                val tint = if (selected) PrimaryLime else OnSurfaceVariantMuted
                val icon = if (selected) tab.selectedIcon else tab.unselectedIcon

                Column(
                    modifier = Modifier
                        .clickable { onTabSelected(tab.screen) }
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                        tint = tint,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = tint,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

private data class TabItem(
    val screen: Screen,
    val unselectedIcon: ImageVector,
    val selectedIcon: ImageVector,
    val label: String
)

@Composable
fun ConcentricMacroRings(
    calorieProgress: Float, // 0f to 1f
    proteinProgress: Float, // 0f to 1f
    centerText: String,
    subText: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(210.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sweepCal = (calorieProgress * 360f).coerceIn(0f, 360f)
            val sweepPro = (proteinProgress * 360f).coerceIn(0f, 360f)

            // 1. Calories Ring (Outer, Radius = 85.dp offset)
            drawArc(
                color = PrimaryLime.copy(alpha = 0.12f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 30f, cap = StrokeCap.Round)
            )
            drawArc(
                color = PrimaryLime,
                startAngle = -90f,
                sweepAngle = sweepCal,
                useCenter = false,
                style = Stroke(width = 30f, cap = StrokeCap.Round)
            )

            // 2. Protein Ring (Inner, Radius = 62.dp offset)
            drawArc(
                color = SecondaryBlue.copy(alpha = 0.12f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 24f, cap = StrokeCap.Round),
                topLeft = androidx.compose.ui.geometry.Offset(x = 35f, y = 35f),
                size = androidx.compose.ui.geometry.Size(width = size.width - 70f, height = size.height - 70f)
            )
            drawArc(
                color = SecondaryBlue,
                startAngle = -90f,
                sweepAngle = sweepPro,
                useCenter = false,
                style = Stroke(width = 24f, cap = StrokeCap.Round),
                topLeft = androidx.compose.ui.geometry.Offset(x = 35f, y = 35f),
                size = androidx.compose.ui.geometry.Size(width = size.width - 70f, height = size.height - 70f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = centerText,
                style = TextStyleDisplayLg.copy(
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryLime
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subText.uppercase(),
                style = TextStyleLabelSm.copy(
                    fontSize = 11.sp,
                    color = OnSurfaceVariantMuted,
                    letterSpacing = 1.5.sp
                )
            )
        }
    }
}

@Composable
fun WaterIntakeCard(
    currentL: Float,
    targetL: Float = 3.0f,
    modifier: Modifier = Modifier,
    onAddWater: () -> Unit
) {
    val progress = (currentL / targetL).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0x15FFFFFF))
            .border(1.dp, Color(0x19FFFFFF), RoundedCornerShape(20.dp))
            .height(130.dp)
            .clickable { onAddWater() }
    ) {
        // Wave DrawBehind Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val waveHeight = size.height * progress
            val path = Path().apply {
                moveTo(0f, size.height)
                lineTo(0f, size.height - waveHeight)

                // Render dynamic sinusoidal wave
                val waveLength = size.width
                quadraticTo(
                    size.width / 4, size.height - waveHeight - 15,
                    size.width / 2, size.height - waveHeight
                )
                quadraticTo(
                    size.width * 3 / 4, size.height - waveHeight + 15,
                    size.width, size.height - waveHeight
                )

                lineTo(size.width, size.height)
                close()
            }
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        SecondaryBlue.copy(alpha = 0.35f),
                        SecondaryBlue.copy(alpha = 0.1f)
                    )
                )
            )
        }

        // Card Content Overlay
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.WaterDrop,
                    contentDescription = "Water drop",
                    tint = SecondaryBlue,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Water Intake",
                    style = TextStyleLabelSm,
                    color = OnSurfaceWhite
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = String.format("%.1f", currentL),
                        style = TextStyleHeadlineMd,
                        fontSize = 28.sp,
                        color = Color.White
                    )
                    Text(
                        text = "L",
                        style = TextStyleLabelSm,
                        color = OnSurfaceVariantMuted,
                        modifier = Modifier.padding(bottom = 4.dp, start = 1.dp)
                    )
                }

                Text(
                    text = "of ${targetL}L",
                    style = TextStyleLabelSm,
                    color = SecondaryBlue
                )
            }
        }
    }
}

@Composable
fun MacroProgressBar(
    label: String,
    currentValue: String,
    progress: Float,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = TextStyleLabelMd,
                color = OnSurfaceVariantMuted
            )
            Text(
                text = currentValue,
                style = TextStyleHeadlineMd,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(Color(0x19FFFFFF))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .clip(CircleShape)
                    .background(barColor)
            )
        }
    }
}
