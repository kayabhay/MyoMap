package com.example.gymapp.ui.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gymapp.data.MacroTargets
import com.example.gymapp.data.UserProfile
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: DashboardViewModel) {
    val userProfile by viewModel.userProfile.collectAsState()
    val targets by viewModel.calorieMacroTargets.collectAsState()
    val consumed by viewModel.consumedTotals.collectAsState()
    val waterCups by viewModel.todayWaterCups.collectAsState()
    val streak by viewModel.workoutStreak.collectAsState()
    val muscleSets by viewModel.muscleSetsInPast48h.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fitness Dashboard", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            userProfile?.let { profile ->
                WelcomeHeader(profile = profile, streak = streak)
                
                // Today's Budgets / Remainder Summary Card
                CaloriesRemainingSummaryCard(consumed = consumed, target = targets)

                //persisted Water Intake Tracker widget
                WaterTrackerWidget(cups = waterCups, onCupsChange = { viewModel.updateWaterCups(it) })
                
                // Muscle Recovery Map
                MuscleRecoveryCard(muscleSets = muscleSets)

                // Quick Info tip
                QuickTipCard()
            } ?: Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
fun WelcomeHeader(profile: UserProfile, streak: Int) {
    val gradient = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.tertiary
        )
    )
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .background(gradient)
                .padding(24.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Welcome back,",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Goal",
                            tint = Color.Yellow,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Goal: ${profile.fitnessGoals}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                
                // Streak badge
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🔥 Streak",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$streak Days",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CaloriesRemainingSummaryCard(consumed: MacroTargets, target: MacroTargets) {
    val remainingCal = target.calories - consumed.calories
    val progressCal = if (target.calories > 0) (consumed.calories.toFloat() / target.calories.toFloat()).coerceIn(0f, 1f) else 0f

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Today's Calorie Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (remainingCal >= 0) "$remainingCal kcal remaining" else "${-remainingCal} kcal surplus",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (remainingCal >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Calories",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            LinearProgressIndicator(
                progress = { progressCal },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
                color = if (remainingCal >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                trackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f),
                strokeCap = StrokeCap.Round
            )

            // Dynamic macros summary row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MacroTextSummary("Protein", consumed.proteinGrams, target.proteinGrams, Color(0xFFE91E63))
                MacroTextSummary("Carbs", consumed.carbsGrams, target.carbsGrams, Color(0xFF4CAF50))
                MacroTextSummary("Fat", consumed.fatGrams, target.fatGrams, Color(0xFFFFC107))
            }
        }
    }
}

