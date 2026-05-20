package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.LuminaViewModel
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun AnalyticsScreen(
    viewModel: LuminaViewModel,
    modifier: Modifier = Modifier
) {
    val insights by viewModel.aiInsights.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Title Screen
        item {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Text(
                    text = "Analytics",
                    style = TextStyleHeadlineLg,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Weekly health metrics and AI insights.",
                    style = TextStyleBodyMd,
                    color = OnSurfaceVariantMuted
                )
            }
        }

        // AI Insights Cards list
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "AI Health Insights",
                    style = TextStyleLabelMd,
                    color = OnSurfaceWhite,
                    fontWeight = FontWeight.Bold
                )

                if (insights.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0x0FFFFFFF))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Loading smart recommendations...",
                            color = OnSurfaceVariantMuted,
                            style = TextStyleLabelSm
                        )
                    }
                } else {
                    insights.forEach { insight ->
                        val bg = if (insight.isWarning) Color(0x1F93000A) else Color(0x1F34C759)
                        val border = if (insight.isWarning) Color(0x3393000A) else Color(0x3334C759)
                        val icon = if (insight.isWarning) Icons.Default.Warning else Icons.Default.CheckCircle
                        val iconColor = if (insight.isWarning) Color(0xFFFFA8A8) else SuccessGreen

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(bg)
                                .border(1.dp, border, RoundedCornerShape(20.dp))
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = iconColor,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = insight.title,
                                    style = TextStyleHeadlineMd,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = insight.description,
                                    style = TextStyleLabelSm,
                                    color = OnSurfaceVariantMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // Average calories chart card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(text = "Calorie Target", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Avg 2,150 Kcal", style = TextStyleHeadlineMd, color = Color.White)
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(PrimaryLime.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(text = "Stable", style = TextStyleLabelSm, color = PrimaryLime, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Custom SVG/Canvas Draw of Bar graphs: (Mon, Tue, Wed, Thu, Fri, Sat, Sun)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    val days = listOf("M", "T", "W", "T", "F", "S", "S")
                    // Heights representing approximate calorie levels: Mon T, Fri. Thu is higher (Over target limit)
                    val values = listOf(0.7f, 0.75f, 0.65f, 0.95f, 0.72f, 0.85f, 0.8f)

                    val barWidth = 32f
                    val columnSpacing = (size.width - (days.size * barWidth)) / (days.size - 1)
                    val baselineY = size.height - 40f

                    // Draw Target Limit horizontal dash line at 0.75 height multiplier
                    val targetY = baselineY - (0.75f * (baselineY - 20f))
                    drawLine(
                        color = Color(0x40FFFFFF),
                        start = Offset(0f, targetY),
                        end = Offset(size.width, targetY),
                        strokeWidth = 2f
                    )

                    for (i in days.indices) {
                        val x = i * (barWidth + columnSpacing)
                        val barHeight = values[i] * (baselineY - 20f)
                        val y = baselineY - barHeight

                        // Mon-Wed, Fri-Sun = Lime; Thu = Red (over Limit warning)
                        val isOver = values[i] > 0.85f
                        val barColor = if (isOver) Color(0xFFE53935) else PrimaryLime

                        // Draw background track
                        drawRoundRect(
                            color = Color(0x0EFFFFFF),
                            topLeft = Offset(x, 10f),
                            size = androidx.compose.ui.geometry.Size(barWidth, baselineY - 10f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f)
                        )

                        // Draw active progress bar
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(x, y),
                            size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val days = listOf("M", "T", "W", "T", "F", "S", "S")
                    days.forEach { day ->
                        Text(
                            text = day,
                            style = TextStyleLabelSm,
                            color = OnSurfaceVariantMuted,
                            modifier = Modifier.width(32.dp).wrapContentWidth(Alignment.CenterHorizontally)
                        )
                    }
                }
            }
        }

        // Secondary Progress Rings & Trends (Side-by-side)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Protein Trend line graph representation
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0x0FFFFFFF))
                        .border(1.dp, Color(0x12FFFFFF), RoundedCornerShape(24.dp))
                        .aspectRatio(1f)
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
                        Column {
                            Text(text = "Protein Trend", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                            Text(text = "Smooth Target", style = TextStyleHeadlineMd, color = Color.White, fontSize = 16.sp)
                        }

                        // Abstract Wave Fill Canvas
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        ) {
                            val path = Path().apply {
                                moveTo(0f, size.height)
                                cubicTo(
                                    size.width / 3, size.height - 30f,
                                    size.width * 2 / 3, size.height - 10f,
                                    size.width, size.height - 45f
                                )
                                lineTo(size.width, size.height)
                                close()
                            }
                            drawPath(
                                path = path,
                                brush = Brush.verticalGradient(
                                    colors = listOf(SecondaryBlue.copy(alpha = 0.3f), Color.Transparent)
                                )
                            )
                        }
                    }
                }

                // Weight Tracker with Neon dot
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0x0FFFFFFF))
                        .border(1.dp, Color(0x12FFFFFF), RoundedCornerShape(24.dp))
                        .aspectRatio(1f)
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Weight log", style = TextStyleLabelSm, color = OnSurfaceVariantMuted)
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(SuccessGreen.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(text = "-0.5kg", fontSize = 10.sp, color = SuccessGreen, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(text = "72.4 kg", style = TextStyleHeadlineLg, color = Color.White, fontSize = 28.sp)
                        }

                        // Subtle lime lines
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            val startY = size.height * 0.4f
                            val endY = size.height * 0.75f
                            drawLine(
                                color = PrimaryLime.copy(alpha = 0.5f),
                                start = Offset(0f, startY),
                                end = Offset(size.width, endY),
                                strokeWidth = 3f
                            )
                            drawCircle(
                                color = PrimaryLime,
                                radius = 8f,
                                center = Offset(size.width, endY)
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
