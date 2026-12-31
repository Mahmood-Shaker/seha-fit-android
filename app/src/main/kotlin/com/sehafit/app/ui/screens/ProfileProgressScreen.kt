package com.sehafit.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sehafit.app.model.ActivityLevel
import com.sehafit.app.model.AppThemePreset
import com.sehafit.app.model.FitnessGoal
import com.sehafit.app.model.Gender
import com.sehafit.app.model.ThemeAppearanceMode
import com.sehafit.app.model.UserProfile
import com.sehafit.app.model.WeightEntry
import com.sehafit.app.ui.SehaFitUiState
import com.sehafit.app.ui.components.ThemeSelectorContent

@Composable
fun ProfileProgressScreen(
    uiState: SehaFitUiState,
    onSaveProfile: (UserProfile, Boolean) -> Unit,
    onLogWeight: (Double) -> Unit,
    onSelectThemePreset: (AppThemePreset) -> Unit,
    onSelectAppearanceMode: (ThemeAppearanceMode) -> Unit
) {
    val profile = uiState.state.profile
    val targets = uiState.targets

    var name by remember(profile) { mutableStateOf(profile.name) }
    var gender by remember(profile) { mutableStateOf(profile.gender) }
    var ageText by remember(profile) { mutableStateOf(profile.age.toString()) }
    var heightText by remember(profile) { mutableStateOf(profile.heightCm.toString()) }
    var weightText by remember(profile) { mutableStateOf(profile.weightKg.toString()) }
    var targetWeightText by remember(profile) { mutableStateOf(profile.targetWeightKg.toString()) }
    var activityLevel by remember(profile) { mutableStateOf(profile.activityLevel) }
    var goal by remember(profile) { mutableStateOf(profile.goal) }
    var regenerateMeals by remember { mutableStateOf(true) }
    var showWeightDialog by remember { mutableStateOf(false) }
    var savedMessage by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "الملف الصحي والتقدم",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "تخصيص ثيمات ضعفني، مؤشراتك الحيوية، وتحديث الخطة",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // App Themes & Appearance Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "ثيمات ومظهر التطبيق",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    ThemeSelectorContent(
                        selectedPreset = uiState.state.themePreset,
                        selectedAppearance = uiState.state.appearanceMode,
                        onSelectPreset = onSelectThemePreset,
                        onSelectAppearance = onSelectAppearanceMode
                    )
                }
            }
        }

        // Health KPIs Summary
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricTile(
                    modifier = Modifier.weight(1f),
                    title = "كتلة الجسم BMI",
                    value = "${targets.bmi}",
                    subtitle = targets.bmiCategory
                )
                MetricTile(
                    modifier = Modifier.weight(1f),
                    title = "الأيض BMR",
                    value = "${targets.bmr}",
                    subtitle = "سعرة/يوم"
                )
                MetricTile(
                    modifier = Modifier.weight(1f),
                    title = "الاحتياج TDEE",
                    value = "${targets.tdee}",
                    subtitle = "سعرة/يوم"
                )
            }
        }

        // Weight History Trend Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "منحنى الوزن (${profile.weightKg} كغ)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "الوزن المستهدف: ${profile.targetWeightKg} كغ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(onClick = { showWeightDialog = true }) {
                            Text("تسجيل وزن")
                        }
                    }

                    WeightTrendChart(entries = uiState.state.weightHistory)
                }
            }
        }

        // Profile Editor Form
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "إعدادات الملف والهدف",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; savedMessage = false },
                        label = { Text("الاسم") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Gender.entries.forEach { g ->
                            FilterChip(
                                selected = gender == g,
                                onClick = { gender = g; savedMessage = false },
                                label = { Text(g.arabicLabel) }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { ageText = it.filter(Char::isDigit); savedMessage = false },
                            label = { Text("العمر") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = { heightText = it.filter(Char::isDigit); savedMessage = false },
                            label = { Text("الطول (سم)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { weightText = it; savedMessage = false },
                            label = { Text("الوزن (كغ)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = targetWeightText,
                            onValueChange = { targetWeightText = it; savedMessage = false },
                            label = { Text("الهدف (كغ)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text("مستوى النشاط", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ActivityLevel.entries) { level ->
                            FilterChip(
                                selected = activityLevel == level,
                                onClick = { activityLevel = level; savedMessage = false },
                                label = { Text(level.arabicLabel) }
                            )
                        }
                    }

                    Text("هدف السعرات", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(FitnessGoal.entries) { g ->
                            FilterChip(
                                selected = goal == g,
                                onClick = { goal = g; savedMessage = false },
                                label = { Text(g.arabicLabel) }
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Checkbox(
                            checked = regenerateMeals,
                            onCheckedChange = { regenerateMeals = it }
                        )
                        Text(
                            text = "تحديث كميات جدول النظام الغذائي تلقائياً وفق الهدف الجديد",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val updated = profile.copy(
                                name = name.ifBlank { "المستخدم" },
                                gender = gender,
                                age = (ageText.toIntOrNull() ?: profile.age).coerceIn(14, 95),
                                heightCm = (heightText.toIntOrNull() ?: profile.heightCm).coerceIn(120, 230),
                                weightKg = (weightText.toDoubleOrNull() ?: profile.weightKg).coerceIn(30.0, 250.0),
                                targetWeightKg = (targetWeightText.toDoubleOrNull() ?: profile.targetWeightKg).coerceIn(30.0, 250.0),
                                activityLevel = activityLevel,
                                goal = goal
                            )
                            onSaveProfile(updated, regenerateMeals)
                            savedMessage = true
                        }
                    ) {
                        Text("حفظ وتحديث الخطة")
                    }

                    if (savedMessage) {
                        Text(
                            text = "تم حفظ ملفك وتحديث السعرات المستهدفة بنجاح.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    if (showWeightDialog) {
        var newWeightText by remember { mutableStateOf(profile.weightKg.toString()) }
        AlertDialog(
            onDismissRequest = { showWeightDialog = false },
            title = { Text("تسجيل الوزن الحالي", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newWeightText,
                    onValueChange = { newWeightText = it },
                    label = { Text("الوزن بالكيلوغرام") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        newWeightText.toDoubleOrNull()?.let { onLogWeight(it) }
                        showWeightDialog = false
                    }
                ) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWeightDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
private fun MetricTile(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun WeightTrendChart(entries: List<WeightEntry>) {
    val lineColor = MaterialTheme.colorScheme.primary
    val dotColor = MaterialTheme.colorScheme.tertiary
    val gridColor = MaterialTheme.colorScheme.surfaceVariant

    if (entries.size < 2) {
        Text(
            text = "سجّل قراءتين للوزن على الأقل لعرض المنحنى.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }

    val minW = entries.minOf { it.weightKg } - 1.0
    val maxW = entries.maxOf { it.weightKg } + 1.0
    val range = (maxW - minW).coerceAtLeast(1.0)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        ) {
            val paddingX = 24f
            val paddingY = 16f
            val usableW = (size.width - paddingX * 2).coerceAtLeast(1f)
            val usableH = (size.height - paddingY * 2).coerceAtLeast(1f)

            // Subtle horizontal guides
            repeat(3) { i ->
                val y = paddingY + usableH * (i / 2f)
                drawLine(
                    color = gridColor,
                    start = Offset(paddingX, y),
                    end = Offset(size.width - paddingX, y),
                    strokeWidth = 2f
                )
            }

            val points = entries.mapIndexed { idx, entry ->
                val x = paddingX + (idx.toFloat() / (entries.size - 1)) * usableW
                val norm = ((entry.weightKg - minW) / range).toFloat()
                val y = paddingY + usableH * (1f - norm)
                Offset(x, y)
            }

            val path = Path().apply {
                points.forEachIndexed { idx, pt ->
                    if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                }
            }
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
            points.forEach { pt ->
                drawCircle(color = dotColor, radius = 8f, center = pt)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            entries.forEach { entry ->
                Text(
                    text = "${entry.weightKg}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
