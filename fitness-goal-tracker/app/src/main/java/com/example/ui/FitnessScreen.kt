package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FitnessGoal
import com.example.data.ProgressLog
import androidx.compose.ui.geometry.Offset
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FitnessScreen(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    val goals by viewModel.allGoals.collectAsStateWithLifecycle()
    val selectedGoal by viewModel.selectedGoal.collectAsStateWithLifecycle()
    val logs by viewModel.selectedGoalLogs.collectAsStateWithLifecycle()

    var showAddGoalDialog by remember { mutableStateOf(false) }
    var showLogProgressDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    // Bento Grid theme colors
    val creamBg = Color(0xFFFDFCFB)
    val darkIndigo = Color(0xFF1B1B1F)
    val slateGray = Color(0xFF44464F)
    val accentBlue = Color(0xFF3F5F90)
    val lightBlueBg = Color(0xFFDBE2F9)
    val deepNavy = Color(0xFF001B3F)
    val pureWhite = Color(0xFFFFFFFF)

    val darkBg = creamBg
    val cardSurface = pureWhite
    val textPrimary = darkIndigo
    val textSecondary = slateGray
    val activeLime = Color(0xFF10B981)
    val activeCoral = Color(0xFFF97316)
    val activeBlue = accentBlue

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    val dateStr = remember {
                        SimpleDateFormat("EEEE, MMM dd", Locale.getDefault()).format(Date())
                    }
                    Text(
                        text = dateStr.uppercase(Locale.getDefault()),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = slateGray,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Hey, Champ",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = darkIndigo
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(
                        onClick = { viewModel.seedSampleData() },
                        enabled = goals.isEmpty(),
                        colors = ButtonDefaults.textButtonColors(contentColor = accentBlue),
                        modifier = Modifier.testTag("demo_data_button")
                    ) {
                        if (goals.isEmpty()) {
                            Text("⚡ Try Demo Goals")
                        } else {
                            Text("")
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(lightBlueBg, shape = RoundedCornerShape(20.dp))
                            .border(2.dp, Color.White, RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👤", fontSize = 18.sp)
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddGoalDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = "Add Goal") },
                text = { Text("New Goal") },
                containerColor = accentBlue,
                contentColor = Color.White,
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("add_goal_fab")
            )
        },
        containerColor = darkBg
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isExpanded = maxWidth >= 650.dp

            if (goals.isEmpty()) {
                // Pristine empty state with custom sporty guidelines
                EmptyStateView(
                    onAddGoalClick = { showAddGoalDialog = true },
                    onSeedClick = { viewModel.seedSampleData() }
                )
            } else {
                if (isExpanded) {
                    // Responsive Master-Detail Columns for Tablets/Laptops
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Left column: Active goals & stats
                        Column(
                            modifier = Modifier
                                .weight(0.4f)
                                .fillMaxHeight()
                        ) {
                            StatsOverview(goals = goals)
                            
                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Your Goals",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = textPrimary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                items(goals) { goal ->
                                    GoalItemCard(
                                        goal = goal,
                                        isSelected = selectedGoal?.id == goal.id,
                                        onClick = { viewModel.selectGoal(goal) }
                                    )
                                }
                            }
                        }

                        // Right column: Selected goal details (Chart, actions, list of logs)
                        Column(
                            modifier = Modifier
                                .weight(0.6f)
                                .fillMaxHeight()
                        ) {
                            selectedGoal?.let { goal ->
                                DetailSection(
                                    goal = goal,
                                    logs = logs,
                                    onLogClick = { showLogProgressDialog = true },
                                    onDeleteClick = { showDeleteConfirmDialog = true },
                                    onDeleteLog = { viewModel.deleteProgressLog(it) }
                                )
                            } ?: Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(cardSurface, shape = RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Select a goal to view progress trend",
                                    color = textSecondary
                                )
                            }
                        }
                    }
                } else {
                    // Handheld / Mobile Layout
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    ) {
                        StatsOverviewHorizontal(goals = goals)

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Goal Tracks",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = textPrimary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        // Scrollable Goals row
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(125.dp)
                        ) {
                            items(goals) { goal ->
                                GoalItemCardCompact(
                                    goal = goal,
                                    isSelected = selectedGoal?.id == goal.id,
                                    onClick = { viewModel.selectGoal(goal) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Selected goal details (Chart, actions, list of logs)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(bottom = 80.dp) // Leave safety padding for FAB
                        ) {
                            selectedGoal?.let { goal ->
                                DetailSection(
                                    goal = goal,
                                    logs = logs,
                                    onLogClick = { showLogProgressDialog = true },
                                    onDeleteClick = { showDeleteConfirmDialog = true },
                                    onDeleteLog = { viewModel.deleteProgressLog(it) }
                                )
                            } ?: Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(cardSurface, shape = RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Select a goal card above to track details",
                                    color = textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // --- Dialog: Add Goal ---
    if (showAddGoalDialog) {
        AddGoalDialog(
            onDismiss = { showAddGoalDialog = false },
            onConfirm = { title, cat, target, unit, days ->
                viewModel.addFitnessGoal(title, cat, target, unit, days)
                showAddGoalDialog = false
            }
        )
    }

    // --- Dialog: Log Progress ---
    if (showLogProgressDialog && selectedGoal != null) {
        LogProgressDialog(
            goal = selectedGoal!!,
            onDismiss = { showLogProgressDialog = false },
            onConfirm = { progressQty, notes ->
                viewModel.addProgressLog(selectedGoal!!.id, progressQty, notes)
                showLogProgressDialog = false
            }
        )
    }

    // --- Dialog: Delete Confirm ---
    if (showDeleteConfirmDialog && selectedGoal != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Remove Goal track?") },
            text = { Text("Are you sure you want to stop tracking '${selectedGoal!!.title}'? This will delete all logged progress.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteGoal(selectedGoal!!)
                        showDeleteConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Cancel")
                }
            },
            modifier = Modifier.testTag("delete_goal_confirm_dialog")
        )
    }
}

// --- Empty State ---
@Composable
fun EmptyStateView(
    onAddGoalClick: () -> Unit,
    onSeedClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(Color(0xFFDBE2F9), shape = RoundedCornerShape(50.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("🏋️", fontSize = 48.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Set Your Fitness Targets",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = Color(0xFF1B1B1F),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Track your weight changes, workout reps, running routines, and active minutes with interactive progress trend lines.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF44464F),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onAddGoalClick,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F5F90)),
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .testTag("empty_add_goal_button")
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Create Your First Goal")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onSeedClick,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF3F5F90)),
            border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.linearGradient(listOf(Color(0xFF3F5F90), Color(0xFF903F5F)))),
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .testTag("empty_seed_button")
        ) {
            Text("⚡ Seed Pro Demo Tracks")
        }
    }
}

// --- Stats displays ---
@Composable
fun StatsOverview(goals: List<FitnessGoal>) {
    val total = goals.size
    val completed = goals.count { it.isCompleted }
    val progressPercent = if (total > 0) (completed.toFloat() / total * 100).toInt() else 0

    val lightBlueBg = Color(0xFFDBE2F9)
    val deepNavy = Color(0xFF001B3F)
    val accentBlue = Color(0xFF3F5F90)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .background(lightBlueBg, shape = RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Canvas(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(160.dp)
                .offset(x = 24.dp, y = 24.dp)
        ) {
            drawCircle(
                color = deepNavy.copy(alpha = 0.08f),
                radius = 70.dp.toPx(),
                style = Stroke(width = 16.dp.toPx())
            )
            drawArc(
                color = deepNavy.copy(alpha = 0.15f),
                startAngle = -95f,
                sweepAngle = progressPercent.toFloat() / 100f * 360f,
                useCenter = false,
                style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Daily Activity",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = deepNavy
                )
                Text(
                    text = "$progressPercent%",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = deepNavy,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Text(
                    text = if (progressPercent >= 100) "Goal achieved! Outstanding job! 🎉" else "$completed of $total goals completed",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = accentBlue,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                goals.take(2).forEach { goal ->
                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.6f), shape = RoundedCornerShape(50.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = goal.title,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = deepNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 80.dp)
                        )
                    }
                }
                if (goals.size > 2) {
                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.6f), shape = RoundedCornerShape(50.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "+${goals.size - 2} more",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = deepNavy
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatsOverviewHorizontal(goals: List<FitnessGoal>) {
    val total = goals.size
    val completed = goals.count { it.isCompleted }
    val progressPercent = if (total > 0) (completed.toFloat() / total * 100).toInt() else 0

    val lightBlueBg = Color(0xFFDBE2F9)
    val deepNavy = Color(0xFF001B3F)
    val accentBlue = Color(0xFF3F5F90)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .background(lightBlueBg, shape = RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Canvas(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(110.dp)
                .offset(x = 10.dp, y = 10.dp)
        ) {
            drawCircle(
                color = deepNavy.copy(alpha = 0.08f),
                radius = 45.dp.toPx(),
                style = Stroke(width = 12.dp.toPx())
            )
            drawArc(
                color = deepNavy.copy(alpha = 0.15f),
                startAngle = -95f,
                sweepAngle = progressPercent.toFloat() / 100f * 360f,
                useCenter = false,
                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Daily Activity",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = deepNavy
                )
                Text(
                    text = "$progressPercent%",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = deepNavy,
                    modifier = Modifier.padding(top = 1.dp)
                )
                Text(
                    text = "$completed completed, ${total - completed} active",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = accentBlue
                )
            }
        }
    }
}

@Composable
fun ProgressCircle(
    percentage: Float, // 0f to 1f
    categoryColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sizeMin = size.minDimension
            val strokeWidthVal = sizeMin * 0.12f
            val radius = (sizeMin - strokeWidthVal) / 2
            
            // Draw background circle
            drawCircle(
                color = Color(0xFF334155),
                radius = radius,
                style = Stroke(width = strokeWidthVal)
            )
            
            // Draw progress arc
            drawArc(
                color = categoryColor,
                startAngle = -90f,
                sweepAngle = percentage.coerceIn(0f, 1f) * 360f,
                useCenter = false,
                style = Stroke(width = strokeWidthVal, cap = StrokeCap.Round)
            )
        }
        Text(
            text = String.format("%d%%", (percentage.coerceIn(0f, 1f) * 100).toInt()),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
    }
}

@Composable
fun ProgressCircleLight(
    percentage: Float, // 0f to 1f
    categoryColor: Color,
    centerTextColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
            val sizeMin = size.minDimension
            val strokeWidthVal = sizeMin * 0.12f
            val radius = (sizeMin - strokeWidthVal) / 2
            
            // Draw background circle using subtle light gray/white
            drawCircle(
                color = Color(0xFFE2E2E6).copy(alpha = 0.5f),
                radius = radius,
                style = Stroke(width = strokeWidthVal)
            )
            
            // Draw progress arc
            drawArc(
                color = categoryColor,
                startAngle = -90f,
                sweepAngle = percentage.coerceIn(0f, 1f) * 360f,
                useCenter = false,
                style = Stroke(width = strokeWidthVal, cap = StrokeCap.Round)
            )
        }
        Text(
            text = String.format("%d%%", (percentage.coerceIn(0f, 1f) * 100).toInt()),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = centerTextColor
        )
    }
}

// --- Goal details card ---
@Composable
fun GoalItemCard(
    goal: FitnessGoal,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val highlightBorder = Color(0xFF3F5F90)
    val defaultBorder = Color(0xFFE2E2E6)

    val progressFraction = if (goal.targetValue > 0.0) {
        if (goal.category == "Weight") {
            // For weight, progress might represent the decrease or increase (let's show closer to completion)
            if (goal.isCompleted) 1f
            else {
                // Approximate representation based on completion
                val percent = if (goal.currentValue == 0.0) 0f else (goal.targetValue / goal.currentValue).toFloat()
                percent.coerceIn(0f, 1f)
            }
        } else {
            (goal.currentValue / goal.targetValue).toFloat().coerceIn(0f, 1f)
        }
    } else 0f

    val (bgColor, themeColor, textOnBg) = when (goal.category) {
        "Cardio" -> Triple(Color(0xFFFFF2EB), Color(0xFFF97316), Color(0xFF7C2D12))  // Peach, orange, deep brown
        "Strength" -> Triple(Color(0xFFE2EBF9), Color(0xFF3F5F90), Color(0xFF001B3F)) // Light blue, accent blue, deep blue
        "Weight" -> Triple(Color(0xFFF9DBE2), Color(0xFF903F5F), Color(0xFF5C1B37))   // Rose, deep rose, wine
        else -> Triple(Color(0xFFE6F4EA), Color(0xFF10B981), Color(0xFF064E3B))       // Mint, green, deep green
    }

    val emoji = when (goal.category) {
        "Cardio" -> "🏃"
        "Strength" -> "🏋️"
        "Weight" -> "⚖️"
        else -> "⏱️"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor, shape = RoundedCornerShape(20.dp))
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) highlightBorder else defaultBorder,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(16.dp)
            .testTag("goal_card_${goal.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left progress ring with white background inside the ring
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(Color.White, shape = RoundedCornerShape(27.dp)),
                contentAlignment = Alignment.Center
            ) {
                ProgressCircleLight(
                    percentage = progressFraction,
                    categoryColor = themeColor,
                    centerTextColor = textOnBg,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Center details
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(emoji, fontSize = 14.sp)
                    Text(
                        text = goal.category.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColor,
                        letterSpacing = 0.5.sp
                    )
                }
                Text(
                    text = goal.title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = textOnBg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${goal.currentValue} / ${goal.targetValue} ${goal.unit}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = textOnBg.copy(alpha = 0.7f)
                )
            }

            // Right completion indicator
            if (goal.isCompleted) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(Color.White, shape = RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Completed",
                        tint = themeColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// Compact row item card for handheld navigation
@Composable
fun GoalItemCardCompact(
    goal: FitnessGoal,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val highlightBorder = Color(0xFF3F5F90)
    val defaultBorder = Color(0xFFE2E2E6)

    val progressFraction = if (goal.targetValue > 0.0) {
        if (goal.category == "Weight") {
            if (goal.isCompleted) 1f
            else {
                val percent = if (goal.currentValue == 0.0) 0f else (goal.targetValue / goal.currentValue).toFloat()
                percent.coerceIn(0f, 1f)
            }
        } else {
            (goal.currentValue / goal.targetValue).toFloat().coerceIn(0f, 1f)
        }
    } else 0f

    val (bgColor, themeColor, textOnBg) = when (goal.category) {
        "Cardio" -> Triple(Color(0xFFFFF2EB), Color(0xFFF97316), Color(0xFF7C2D12))
        "Strength" -> Triple(Color(0xFFE2EBF9), Color(0xFF3F5F90), Color(0xFF001B3F))
        "Weight" -> Triple(Color(0xFFF9DBE2), Color(0xFF903F5F), Color(0xFF5C1B37))
        else -> Triple(Color(0xFFE6F4EA), Color(0xFF10B981), Color(0xFF064E3B))
    }

    val emoji = when (goal.category) {
        "Cardio" -> "🏃"
        "Strength" -> "🏋️"
        "Weight" -> "⚖️"
        else -> "⏱️"
    }

    Box(
        modifier = Modifier
            .width(160.dp)
            .fillMaxHeight()
            .background(bgColor, shape = RoundedCornerShape(20.dp))
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) highlightBorder else defaultBorder,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(12.dp)
            .testTag("goal_card_compact_${goal.id}")
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(Color.White, shape = RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(emoji, fontSize = 14.sp)
                }

                if (goal.isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Done",
                        tint = themeColor,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Text(
                        text = String.format("%d%%", (progressFraction * 100).toInt()),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColor
                    )
                }
            }

            Column {
                Text(
                    text = goal.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = textOnBg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${goal.currentValue} ${goal.unit}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = textOnBg.copy(alpha = 0.7f)
                )
            }
        }
    }
}

