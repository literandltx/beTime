package com.literandltx.betime.ui.screens.preset

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.literandltx.betime.data.model.ActivePreset
import com.literandltx.betime.data.model.ActivePresetWithDetails
import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.data.model.TimerOption
import com.literandltx.betime.data.repository.ActivePresetRepository
import com.literandltx.betime.data.repository.LabelColorsRepository
import com.literandltx.betime.data.repository.LabelsRepository
import com.literandltx.betime.data.repository.TimerOptionsRepository
import com.literandltx.betime.util.STOP_TIMEOUT_MILLIS
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PresetUiState(
    val labelList: List<LabelWithColor> = emptyList(),
    val colorList: List<LabelColor> = emptyList(),
    val timerOptions: List<TimerOption> = emptyList(),
    val activePreset: ActivePresetWithDetails? = null
)

class PresetViewModel(
    private val labelsRepository: LabelsRepository,
    val labelColorsRepository: LabelColorsRepository,
    private val timerOptionsRepository: TimerOptionsRepository,
    private val activePresetRepository: ActivePresetRepository
) : ViewModel() {

    val presetUiState: StateFlow<PresetUiState> = combine(
        labelsRepository.getAllLabelsWithColorStream(),
        labelColorsRepository.getAllColorsStream(),
        timerOptionsRepository.getAllTimerOption(),
        activePresetRepository.observeActivePresetWithDetails()
    ) { labels, colors, options, activePreset ->
        PresetUiState(
            labelList = labels,
            colorList = colors,
            timerOptions = options,
            activePreset = activePreset
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = PresetUiState()
    )

    fun insert(label: Label, color: LabelColor) {
        viewModelScope.launch {
            val siblingCount = presetUiState.value.labelList.count { it.label.parentId == label.parentId }
            val colorId = resolveColorId(color)
            labelsRepository.insertLabel(
                label.copy(
                    colorId = colorId,
                    orderIndex = siblingCount
                )
            )
        }
    }

    fun insert(timerOption: TimerOption) {
        viewModelScope.launch {
            timerOptionsRepository.insert(timerOption)
        }
    }

    fun update(label: Label, color: LabelColor) {
        viewModelScope.launch {
            val colorId = resolveColorId(color)
            labelsRepository.updateLabel(label.copy(colorId = colorId))
        }
    }

    fun update(timerOption: TimerOption) {
        viewModelScope.launch {
            timerOptionsRepository.update(timerOption)
        }
    }

    fun delete(label: LabelWithColor) {
        viewModelScope.launch {
            labelsRepository.deleteLabel(label.label)
        }
    }

    fun delete(timerOption: TimerOption) {
        viewModelScope.launch {
            timerOptionsRepository.delete(timerOption)
        }
    }

    fun setAsActive(label: LabelWithColor) {
        viewModelScope.launch {
            val currentPreset = activePresetRepository.getActivePresetWithDetails()?.activePreset ?: ActivePreset()
            activePresetRepository.setActivePreset(currentPreset.copy(labelId = label.label.id))
        }
    }

    fun setAsArchived(label: LabelWithColor) {
        viewModelScope.launch {
            labelsRepository.archiveLabel(label.label)
        }
    }

    fun setAsActive(timerOption: TimerOption) {
        viewModelScope.launch {
            val currentPreset = activePresetRepository.getActivePresetWithDetails()?.activePreset ?: ActivePreset()
            activePresetRepository.setActivePreset(currentPreset.copy(timerOptionId = timerOption.id))
        }
    }

    fun reorderLabels(reorderedList: List<LabelWithColor>) {
        viewModelScope.launch {
            val updated = reorderedList.mapIndexed { index, item ->
                item.label.copy(orderIndex = index)
            }
            labelsRepository.updateLabels(updated)
        }
    }

    private fun resolveColorId(color: LabelColor): Int {
        val colors = presetUiState.value.colorList
        return colors.firstOrNull { it.id == color.id }?.id
            ?: colors.firstOrNull { it.colorArgb == color.colorArgb }?.id
            ?: colors.firstOrNull()?.id
            ?: color.id
    }
}
