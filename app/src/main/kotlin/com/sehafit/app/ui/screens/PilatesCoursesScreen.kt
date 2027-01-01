package com.sehafit.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.sehafit.app.domain.HomeEquipment
import com.sehafit.app.domain.NutritionCalculator
import com.sehafit.app.domain.PilatesCourse
import com.sehafit.app.domain.PilatesCoursesCatalog
import com.sehafit.app.domain.PilatesExercise
import com.sehafit.app.ui.SehaFitUiState
import com.sehafit.app.ui.theme.BurnColor
import kotlinx.coroutines.delay

@Composable
fun PilatesCoursesContent(
    uiState: SehaFitUiState,
    onToggleExercise: (PilatesExercise) -> Unit,
    onLogFullCourseSession: (PilatesCourse) -> Unit,
    onResetCourse: (PilatesCourse) -> Unit
) {
    val courses = uiState.pilatesCourses
    val completedIds = uiState.state.completedPilatesExerciseIds
    val userWeight = uiState.state.profile.weightKg

    var selectedCourseIdx by rememberSaveable { mutableIntStateOf(0) }
    var selectedEquipment by remember { mutableStateOf<HomeEquipment?>(null) }
    var showSafetyDialog by remember { mutableStateOf(false) }
    var loggedCourseBanner by remember { mutableStateOf<String?>(null) }

    val totalExercises = courses.sumOf { it.exercises.size }.coerceAtLeast(1)
    val totalCompleted = courses.sumOf { c -> c.exercises.count { it.id in completedIds } }
    val activeCourse = courses.getOrNull(selectedCourseIdx) ?: courses.first()
    val filteredExercises = if (selectedEquipment == null) {
        activeCourse.exercises
    } else {
        activeCourse.exercises.filter { it.equipment == selectedEquipment }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Overall Progress
        item {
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
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SelfImprovement,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "كورسات البيلاتس والكور والانفصال العضلي",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Text(
                        text = "برنامج منزلي متدرج من 4 مستويات (8 أسابيع) مصمم خصيصاً لأجهزتك: جهاز البيلاتس المنزلي، الأثقال، جهاز المشي، والدراجة الهوائية.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "التقدم الكلي: $totalCompleted / $totalExercises تمرين",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        FilledTonalButton(
                            onClick = { showSafetyDialog = true },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("فحص وأمان الانفصال")
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (totalCompleted.toFloat() / totalExercises).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
            }
        }

        // 4 Course Level Tabs
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(courses.indices.toList()) { idx ->
                    val c = courses[idx]
                    val doneCount = c.exercises.count { it.id in completedIds }
                    FilterChip(
                        selected = idx == selectedCourseIdx,
                        onClick = {
                            selectedCourseIdx = idx
                            loggedCourseBanner = null
                        },
                        label = { Text("المستوى ${c.levelNumber} ($doneCount/${c.exercises.size})") }
                    )
                }
            }
        }

        // Active Course Overview Card
        item {
            val doneInCourse = activeCourse.exercises.count { it.id in completedIds }
            val totalMins = activeCourse.exercises.sumOf { it.estimatedMinutes }
            val totalKcal = activeCourse.exercises.sumOf { ex ->
                NutritionCalculator.calculateBurnedCalories(ex.met, userWeight, ex.estimatedMinutes)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "المستوى ${activeCourse.levelNumber} • ${activeCourse.weeksRange}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$totalMins د • ~$totalKcal سعرة",
                            style = MaterialTheme.typography.labelMedium,
                            color = BurnColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = activeCourse.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = activeCourse.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "التركيز: ${activeCourse.focusGoal}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    LinearProgressIndicator(
                        progress = { (doneInCourse.toFloat() / activeCourse.exercises.size.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                onLogFullCourseSession(activeCourse)
                                loggedCourseBanner = "تم تسجيل جلسة المستوى ${activeCourse.levelNumber} وحساب ~$totalKcal سعرة محروقة!"
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("إكمال الجلسة وتسجيل الحرق")
                        }
                        if (doneInCourse > 0) {
                            OutlinedButton(onClick = {
                                onResetCourse(activeCourse)
                                loggedCourseBanner = null
                            }) {
                                Text("إعادة")
                            }
                        }
                    }

                    if (loggedCourseBanner != null) {
                        Text(
                            text = loggedCourseBanner.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = BurnColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Equipment Filter Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedEquipment == null,
                        onClick = { selectedEquipment = null },
                        label = { Text("كل الأجهزة") }
                    )
                }
                items(HomeEquipment.entries) { eq ->
                    FilterChip(
                        selected = selectedEquipment == eq,
                        onClick = { selectedEquipment = if (selectedEquipment == eq) null else eq },
                        label = { Text(eq.arabicLabel) }
                    )
                }
            }
        }

        if (filteredExercises.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = "لا يوجد تمرين بهذا الجهاز في المستوى ${activeCourse.levelNumber}. اختر \"كل الأجهزة\" أو انتقل لمستوى آخر.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(filteredExercises, key = { it.id }) { exercise ->
                PilatesExerciseCard(
                    exercise = exercise,
                    isCompleted = exercise.id in completedIds,
                    userWeightKg = userWeight,
                    onToggleComplete = { onToggleExercise(exercise) }
                )
            }
        }
    }

    if (showSafetyDialog) {
        DiastasisSafetyDialog(onDismiss = { showSafetyDialog = false })
    }
}

