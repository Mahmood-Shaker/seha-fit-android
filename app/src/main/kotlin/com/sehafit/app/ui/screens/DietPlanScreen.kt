package com.sehafit.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.sehafit.app.model.MealItem
import com.sehafit.app.model.MealSlot
import com.sehafit.app.ui.SehaFitUiState

@Composable
fun DietPlanScreen(
    uiState: SehaFitUiState,
    onSelectDay: (Int) -> Unit,
    onToggleMeal: (Int, String) -> Unit,
    onSwapMeal: (Int, String) -> Unit,
    onAddCustomMeal: (Int, MealSlot, String, Int, Int, Int, Int) -> Unit,
    onDeleteMeal: (Int, String) -> Unit,
    onOpenCameraTab: () -> Unit
) {
    val activeDay = uiState.activeDayPlan
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "جدول النظام الغذائي",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "أنجز وجباتك، بدّلها، أو صوّر وجبتك بالذكاء الاصطناعي",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilledTonalIconButton(onClick = onOpenCameraTab) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = "تصوير وجبة بالذكاء الاصطناعي")
                    }
                    FilledTonalButton(
                        onClick = { showAddDialog = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("إضافة")
                    }
                }
            }
        }

        // 7-day selector
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.state.weeklyPlan) { day ->
                    FilterChip(
                        selected = day.dayIndex == uiState.state.selectedDayIndex,
                        onClick = { onSelectDay(day.dayIndex) },
                        label = { Text(day.dayName) }
                    )
                }
            }
        }

        // Day totals summary
        if (activeDay != null) {
            val plannedCal = activeDay.meals.sumOf { it.calories }
            val completedCal = activeDay.meals.filter { it.isCompleted }.sumOf { it.calories }
            val plannedProtein = activeDay.meals.sumOf { it.proteinGrams }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "إجمالي يوم ${activeDay.dayName}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "المخطط: $plannedCal سعرة • البروتين: ${plannedProtein}غ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Text(
                            text = "$completedCal / $plannedCal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            items(activeDay.meals, key = { it.id }) { meal ->
                MealCard(
                    meal = meal,
                    onToggle = { onToggleMeal(activeDay.dayIndex, meal.id) },
                    onSwap = { onSwapMeal(activeDay.dayIndex, meal.id) },
                    onDelete = { onDeleteMeal(activeDay.dayIndex, meal.id) }
                )
            }
        }
    }

    if (showAddDialog && activeDay != null) {
        AddCustomMealDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { slot, name, calories, protein, carbs, fat ->
                onAddCustomMeal(activeDay.dayIndex, slot, name, calories, protein, carbs, fat)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun MealCard(
    meal: MealItem,
    onToggle: () -> Unit,
    onSwap: () -> Unit,
    onDelete: () -> Unit
) {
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
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Top
                ) {
                    Checkbox(
                        checked = meal.isCompleted,
                        onCheckedChange = { onToggle() }
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${meal.slot.arabicLabel} • ${meal.slot.defaultTime}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = meal.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = if (meal.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                        )
                    }
                }
                Text(
                    text = "${meal.calories} سعرة",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "ب: ${meal.proteinGrams}غ • ك: ${meal.carbsGrams}غ • د: ${meal.fatGrams}غ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (meal.alternativeName.isNotBlank()) {
                        TextButton(onClick = onSwap) {
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("تبديل")
                        }
                    } else {
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "حذف الوجبة",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddCustomMealDialog(
    onDismiss: () -> Unit,
    onConfirm: (MealSlot, String, Int, Int, Int, Int) -> Unit
) {
    var selectedSlot by remember { mutableStateOf(MealSlot.SNACK) }
    var name by remember { mutableStateOf("") }
    var caloriesText by remember { mutableStateOf("250") }
    var proteinText by remember { mutableStateOf("18") }
    var carbsText by remember { mutableStateOf("24") }
    var fatText by remember { mutableStateOf("8") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة وجبة مخصصة", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MealSlot.entries) { slot ->
                        FilterChip(
                            selected = selectedSlot == slot,
                            onClick = { selectedSlot = slot },
                            label = { Text(slot.arabicLabel) }
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("وصف الوجبة") },
                    singleLine = false,
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = caloriesText,
                    onValueChange = { caloriesText = it.filter(Char::isDigit) },
                    label = { Text("السعرات الحرارية") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = proteinText,
                        onValueChange = { proteinText = it.filter(Char::isDigit) },
                        label = { Text("بروتين (غ)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = carbsText,
                        onValueChange = { carbsText = it.filter(Char::isDigit) },
                        label = { Text("كارب (غ)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fatText,
                        onValueChange = { fatText = it.filter(Char::isDigit) },
                        label = { Text("دهون (غ)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cal = caloriesText.toIntOrNull() ?: 0
                    if (name.isNotBlank() && cal > 0) {
                        onConfirm(
                            selectedSlot,
                            name,
                            cal,
                            proteinText.toIntOrNull() ?: 0,
                            carbsText.toIntOrNull() ?: 0,
                            fatText.toIntOrNull() ?: 0
                        )
                    }
                }
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
