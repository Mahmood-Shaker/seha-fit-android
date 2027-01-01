package com.sehafit.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sehafit.app.model.AppThemePreset
import com.sehafit.app.model.ThemeAppearanceMode
import com.sehafit.app.ui.SehaFitUiState
import com.sehafit.app.ui.components.ThemePickerDialog
import com.sehafit.app.ui.theme.BurnColor
import com.sehafit.app.ui.theme.CarbsColor
import com.sehafit.app.ui.theme.FatColor
import com.sehafit.app.ui.theme.ProteinColor
import com.sehafit.app.ui.theme.WaterColor

@Composable
fun DashboardScreen(
    uiState: SehaFitUiState,
    onAddWater: (Int) -> Unit,
    onAddSteps: (Int) -> Unit,
    onCompleteMeal: (Int, String) -> Unit,
    onOpenDietTab: () -> Unit,
    onOpenCameraTab: () -> Unit,
    onOpenPilatesTab: () -> Unit,
    onOpenBurnTab: () -> Unit,
    onSelectThemePreset: (AppThemePreset) -> Unit,
    onSelectAppearanceMode: (ThemeAppearanceMode) -> Unit,
    onResetToday: () -> Unit
) {
    val profile = uiState.state.profile
    val targets = uiState.targets
    val nextMeal = uiState.activeDayPlan?.meals?.firstOrNull { !it.isCompleted }
    var showThemeDialog by remember { mutableStateOf(false) }

    if (showThemeDialog) {
        ThemePickerDialog(
            selectedPreset = uiState.state.themePreset,
            selectedAppearance = uiState.state.appearanceMode,
            onSelectPreset = onSelectThemePreset,
            onSelectAppearance = onSelectAppearanceMode,
            onDismiss = { showThemeDialog = false }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "ضعفني • أهلاً ${profile.name}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "هدفك: ${profile.goal.arabicLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    FilledTonalIconButton(onClick = { showThemeDialog = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "تغيير ثيم التطبيق"
                        )
                    }
                    IconButton(onClick = onResetToday) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "تصفير عدادات اليوم"
                        )
                    }
                }
            }
        }

        // Calorie Ring Summary Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    val progress = (uiState.netCalories.toFloat() / targets.dailyCalories.coerceAtLeast(1))
                        .coerceIn(0f, 1f)
                    val trackColor = MaterialTheme.colorScheme.surfaceVariant
                    val activeColor = MaterialTheme.colorScheme.primary

                    Box(
                        modifier = Modifier.size(124.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                            drawArc(
                                color = trackColor,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = stroke
                            )
                            drawArc(
                                color = activeColor,
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                style = stroke
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${uiState.remainingCalories}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "سعرة متبقية",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatRow(label = "الهدف اليومي", value = "${targets.dailyCalories} سعرة")
                        StatRow(label = "المُتناوَل", value = "${uiState.eatenCalories} سعرة", valueColor = CarbsColor)
                        StatRow(label = "المحروق (تمارين + خطوات)", value = "${uiState.totalBurnedCalories} سعرة", valueColor = BurnColor)
                        HorizontalDivider()
                        StatRow(label = "الصافي اليومي", value = "${uiState.netCalories} سعرة", bold = true)
                    }
                }
            }
        }

        // Macros Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MacroCard(
                    modifier = Modifier.weight(1f),
                    title = "بروتين",
                    current = uiState.eatenProtein,
                    goal = targets.proteinGrams,
                    color = ProteinColor
                )
                MacroCard(
                    modifier = Modifier.weight(1f),
                    title = "كربوهيدرات",
                    current = uiState.eatenCarbs,
                    goal = targets.carbsGrams,
                    color = CarbsColor
                )
                MacroCard(
                    modifier = Modifier.weight(1f),
                    title = "دهون صحية",
                    current = uiState.eatenFat,
                    goal = targets.fatGrams,
                    color = FatColor
                )
            }
        }

        // Water & Steps Trackers
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Water Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.LocalDrink, contentDescription = null, tint = WaterColor, modifier = Modifier.size(18.dp))
                            Text("الماء اليومي", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        }
                        val waterLiters = String.format("%.2f", uiState.state.waterMl / 1000.0)
                        val goalLiters = String.format("%.1f", profile.dailyWaterGoalMl / 1000.0)
                        Text(
                            text = "$waterLiters / $goalLiters لتر",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        LinearProgressIndicator(
                            progress = { (uiState.state.waterMl.toFloat() / profile.dailyWaterGoalMl.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = WaterColor
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilledTonalIconButton(
                                onClick = { onAddWater(-250) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "إنقاص كوب")
                            }
                            FilledTonalButton(
                                onClick = { onAddWater(250) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text("كوب", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                // Steps Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.DirectionsWalk, contentDescription = null, tint = BurnColor, modifier = Modifier.size(18.dp))
                            Text("الخطوات", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        }
                        Text(
                            text = "${uiState.state.steps} / ${profile.dailyStepsGoal}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        LinearProgressIndicator(
                            progress = { (uiState.state.steps.toFloat() / profile.dailyStepsGoal.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = BurnColor
                        )
                        FilledTonalButton(
                            onClick = { onAddSteps(1000) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("+ 1,000 خطوة", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // AI Camera Quick Launch Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "حساب السعرات بالكاميرا (AI)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Text(
                            text = "صوّر وجبتك لحساب السعرات والماكروز فوراً وإضافتها ليومك",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                        )
                    }
                    Button(onClick = onOpenCameraTab) {
                        Text("صوّر الآن")
                    }
                }
            }
        }

        // Pilates & Diastasis Core Courses Card
        item {
            val totalPilates = uiState.pilatesCourses.sumOf { it.exercises.size }.coerceAtLeast(1)
            val donePilates = uiState.pilatesCourses.sumOf { c ->
                c.exercises.count { it.id in uiState.state.completedPilatesExerciseIds }
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.SelfImprovement,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "كورسات البيلاتس والانفصال العضلي",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                        Text(
                            text = "4 مستويات مخصصة لأجهزتك المنزلية • التقدم: $donePilates / $totalPilates تمرين",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.88f)
                        )
                    }
                    FilledTonalButton(onClick = onOpenPilatesTab) {
                        Text("ابدأ")
                    }
                }
            }
        }

        // Next Planned Meal Shortcut Card
        item {
            val activeDay = uiState.activeDayPlan
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Restaurant,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "الوجبة القادمة (${activeDay?.dayName.orEmpty()})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    if (nextMeal != null && activeDay != null) {
                        Text(
                            text = "${nextMeal.slot.arabicLabel}: ${nextMeal.name}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${nextMeal.calories} سعرة • بروتين ${nextMeal.proteinGrams}غ • كربوهيدرات ${nextMeal.carbsGrams}غ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onCompleteMeal(activeDay.dayIndex, nextMeal.id) }
                            ) {
                                Text("تم تناولها")
                            }
                            OutlinedButton(onClick = onOpenDietTab) {
                                Text("عرض الجدول")
                            }
                        }
                    } else {
                        Text(
                            text = "ممتاز! أنجزت جميع وجبات جدول اليوم.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        OutlinedButton(onClick = onOpenDietTab) {
                            Text("استعراض بقية الأسبوع")
                        }
                    }
                }
            }
        }

        // Quick Burn Shortcut
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = BurnColor)
                            Text("حرق السعرات اليوم", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "التمارين: ${uiState.workoutCaloriesBurned} سعرة • المشي: ${uiState.stepsCaloriesBurned} سعرة",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AssistChip(
                        onClick = onOpenBurnTab,
                        label = { Text("سجّل تمرين") }
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun StatRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
            color = valueColor
        )
    }
}

@Composable
private fun MacroCard(
    modifier: Modifier = Modifier,
    title: String,
    current: Int,
    goal: Int,
    color: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$current / ${goal}غ",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )
            LinearProgressIndicator(
                progress = { (current.toFloat() / goal.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = color
            )
        }
    }
}
