package com.jsbv99.gymmate.ui.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jsbv99.gymmate.ui.theme.ThemeMode
import com.jsbv99.gymmate.data.exercises.ExerciseSample

@Composable
fun ConfiguracionRoute(model: ConfiguracionViewModel, onBack: () -> Unit, modifier: Modifier = Modifier, themeMode: ThemeMode = ThemeMode.SYSTEM, onThemeChange: (ThemeMode) -> Unit = {}, exerciseCredits: List<ExerciseSample> = emptyList()) {
    val state by model.uiState.collectAsStateWithLifecycle()
    ConfiguracionScreen(
        onBack = onBack,
        state = state,
        onRemindersChange = model::setReminders,
        onSoundChange = model::setSound,
        onUnitChange = model::setUnit,
        onRestChange = model::setRestSeconds,
        onReset = model::reset,
        themeMode = themeMode,
        onThemeChange = onThemeChange,
        exerciseCredits = exerciseCredits,
        modifier = modifier
    )
}