@Composable
fun MacroTextSummary(name: String, consumed: Int, target: Int, color: Color) {
    Column {
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = "$consumed / $target g",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun WaterTrackerWidget(cups: Int, onCupsChange: (Int) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.15f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "💧 Daily Water Tracker",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = "Logged: $cups / 8 cups today",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { if (cups > 0) onCupsChange(cups - 1) },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.size(36.dp)
                ) {
                    Text("-", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                
                Text(
                    text = "$cups",
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                
                IconButton(
                    onClick = { onCupsChange(cups + 1) },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary
                    ),
                    modifier = Modifier.size(36.dp)
                ) {
                    Text("+", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun MuscleRecoveryCard(muscleSets: Map<String, Int>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Muscle Recovery Map (Past 48h)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Part: The canvas body figures
                MuscleRecoveryCanvas(
                    muscleSets = muscleSets,
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxHeight()
                )

                // Right Part: Recovery list details
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(start = 8.dp),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    MuscleStatusRow("Chest", muscleSets["chest"] ?: 0)
                    MuscleStatusRow("Back", muscleSets["back"] ?: 0)
                    MuscleStatusRow("Core", muscleSets["core"] ?: 0)
                    MuscleStatusRow("Arms", muscleSets["arms"] ?: 0)
                    MuscleStatusRow("Legs", muscleSets["legs"] ?: 0)
                }
            }

            // Legend indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                LegendIndicator("Recovered", Color(0xFF4CAF50))
                LegendIndicator("Moderate (1-3)", Color(0xFFFFC107))
                LegendIndicator("Fatigued (4+)", Color(0xFFF44336))
            }
        }
    }
}

@Composable
fun MuscleStatusRow(name: String, sets: Int) {
    val statusColor = when {
        sets == 0 -> Color(0xFF4CAF50)
        sets in 1..3 -> Color(0xFFFFC107)
        else -> Color(0xFFF44336)
    }
    val statusText = when {
        sets == 0 -> "Fresh"
        sets in 1..3 -> "Mod ($sets sets)"
        else -> "Fatigued ($sets)"
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(name, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Card(
            colors = CardDefaults.cardColors(containerColor = statusColor.copy(alpha = 0.15f)),
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(
                text = statusText,
                color = statusColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun LegendIndicator(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, shape = RoundedCornerShape(2.dp))
        )
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun MuscleRecoveryCanvas(
    muscleSets: Map<String, Int>,
    modifier: Modifier = Modifier
) {
    val chestColor = getMuscleColor(muscleSets["chest"] ?: 0)
    val backColor = getMuscleColor(muscleSets["back"] ?: 0)
    val coreColor = getMuscleColor(muscleSets["core"] ?: 0)
    val armsColor = getMuscleColor(muscleSets["arms"] ?: 0)
    val legsColor = getMuscleColor(muscleSets["legs"] ?: 0)
    val outlineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        // Centers for front and back outlines
        val frontCenterX = width * 0.28f
        val backCenterX = width * 0.72f

        // 1. Draw Front view outline & muscles
        val frontHeadY = height * 0.05f
        val frontHeadRadius = 14f
        drawCircle(
            color = Color.LightGray.copy(alpha = 0.6f),
            radius = frontHeadRadius,
            center = Offset(frontCenterX, frontHeadY + frontHeadRadius),
            style = Fill
        )
        drawCircle(
            color = outlineColor,
            radius = frontHeadRadius,
            center = Offset(frontCenterX, frontHeadY + frontHeadRadius),
            style = Stroke(width = 2f)
        )

        // Torso / Chest
        val torsoY = frontHeadY + 2 * frontHeadRadius + 6f
        drawRoundRect(
            color = chestColor,
            topLeft = Offset(frontCenterX - 18f, torsoY),
            size = Size(36f, 32f),
            cornerRadius = CornerRadius(6f, 6f),
            style = Fill
        )
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(frontCenterX - 18f, torsoY),
            size = Size(36f, 32f),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = 2f)
        )

        // Core / Abs
        val coreY = torsoY + 32f + 2f
        drawRoundRect(
            color = coreColor,
            topLeft = Offset(frontCenterX - 15f, coreY),
            size = Size(30f, 22f),
            cornerRadius = CornerRadius(4f, 4f),
            style = Fill
        )
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(frontCenterX - 15f, coreY),
            size = Size(30f, 22f),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 2f)
        )

        // Front Arms (Left & Right)
        val armWidth = 10f
        val armHeight = 54f
        val leftArmX = frontCenterX - 18f - armWidth - 2f
        val rightArmX = frontCenterX + 18f + 2f
        // Left Arm
        drawRoundRect(
            color = armsColor,
            topLeft = Offset(leftArmX, torsoY),
            size = Size(armWidth, armHeight),
            cornerRadius = CornerRadius(4f, 4f),
            style = Fill
        )
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(leftArmX, torsoY),
            size = Size(armWidth, armHeight),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 2f)
        )
        // Right Arm
        drawRoundRect(
            color = armsColor,
            topLeft = Offset(rightArmX, torsoY),
            size = Size(armWidth, armHeight),
            cornerRadius = CornerRadius(4f, 4f),
            style = Fill
        )
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(rightArmX, torsoY),
            size = Size(armWidth, armHeight),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 2f)
        )

        // Front Legs (Left & Right)
        val legWidth = 13f
        val legHeight = 65f
        val legY = coreY + 22f + 2f
        val leftLegX = frontCenterX - 15f
        val rightLegX = frontCenterX + 2f
        // Left Leg
        drawRoundRect(
            color = legsColor,
            topLeft = Offset(leftLegX, legY),
            size = Size(legWidth, legHeight),
            cornerRadius = CornerRadius(6f, 6f),
            style = Fill
        )
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(leftLegX, legY),
            size = Size(legWidth, legHeight),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = 2f)
        )
        // Right Leg
        drawRoundRect(
            color = legsColor,
            topLeft = Offset(rightLegX, legY),
            size = Size(legWidth, legHeight),
            cornerRadius = CornerRadius(6f, 6f),
            style = Fill
        )
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(rightLegX, legY),
            size = Size(legWidth, legHeight),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = 2f)
        )


        // 2. Draw Back view outline & muscles
        val backHeadY = frontHeadY
        drawCircle(
            color = Color.LightGray.copy(alpha = 0.6f),
            radius = frontHeadRadius,
            center = Offset(backCenterX, backHeadY + frontHeadRadius),
            style = Fill
        )
        drawCircle(
            color = outlineColor,
            radius = frontHeadRadius,
            center = Offset(backCenterX, backHeadY + frontHeadRadius),
            style = Stroke(width = 2f)
        )

        // Back torso (takes chest + abs areas on back view)
        val backTorsoY = torsoY
        drawRoundRect(
            color = backColor,
            topLeft = Offset(backCenterX - 18f, backTorsoY),
            size = Size(36f, 56f),
            cornerRadius = CornerRadius(6f, 6f),
            style = Fill
        )
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(backCenterX - 18f, backTorsoY),
            size = Size(36f, 56f),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = 2f)
        )

        // Back Arms (Left & Right)
        val backLeftArmX = backCenterX - 18f - armWidth - 2f
        val backRightArmX = backCenterX + 18f + 2f
        // Left Arm
        drawRoundRect(
            color = armsColor,
            topLeft = Offset(backLeftArmX, backTorsoY),
            size = Size(armWidth, armHeight),
            cornerRadius = CornerRadius(4f, 4f),
            style = Fill
        )
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(backLeftArmX, backTorsoY),
            size = Size(armWidth, armHeight),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 2f)
        )
        // Right Arm
        drawRoundRect(
            color = armsColor,
            topLeft = Offset(backRightArmX, backTorsoY),
            size = Size(armWidth, armHeight),
            cornerRadius = CornerRadius(4f, 4f),
            style = Fill
        )
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(backRightArmX, backTorsoY),
            size = Size(armWidth, armHeight),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 2f)
        )

        // Back Legs (Left & Right)
        val backLegY = backTorsoY + 56f + 2f
        val backLeftLegX = backCenterX - 15f
        val backRightLegX = backCenterX + 2f
        // Left Leg
        drawRoundRect(
            color = legsColor,
            topLeft = Offset(backLeftLegX, backLegY),
            size = Size(legWidth, legHeight),
            cornerRadius = CornerRadius(6f, 6f),
            style = Fill
        )
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(backLeftLegX, backLegY),
            size = Size(legWidth, legHeight),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = 2f)
        )
        // Right Leg
        drawRoundRect(
            color = legsColor,
            topLeft = Offset(backRightLegX, backLegY),
            size = Size(legWidth, legHeight),
            cornerRadius = CornerRadius(6f, 6f),
            style = Fill
        )
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(backRightLegX, backLegY),
            size = Size(legWidth, legHeight),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = 2f)
        )
    }
}

private fun getMuscleColor(sets: Int): Color {
    return when {
        sets == 0 -> Color(0xFF4CAF50)
        sets in 1..3 -> Color(0xFFFFC107)
        else -> Color(0xFFF44336)
    }
}

@Composable
fun QuickTipCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Tip",
                tint = MaterialTheme.colorScheme.primary
            )
            Column {
                Text(
                    text = "Daily Fitness Tip",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Consistent sleep (7-8 hours) is just as important as working out for muscle recovery and fat loss.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