// --- Detail pane / section ---
@Composable
fun DetailSection(
    goal: FitnessGoal,
    logs: List<ProgressLog>,
    onLogClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onDeleteLog: (ProgressLog) -> Unit
) {
    val themeColor = when (goal.category) {
        "Cardio" -> Color(0xFFF97316)
        "Strength" -> Color(0xFF3F5F90)
        "Weight" -> Color(0xFF903F5F)
        else -> Color(0xFF10B981)
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("goal_detail_section")
    ) {
        // Goal header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, shape = RoundedCornerShape(24.dp))
                    .border(1.dp, Color(0xFFE2E2E6), RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = goal.category.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColor,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = goal.title,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.5).sp
                                ),
                                color = Color(0xFF1B1B1F)
                            )
                        }

                        IconButton(
                            onClick = onDeleteClick,
                            modifier = Modifier.testTag("delete_goal_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Track",
                                tint = Color(0xFF94A3B8)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Current Value", fontSize = 11.sp, color = Color(0xFF44464F))
                            Text("${goal.currentValue} ${goal.unit}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B1B1F))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Target goal", fontSize = 11.sp, color = Color(0xFF44464F))
                            Text("${goal.targetValue} ${goal.unit}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = themeColor)
                        }
                    }

                    val dateFormatted = remember(goal.targetDate) {
                        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                        sdf.format(Date(goal.targetDate))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "📅 Target date: $dateFormatted",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = Color(0xFF44464F)
                    )
                }
            }
        }

        // Action controls
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onLogClick,
                    colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("log_progress_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Register Progress", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Integrated line / bar trend chart
        item {
            Column {
                Text(
                    text = "Progress Trend Line",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF1B1B1F),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                ProgressChart(
                    logs = logs,
                    targetValue = goal.targetValue,
                    category = goal.category,
                    unit = goal.unit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .testTag("progress_chart")
                )
            }
        }

        // Progress entries logs history
        item {
            Text(
                text = "Track Logs",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF1B1B1F),
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )
        }

        if (logs.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE2E2E6), RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No logs yet. Hit the 'Register Progress' button above to register metrics!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF44464F),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(logs) { log ->
                LogHistoryItem(log = log, unit = goal.unit, onDelete = { onDeleteLog(log) })
            }
        }
    }
}

