package com.literandltx.betime.ui.screens.home

import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.literandltx.betime.data.model.ActivePreset
import com.literandltx.betime.data.model.ActivePresetWithDetails
import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.data.model.TimerOption
import com.literandltx.betime.data.model.TimerRecord
import com.literandltx.betime.data.repository.ActivePresetRepository
import com.literandltx.betime.data.repository.LabelsRepository
import com.literandltx.betime.data.repository.TimerOptionsRepository
import com.literandltx.betime.data.repository.TimerRecordRepository
import com.literandltx.betime.util.DEFAULT_INITIAL_TIME_SECONDS
import com.literandltx.betime.util.SECONDS_PER_MINUTE
import com.literandltx.betime.util.TimerConstants
import com.literandltx.betime.util.notification.Notifier
import com.literandltx.betime.util.notification.TimerActionBridge
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.math.ceil
import kotlin.time.Duration.Companion.milliseconds

private const val TAG = "HomeViewModel"
private const val FOCUS_MODE_AFTER_SECONDS = 2 * SECONDS_PER_MINUTE
//private const val FOCUS_MODE_AFTER_SECONDS = 10

data class HomeUiState(
    val labelList: List<LabelWithColor> = emptyList(),
    val timerOptions: List<TimerOption> = emptyList(),
    val activePreset: ActivePresetWithDetails? = null
)

data class TimerUiState(
    val totalSeconds: Int = DEFAULT_INITIAL_TIME_SECONDS,
    val timeLeft: Int = DEFAULT_INITIAL_TIME_SECONDS,
    val isRunning: Boolean = false,
    val isCustomSession: Boolean = false
)

