package com.literandltx.betime.ui.screens.colorpicker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.data.repository.LabelColorsRepository
import com.literandltx.betime.util.STOP_TIMEOUT_MILLIS
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ColorPickerUiState(
    val labelColorList: List<LabelColor> = emptyList(),
)

class ColorPickerViewModel(
    val labelColorsRepository: LabelColorsRepository
) : ViewModel() {

    val colorPickerUiState: StateFlow<ColorPickerUiState> = labelColorsRepository.getAllColorsStream()
            .map { labelColors ->
                ColorPickerUiState(
                    labelColorList = labelColors
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = ColorPickerUiState()
            )

    fun insert(color: LabelColor) {
        viewModelScope.launch {
            labelColorsRepository.insertColor(color)
        }
    }

    fun delete(color: LabelColor) {
        viewModelScope.launch {
            labelColorsRepository.deleteColor(color)
        }
    }

}
