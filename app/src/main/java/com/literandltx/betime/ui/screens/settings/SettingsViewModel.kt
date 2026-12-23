package com.literandltx.betime.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.literandltx.betime.data.preferences.AppThemeMode
import com.literandltx.betime.data.preferences.SettingsPreferences
import com.literandltx.betime.util.constants.STOP_TIMEOUT_MILLIS
import com.literandltx.betime.util.notification.Notifier
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsPreferences: SettingsPreferences,
    val notifier: Notifier
) : ViewModel() {

    val themeMode: StateFlow<AppThemeMode> = settingsPreferences.themeModeFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = AppThemeMode.DARK
        )

    val isAlertBannerEnabled: StateFlow<Boolean> = settingsPreferences.alertBannerEnabledFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = SettingsPreferences.DEFAULT_ALERT_BANNER_ENABLED
        )

    val isAlertSoundEnabled: StateFlow<Boolean> = settingsPreferences.alertSoundEnabledFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = SettingsPreferences.DEFAULT_ALERT_SOUND_ENABLED
        )

    val isAlertVibrationEnabled: StateFlow<Boolean> = settingsPreferences.alertVibrationEnabledFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = SettingsPreferences.DEFAULT_ALERT_VIBRATION_ENABLED
        )

    val isBottomNavEnabled: StateFlow<Boolean> = settingsPreferences.bottomNavEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), true)

    val isBottomTimerButtonEnabled: StateFlow<Boolean> = settingsPreferences.bottomTimerButtonEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), true)

    val isBottomLabelButtonEnabled: StateFlow<Boolean> = settingsPreferences.bottomLabelButtonEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), true)

    val isLogsFabEnabled: StateFlow<Boolean> = settingsPreferences.logsFabEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), false)

    val isTimerDotEnabled: StateFlow<Boolean> = settingsPreferences.timerDotEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), true)

    val isTimerHintsEnabled: StateFlow<Boolean> = settingsPreferences.timerHintsEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), true)

    val isTimerStartIconEnabled: StateFlow<Boolean> = settingsPreferences.timerStartIconEnabledFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = SettingsPreferences.DEFAULT_TIMER_START_ICON_ENABLED
        )

    val isTimerDoubleClickEnabled: StateFlow<Boolean> = settingsPreferences.timerDoubleClickEnabledFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = SettingsPreferences.DEFAULT_TIMER_DOUBLE_CLICK_ENABLED
        )

    val isTimerSwipeBottomEnabled: StateFlow<Boolean> = settingsPreferences.timerSwipeBottomEnabledFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = SettingsPreferences.DEFAULT_TIMER_SWIPE_BOTTOM_ENABLED
        )

    fun setAlertBannerEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsPreferences.setAlertBannerEnabled(enabled) }
    }

    fun setAlertSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsPreferences.setAlertSoundEnabled(enabled) }
    }

    fun setAlertVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsPreferences.setAlertVibrationEnabled(enabled) }
    }

    fun setTimerStartIconEnabled(enabled: Boolean) = viewModelScope.launch { settingsPreferences.setTimerStartIconEnabled(enabled) }
    fun setTimerDoubleClickEnabled(enabled: Boolean) = viewModelScope.launch { settingsPreferences.setTimerDoubleClickEnabled(enabled) }
    fun setTimerSwipeBottomEnabled(enabled: Boolean) = viewModelScope.launch { settingsPreferences.setTimerSwipeBottomEnabled(enabled) }
    fun setThemeMode(mode: AppThemeMode) = viewModelScope.launch { settingsPreferences.setThemeMode(mode) }
    fun setBottomNavEnabled(enabled: Boolean) = viewModelScope.launch { settingsPreferences.setBottomNavEnabled(enabled) }
    fun setBottomTimerButtonEnabled(enabled: Boolean) = viewModelScope.launch { settingsPreferences.setBottomTimerButtonEnabled(enabled) }
    fun setBottomLabelButtonEnabled(enabled: Boolean) = viewModelScope.launch { settingsPreferences.setBottomLabelButtonEnabled(enabled) }
    fun setLogsFabEnabled(enabled: Boolean) = viewModelScope.launch { settingsPreferences.setLogsFabEnabled(enabled) }
    fun setTimerDotEnabled(enabled: Boolean) = viewModelScope.launch { settingsPreferences.setTimerDotEnabled(enabled) }
    fun setTimerHintsEnabled(enabled: Boolean) = viewModelScope.launch { settingsPreferences.setTimerHintsEnabled(enabled) }
}