class HomeViewModel(
    labelsRepository: LabelsRepository,
    timerOptionsRepository: TimerOptionsRepository,
    private val activePresetRepository: ActivePresetRepository,
    private val timerRecordRepository: TimerRecordRepository,
    private val notifier: Notifier
) : ViewModel() {

    private var wasBackgrounded = false

    val homeUiState: StateFlow<HomeUiState> = combine(
        labelsRepository.observeAllLabelsWithColor(),
        timerOptionsRepository.observeAllTimerOptions(),
        activePresetRepository.observeActivePresetWithDetails()
    ) { labels, options, activePreset ->
        Log.d(TAG, "State updated: ${labels.size} labels, ${options.size} options")

        HomeUiState(
            labelList = labels,
            timerOptions = options,
            activePreset = activePreset
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(TimerConstants.SUBSCRIPTION_STOP_TIMEOUT_MS),
        initialValue = HomeUiState()
    )

    private val _timerState = MutableStateFlow(TimerUiState())
    val timerState: StateFlow<TimerUiState> = _timerState.asStateFlow()

    private val _isFocusMode = MutableStateFlow(false)
    /** True after FOCUS_MODE_AFTER_SECONDS of continuous running since the last start/resume. */
    val isFocusMode: StateFlow<Boolean> = _isFocusMode.asStateFlow()

    private var focusModeJob: Job? = null
    private var timerJob: Job? = null
    private var timerDeadline: Long? = null
    private var remainingMillisOnPause: Long? = null

    init {
        TimerActionBridge.onToggle = { toggleTimer() }
        TimerActionBridge.onAddMinute = { addMinute() }
        TimerActionBridge.onFinish = { finishCurrentSession() }
    }

    private fun activeLabel(): LabelWithColor? = homeUiState.value.activePreset?.label

    private fun syncNotificationState(state: TimerUiState = _timerState.value) {
        val isSessionActive = state.isRunning || state.isCustomSession || state.timeLeft < state.totalSeconds

        if (!isSessionActive) {
            notifier.stopLiveTimerNotification()
            return
        }

        notifier.syncLiveTimerNotification(
            timeLeftSeconds = state.timeLeft,
            isRunning = state.isRunning,
            label = activeLabel()
        )
    }

    fun updateTimerDuration(duration: Int) {
        if (duration <= 0) return

        val currentState = _timerState.value

        if (currentState.isRunning || currentState.isCustomSession) {
            return
        }

        if (currentState.totalSeconds == duration) {
            return
        }

        clearTimerRunState()

        _timerState.value = TimerUiState(
            totalSeconds = duration,
            timeLeft = duration,
            isRunning = false,
            isCustomSession = false
        )
        notifier.stopLiveTimerNotification()
        Log.d(TAG, "Timer duration updated to preset: ${duration}s")
    }

    fun toggleTimer() {
        if (_timerState.value.isRunning) {
            pauseTimer()
        } else {
            startTimer()
        }
    }

    private fun startTimer() {
        val currentState = _timerState.value
        if (currentState.timeLeft <= 0) return

        val pausedMillis = remainingMillisOnPause
        val resumeMillis: Long
        val initialDisplaySeconds: Int

        if (pausedMillis != null) {
            resumeMillis = pausedMillis
            initialDisplaySeconds = ceil(resumeMillis / 1000.0).toInt().coerceAtLeast(0)
        } else {
            initialDisplaySeconds = (currentState.timeLeft - 1).coerceAtLeast(0)
            resumeMillis = initialDisplaySeconds * 1000L
        }

        remainingMillisOnPause = null
        timerDeadline = SystemClock.elapsedRealtime() + resumeMillis

        val startedState = currentState.copy(
            timeLeft = initialDisplaySeconds,
            isRunning = true
        )
        _timerState.value = startedState
        syncNotificationState(startedState)

        if (resumeMillis <= 0L) {
            finishTimer()
            return
        }

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val currentDeadline = timerDeadline ?: break

                val remainingMillis = (currentDeadline - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                val remainingSeconds = ceil(remainingMillis / 1000.0).toInt()

                if (remainingMillis <= 0L) {
                    finishTimer()
                    break
                }

                if (_timerState.value.timeLeft != remainingSeconds) {
                    _timerState.value = _timerState.value.copy(
                        timeLeft = remainingSeconds
                    )
                }

                delay(TimerConstants.TIMER_TICK_INTERVAL_MS.milliseconds)
            }
        }

        scheduleFocusMode()

        Log.d(TAG, "Timer started with ${initialDisplaySeconds}s left")
    }

    private fun pauseTimer() {
        val deadline = timerDeadline ?: return
        val remainingMillis = (deadline - SystemClock.elapsedRealtime()).coerceAtLeast(0L)

        cancelFocusMode()
        timerJob?.cancel()
        timerJob = null
        timerDeadline = null
        remainingMillisOnPause = remainingMillis

        val remainingSeconds = ceil(remainingMillis / 1000.0).toInt()

        if (remainingMillis <= 0L) {
            finishTimer()
            return
        }

        val pausedState = _timerState.value.copy(
            timeLeft = remainingSeconds,
            isRunning = false
        )
        _timerState.value = pausedState
        syncNotificationState(pausedState)

        Log.d(TAG, "Timer paused with ${remainingSeconds}s left")
    }

    private fun finishTimer() {
        val completedTime = _timerState.value.totalSeconds

        clearTimerRunState()
        notifier.stopLiveTimerNotification()

        val activeLabelName = homeUiState.value.activePreset?.label?.label?.name
        val presetSeconds = homeUiState.value.activePreset?.timerOption?.value?.times(SECONDS_PER_MINUTE)
            ?: DEFAULT_INITIAL_TIME_SECONDS

        _timerState.value = TimerUiState(
            totalSeconds = presetSeconds,
            timeLeft = presetSeconds,
            isRunning = false,
            isCustomSession = false
        )

        Log.d(TAG, "Timer finished: ${completedTime}s completed")
        if (completedTime > 0) {
            insert(completedTime)
            notifier.notifyTimerFinished(
                title = activeLabelName?.let { "$it session complete" } ?: "Session complete",
            )
        }
    }

    fun resetTimer() {
        clearTimerRunState()
        notifier.stopLiveTimerNotification()

        val presetSeconds = homeUiState.value.activePreset?.timerOption?.value?.times(SECONDS_PER_MINUTE)
            ?: DEFAULT_INITIAL_TIME_SECONDS

        _timerState.value = TimerUiState(
            totalSeconds = presetSeconds,
            timeLeft = presetSeconds,
            isRunning = false,
            isCustomSession = false
        )

        Log.d(TAG, "Timer reset cleanly to preset duration: ${presetSeconds}s")
    }

    fun addMinute() {
        val currentState = _timerState.value
        val newTotal = currentState.totalSeconds + SECONDS_PER_MINUTE
        val newTimeLeft = currentState.timeLeft + SECONDS_PER_MINUTE

        if (currentState.isRunning && timerDeadline != null) {
            timerDeadline = timerDeadline!! + TimerConstants.MILLISECONDS_PER_MINUTE
        } else {
            val baseMillis = remainingMillisOnPause ?: (currentState.timeLeft * 1000L)
            remainingMillisOnPause = baseMillis + TimerConstants.MILLISECONDS_PER_MINUTE
        }

        val updatedState = currentState.copy(
            totalSeconds = newTotal,
            timeLeft = newTimeLeft,
            isCustomSession = true
        )
        _timerState.value = updatedState
        syncNotificationState(updatedState)
        Log.d(TAG, "Added 1 minute: newTimeLeft=${newTimeLeft}s, newTotal=${newTotal}s")
    }

    fun finishCurrentSession() {
        val currentState = _timerState.value
        val elapsedActiveTime = currentState.totalSeconds - currentState.timeLeft

        clearTimerRunState()
        notifier.stopLiveTimerNotification()

        val presetSeconds = homeUiState.value.activePreset?.timerOption?.value?.times(SECONDS_PER_MINUTE)
            ?: DEFAULT_INITIAL_TIME_SECONDS

        _timerState.value = TimerUiState(
            totalSeconds = presetSeconds,
            timeLeft = presetSeconds,
            isRunning = false,
            isCustomSession = false
        )

        if (elapsedActiveTime > 0) {
            insert(elapsedActiveTime)
            Log.d(TAG, "Session finished manually. Saved exactly: ${elapsedActiveTime}s")
        }
    }

    fun setAsActive(label: Label) {
        viewModelScope.launch {
            val currentPreset =
                activePresetRepository.getActivePresetWithDetails()?.activePreset
                    ?: ActivePreset()

            activePresetRepository.setActivePreset(
                currentPreset.copy(labelId = label.id)
            )
            syncNotificationState()
            Log.d(TAG, "Active label set: ${label.name} (id=${label.id})")
        }
    }

    fun setAsActive(timerOption: TimerOption) {
        viewModelScope.launch {
            val currentPreset =
                activePresetRepository.getActivePresetWithDetails()?.activePreset
                    ?: ActivePreset()

//            clearTimerRunState()
//            notifier.stopLiveTimerNotification()
//            _timerState.value = _timerState.value.copy(isCustomSession = false)

            activePresetRepository.setActivePreset(
                currentPreset.copy(timerOptionId = timerOption.id)
            )
            Log.d(TAG, "Active option set: ${timerOption.value}m (id=${timerOption.id})")
        }
    }

    fun insert(
        value: Int,
        startTimestamp: Long = System.currentTimeMillis() - (value * 1000L)
    ) {
        viewModelScope.launch {
            val currentLabelId =
                activePresetRepository.getActivePresetWithDetails()
                    ?.activePreset?.labelId

            val record = TimerRecord(
                value = value,
                startTimestamp = startTimestamp,
                labelId = currentLabelId
            )

            timerRecordRepository.insert(record)
            Log.d(TAG, "Record saved: value=${value}s, labelId=$currentLabelId")
        }
    }

    fun onAppBackgrounded() {
        wasBackgrounded = true
        syncNotificationState()
        Log.d(TAG, "App moved to background. Timer continues running.")
    }

    fun onAppForegrounded() {
        wasBackgrounded = false
        val deadline = timerDeadline

        if (_timerState.value.isRunning && deadline != null) {
            val remainingMillis = (deadline - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
            val remainingSeconds = ceil(remainingMillis / 1000.0).toInt()

            if (remainingMillis <= 0L) {
                finishTimer()
            } else {
                val updated = _timerState.value.copy(timeLeft = remainingSeconds)
                _timerState.value = updated
                syncNotificationState(updated)
            }
        }
        Log.d(TAG, "App returned to foreground.")
    }

    private fun scheduleFocusMode() {
        focusModeJob?.cancel()
        _isFocusMode.value = false
        focusModeJob = viewModelScope.launch {
            delay((FOCUS_MODE_AFTER_SECONDS * 1000L).milliseconds)
            _isFocusMode.value = true
        }
    }

    private fun cancelFocusMode() {
        focusModeJob?.cancel()
        focusModeJob = null
        _isFocusMode.value = false
    }

    private fun clearTimerRunState() {
        cancelFocusMode()
        timerJob?.cancel()
        timerJob = null
        timerDeadline = null
        remainingMillisOnPause = null
    }

    override fun onCleared() {
        val currentState = _timerState.value

        if (currentState.isRunning) {
            val deadline = timerDeadline
            val elapsedTime = if (deadline != null) {
                val remainingMillis = (deadline - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                val remainingSeconds = ceil(remainingMillis / 1000.0).toInt()
                (currentState.totalSeconds - remainingSeconds).coerceAtLeast(0)
            } else {
                0
            }

            if (elapsedTime > 0) {
                runBlocking {
                    val currentLabelId = activePresetRepository.getActivePresetWithDetails()?.activePreset?.labelId
                    val record = TimerRecord(
                        value = elapsedTime,
                        startTimestamp = System.currentTimeMillis() - (elapsedTime * 1000L),
                        labelId = currentLabelId
                    )
                    timerRecordRepository.insert(record)
                }
                Log.d(TAG, "App killed/cleared. Saved elapsed time: ${elapsedTime}s")
            }
        }

        if (TimerActionBridge.onToggle === ::toggleTimer) {
            TimerActionBridge.onToggle = null
            TimerActionBridge.onAddMinute = null
            TimerActionBridge.onFinish = null
        }

        clearTimerRunState()
    }
}