// Single log log item card
@Composable
fun LogHistoryItem(
    log: ProgressLog,
    unit: String,
    onDelete: () -> Unit
) {
    val dateString = remember(log.date) {
        val sdf = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault())
        sdf.format(Date(log.date))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE2E2E6), RoundedCornerShape(16.dp))
            .testTag("log_item_${log.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0xFFDBE2F9), shape = RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+${log.value} $unit",
                    color = Color(0xFF001B3F),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dateString,
                    fontSize = 11.sp,
                    color = Color(0xFF44464F)
                )
                if (log.notes.isNotEmpty()) {
                    Text(
                        text = log.notes,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = Color(0xFF1B1B1F)
                    )
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_log_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Delete Log Entry",
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// --- Canvas Graph Composable ---
@Composable
fun ProgressChart(
    logs: List<ProgressLog>,
    targetValue: Double,
    category: String,
    unit: String,
    modifier: Modifier = Modifier
) {
    // Process coordinates
    val points = remember(logs, category) {
        if (logs.isEmpty()) {
            emptyList()
        } else {
            val sortedLogs = logs.sortedBy { it.date }
            if (category == "Weight") {
                sortedLogs.map { it.value }
            } else {
                var sum = 0.0
                sortedLogs.map {
                    sum += it.value
                    sum
                }
            }
        }
    }

    Box(
        modifier = modifier
            .background(Color.White, shape = RoundedCornerShape(24.dp))
            .border(1.dp, Color(0xFFE2E2E6), RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        if (points.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "No data yet",
                    tint = Color(0xFF3F5F90),
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "No logs recorded",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF1B1B1F)
                )
                Text(
                    text = "Logs will render a dynamic progress line",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF44464F)
                )
            }
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                
                val paddingLeft = 110f
                val paddingBottom = 60f
                val paddingTop = 40f
                val paddingRight = 40f
                
                val chartWidth = width - paddingLeft - paddingRight
                val chartHeight = height - paddingTop - paddingBottom
                
                // Calculate scales
                val allValues = points + targetValue
                val maxY = (allValues.maxOrNull() ?: 100.0) * 1.15
                val minY = if (category == "Weight") {
                    val actualMin = allValues.minOrNull() ?: 0.0
                    actualMin * 0.85
                } else {
                    0.0
                }
                
                val yRange = if (maxY == minY) 1.0 else (maxY - minY)
                
                // Draw dynamic Y grid lines and textual tags
                val gridLinesCounts = 4
                for (i in 0..gridLinesCounts) {
                    val fraction = i.toFloat() / gridLinesCounts
                    val yVal = minY + (yRange * fraction)
                    val yPos = height - paddingBottom - (fraction * chartHeight)
                    
                    drawLine(
                        color = Color(0xFFE2E2E6),
                        start = Offset(paddingLeft, yPos),
                        end = Offset(width - paddingRight, yPos),
                        strokeWidth = 1.5f
                    )
                    
                    drawContext.canvas.nativeCanvas.drawText(
                        String.format("%.1f", yVal),
                        15f,
                        yPos + 8f,
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.parseColor("#44464F")
                            textSize = 24f
                            isAntiAlias = true
                        }
                    )
                }

                // Draw X scale bottom labels
                val pointsCount = points.size
                
                // Target Line
                val targetFraction = ((targetValue - minY) / yRange).toFloat()
                val targetYPos = height - paddingBottom - (targetFraction * chartHeight)
                if (targetYPos in paddingTop..(height - paddingBottom)) {
                    drawLine(
                        color = Color(0xFFF97316),
                        start = Offset(paddingLeft, targetYPos),
                        end = Offset(width - paddingRight, targetYPos),
                        strokeWidth = 4f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    )
                    
                    drawContext.canvas.nativeCanvas.drawText(
                        "TARGET: $targetValue $unit",
                        paddingLeft + 15f,
                        targetYPos - 10f,
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.parseColor("#F97316")
                            textSize = 21f
                            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                            isAntiAlias = true
                        }
                    )
                }

                // Coordinates mapper
                val xCoords = FloatArray(pointsCount)
                val yCoords = FloatArray(pointsCount)
                
                for (i in 0 until pointsCount) {
                    val xFraction = if (pointsCount <= 1) 0.5f else i.toFloat() / (pointsCount - 1)
                    xCoords[i] = paddingLeft + (xFraction * chartWidth)
                    
                    val yFraction = ((points[i] - minY) / yRange).toFloat()
                    yCoords[i] = height - paddingBottom - (yFraction * chartHeight)
                }

                // Smooth glow path fill under track line
                if (pointsCount > 1) {
                    val areaPath = Path().apply {
                        moveTo(xCoords[0], height - paddingBottom)
                        for (i in 0 until pointsCount) {
                            lineTo(xCoords[i], yCoords[i])
                        }
                        lineTo(xCoords[pointsCount - 1], height - paddingBottom)
                        close()
                    }
                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF3F5F90).copy(alpha = 0.18f),
                                Color(0xFF3F5F90).copy(alpha = 0.0f)
                            ),
                            startY = paddingTop,
                            endY = height - paddingBottom
                        )
                    )
                }

                // Trend line stroke drawing
                if (pointsCount > 1) {
                    for (i in 0 until pointsCount - 1) {
                        drawLine(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF3F5F90), Color(0xFF10B981))
                            ),
                            start = Offset(xCoords[i], yCoords[i]),
                            end = Offset(xCoords[i + 1], yCoords[i + 1]),
                            strokeWidth = 7f,
                            cap = StrokeCap.Round
                        )
                    }
                } else if (pointsCount == 1) {
                    drawCircle(
                        color = Color(0xFF10B981),
                        radius = 10f,
                        center = Offset(paddingLeft + (chartWidth / 2f), yCoords[0])
                    )
                }

                // Dots at metrics nodes
                for (i in 0 until pointsCount) {
                    drawCircle(
                        color = Color.White,
                        radius = 7f,
                        center = Offset(xCoords[i], yCoords[i])
                    )
                    drawCircle(
                        color = Color(0xFF3F5F90),
                        radius = 11f,
                        center = Offset(xCoords[i], yCoords[i]),
                        style = Stroke(width = 3.5f)
                    )
                }
            }
        }
    }
}