@Composable
private fun PilatesExerciseCard(
    exercise: PilatesExercise,
    isCompleted: Boolean,
    userWeightKg: Double,
    onToggleComplete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var remainingSeconds by remember(exercise.id) { mutableIntStateOf(exercise.timerSeconds) }
    var timerRunning by remember(exercise.id) { mutableStateOf(false) }

    val estBurn = NutritionCalculator.calculateBurnedCalories(
        met = exercise.met,
        weightKg = userWeightKg,
        durationMinutes = exercise.estimatedMinutes
    )

    LaunchedEffect(timerRunning, remainingSeconds) {
        if (timerRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        } else if (remainingSeconds == 0) {
            timerRunning = false
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Checkbox(
                    checked = isCompleted,
                    onCheckedChange = { onToggleComplete() }
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = exercise.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    )
                    Text(
                        text = exercise.setsAndReps,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AssistChip(
                            onClick = { expanded = !expanded },
                            label = { Text(exercise.equipment.arabicLabel, style = MaterialTheme.typography.labelSmall) }
                        )
                        Text(
                            text = "${exercise.estimatedMinutes} د • ~$estBurn سعرة",
                            style = MaterialTheme.typography.labelSmall,
                            color = BurnColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "إخفاء التفاصيل" else "عرض الخطوات والمؤقت"
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider()

                    // Breathing Cue
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Air,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "التنفس الصحيح: ${exercise.breathingCue}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    // Step-by-step instructions
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "خطوات الأداء:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        exercise.instructions.forEachIndexed { idx, step ->
                            Text(
                                text = "${idx + 1}. $step",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Diastasis Safety Tip
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HealthAndSafety,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "أمان الانفصال العضلي: ${exercise.diastasisSafetyNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }

                    // Built-in Countdown Timer Bar
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = if (remainingSeconds == 0) "انتهى الوقت!" else "مؤقت الجولة: ${remainingSeconds}ث",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                FilledTonalButton(
                                    onClick = {
                                        if (remainingSeconds == 0) remainingSeconds = exercise.timerSeconds
                                        timerRunning = !timerRunning
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(if (timerRunning) "إيقاف" else "ابدأ")
                                }
                                IconButton(onClick = {
                                    timerRunning = false
                                    remainingSeconds = exercise.timerSeconds
                                }) {
                                    Icon(Icons.Rounded.Replay, contentDescription = "إعادة المؤقت")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiastasisSafetyDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.HealthAndSafety, contentDescription = null) },
        title = { Text("دليل أمان الانفصال العضلي البطني", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "اختبار الفحص الذاتي بالإصبعين:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                PilatesCoursesCatalog.selfCheckSteps.forEachIndexed { idx, step ->
                    Text(
                        text = "${idx + 1}. $step",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                HorizontalDivider()

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "تمارين يجب تجنّبها أثناء الانفصال:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                PilatesCoursesCatalog.forbiddenMovements.forEach { item ->
                    Text(
                        text = "• $item",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(
                    text = "ملاحظة: في حال وجود ألم حاد أو فتق سري يُنصح باستشارة أخصائي علاج طبيعي قبل التمرين.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("فهمت")
            }
        }
    )
}
