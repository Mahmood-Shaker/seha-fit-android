package com.sehafit.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sehafit.app.ui.screens.AiMealScannerScreen
import com.sehafit.app.ui.screens.CalorieBurnScreen
import com.sehafit.app.ui.screens.DashboardScreen
import com.sehafit.app.ui.screens.DietPlanScreen
import com.sehafit.app.ui.screens.ProfileProgressScreen

private enum class SehaTab(val label: String, val icon: ImageVector) {
    HOME("اليوم", Icons.Rounded.Home),
    DIET("الحمية", Icons.Rounded.RestaurantMenu),
    CAMERA("الكاميرا", Icons.Rounded.CameraAlt),
    WORKOUTS("التمارين", Icons.Rounded.FitnessCenter),
    PROFILE("ملفي", Icons.Rounded.Person)
}

@Composable
fun SehaFitApp(viewModel: SehaFitViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val aiScannerState by viewModel.aiScannerState.collectAsStateWithLifecycle()
    var activeTab by rememberSaveable { mutableStateOf(SehaTab.HOME) }
    var workoutsSection by rememberSaveable { mutableIntStateOf(0) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar {
                    SehaTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (activeTab) {
                    SehaTab.HOME -> DashboardScreen(
                        uiState = uiState,
                        onAddWater = viewModel::addWater,
                        onAddSteps = viewModel::addSteps,
                        onCompleteMeal = viewModel::toggleMealCompleted,
                        onOpenDietTab = { activeTab = SehaTab.DIET },
                        onOpenCameraTab = { activeTab = SehaTab.CAMERA },
                        onOpenPilatesTab = {
                            workoutsSection = 0
                            activeTab = SehaTab.WORKOUTS
                        },
                        onOpenBurnTab = {
                            workoutsSection = 1
                            activeTab = SehaTab.WORKOUTS
                        },
                        onSelectThemePreset = viewModel::updateThemePreset,
                        onSelectAppearanceMode = viewModel::updateAppearanceMode,
                        onResetToday = viewModel::resetTodayCounters
                    )
                    SehaTab.DIET -> DietPlanScreen(
                        uiState = uiState,
                        onSelectDay = viewModel::selectDay,
                        onToggleMeal = viewModel::toggleMealCompleted,
                        onSwapMeal = viewModel::swapMealAlternative,
                        onAddCustomMeal = viewModel::addCustomMeal,
                        onDeleteMeal = viewModel::deleteMeal,
                        onOpenCameraTab = { activeTab = SehaTab.CAMERA }
                    )
                    SehaTab.CAMERA -> AiMealScannerScreen(
                        uiState = uiState,
                        scannerState = aiScannerState,
                        onPhotoReady = viewModel::analyzeMealPhoto,
                        onRetryAnalysis = viewModel::retryLastAnalysis,
                        onClearScanner = viewModel::clearAiScanner,
                        onSaveApiKey = viewModel::saveGeminiApiKey,
                        onAddAnalyzedMeal = viewModel::addCustomMeal,
                        onOpenDashboard = { activeTab = SehaTab.HOME }
                    )
                    SehaTab.WORKOUTS -> CalorieBurnScreen(
                        uiState = uiState,
                        initialSection = workoutsSection,
                        onLogWorkout = viewModel::logWorkout,
                        onDeleteWorkout = viewModel::deleteWorkout,
                        onTogglePilatesExercise = viewModel::togglePilatesExercise,
                        onLogPilatesCourse = viewModel::logPilatesCourseSession,
                        onResetPilatesCourse = viewModel::resetPilatesCourseProgress
                    )
                    SehaTab.PROFILE -> ProfileProgressScreen(
                        uiState = uiState,
                        onSaveProfile = viewModel::updateProfile,
                        onLogWeight = { w -> viewModel.logWeight(w) },
                        onSelectThemePreset = viewModel::updateThemePreset,
                        onSelectAppearanceMode = viewModel::updateAppearanceMode
                    )
                }
            }
        }
    }
}