// --- Dialog: Create Goal Dialog ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddGoalDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Double, String, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Cardio") }
    var targetValueText by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("km") }
    var daysText by remember { mutableStateOf("30") }

    var isTitleError by remember { mutableStateOf(false) }
    var isTargetError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .border(1.dp, Color(0xFFE2E2E6), RoundedCornerShape(24.dp))
                .testTag("add_goal_dialog"),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Set Fitness Goal Target",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B1B1F)),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        isTitleError = it.isBlank()
                    },
                    label = { Text("Goal Title (e.g. Morning 5km Run)", color = Color(0xFF44464F)) },
                    isError = isTitleError,
                    placeholder = { Text("Describe your milestone track") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF1B1B1F),
                        unfocusedTextColor = Color(0xFF1B1B1F),
                        focusedBorderColor = Color(0xFF3F5F90),
                        unfocusedBorderColor = Color(0xFFE2E2E6)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_goal_title")
                )

                // Category select
                Text(text = "Milestone Category", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF44464F))
                val categories = listOf("Cardio" to "🏃", "Strength" to "🏋️", "Weight" to "⚖️", "Activity" to "⏱️")
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { (cat, emo) ->
                        val isSel = category == cat
                        val catColor = when (cat) {
                            "Cardio" -> Color(0xFFF97316)
                            "Strength" -> Color(0xFF3F5F90)
                            "Weight" -> Color(0xFF903F5F)
                            else -> Color(0xFF10B981)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (isSel) catColor.copy(alpha = 0.15f) else Color(0xFFF1F1F4),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = if (isSel) catColor else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    category = cat
                                    // Autofill normal metrics unit
                                    unit = when (cat) {
                                        "Cardio" -> "km"
                                        "Strength" -> "reps"
                                        "Weight" -> "kg"
                                        else -> "mins"
                                    }
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(emo, fontSize = 18.sp)
                                Text(cat, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSel) catColor else Color(0xFF44464F))
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = targetValueText,
                        onValueChange = {
                            targetValueText = it
                            isTargetError = it.toDoubleOrNull() == null
                        },
                        label = { Text("Target Qty", color = Color(0xFF44464F)) },
                        isError = isTargetError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        placeholder = { Text("e.g. 50") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF1B1B1F),
                            unfocusedTextColor = Color(0xFF1B1B1F),
                            focusedBorderColor = Color(0xFF3F5F90),
                            unfocusedBorderColor = Color(0xFFE2E2E6)
                        ),
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("input_goal_target_value")
                    )

                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit", color = Color(0xFF44464F)) },
                        placeholder = { Text("km") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF1B1B1F),
                            unfocusedTextColor = Color(0xFF1B1B1F),
                            focusedBorderColor = Color(0xFF3F5F90),
                            unfocusedBorderColor = Color(0xFFE2E2E6)
                        ),
                        modifier = Modifier
                            .weight(0.8f)
                            .testTag("input_goal_unit")
                    )
                }

                OutlinedTextField(
                    value = daysText,
                    onValueChange = { daysText = it },
                    label = { Text("Target Duration (Days)", color = Color(0xFF44464F)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    placeholder = { Text("30") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF1B1B1F),
                        unfocusedTextColor = Color(0xFF1B1B1F),
                        focusedBorderColor = Color(0xFF3F5F90),
                        unfocusedBorderColor = Color(0xFFE2E2E6)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_goal_duration")
                )

                // Bottom actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color(0xFF3F5F90), fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            val targetVal = targetValueText.toDoubleOrNull()
                            val days = daysText.toIntOrNull() ?: 30
                            
                            isTitleError = title.isBlank()
                            isTargetError = targetVal == null

                            if (title.isNotBlank() && targetVal != null) {
                                onConfirm(title, category, targetVal, unit, days)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F5F90)),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier.testTag("confirm_add_goal_button")
                    ) {
                        Text("Add Track", color = Color.White)
                    }
                }
            }
        }
    }
}

// --- Dialog: Log Progress Progress Dialog ---
@Composable
fun LogProgressDialog(
    goal: FitnessGoal,
    onDismiss: () -> Unit,
    onConfirm: (Double, String) -> Unit
) {
    var loggedValueText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var isValueError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .border(1.dp, Color(0xFFE2E2E6), RoundedCornerShape(24.dp))
                .testTag("log_progress_dialog"),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Add Progress Entry",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B1B1F))
                )

                Text(
                    text = "Register details for '${goal.title}'",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = Color(0xFF44464F)
                )

                OutlinedTextField(
                    value = loggedValueText,
                    onValueChange = {
                        loggedValueText = it
                        isValueError = it.toDoubleOrNull() == null
                    },
                    label = { Text("Progress quantity (${goal.unit})", color = Color(0xFF44464F)) },
                    isError = isValueError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF1B1B1F),
                        unfocusedTextColor = Color(0xFF1B1B1F),
                        focusedBorderColor = Color(0xFF3F5F90),
                        unfocusedBorderColor = Color(0xFFE2E2E6)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_log_value")
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (e.g., Felt strong!)", color = Color(0xFF44464F)) },
                    placeholder = { Text("How was your performance?") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF1B1B1F),
                        unfocusedTextColor = Color(0xFF1B1B1F),
                        focusedBorderColor = Color(0xFF3F5F90),
                        unfocusedBorderColor = Color(0xFFE2E2E6)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_log_notes")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color(0xFF3F5F90), fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            val value = loggedValueText.toDoubleOrNull()
                            isValueError = value == null

                            if (value != null) {
                                onConfirm(value, notes)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F5F90)),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier.testTag("confirm_log_button")
                    ) {
                        Text("Register", color = Color.White)
                    }
                }
            }
        }
    }
}
