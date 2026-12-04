package com.literandltx.betime.ui.screens.colorpicker

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.literandltx.betime.R
import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.data.repository.LabelColorsRepository
import com.literandltx.betime.util.STOP_TIMEOUT_MILLIS
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ColorPickerEvent {
    data class ShowSnackbar(
        @StringRes val messageResId: Int,
        val actionLabel: String? = null
    ) : ColorPickerEvent
}

data class ColorPickerUiState(
    val labelColorList: List<LabelColor> = emptyList(),
)

class ColorPickerViewModel(
    private val labelColorsRepository: LabelColorsRepository
) : ViewModel() {

    val colorPickerUiState: StateFlow<ColorPickerUiState> =
        labelColorsRepository.getAllColorsStream()
            .map { labelColors ->
                ColorPickerUiState(labelColorList = labelColors)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = ColorPickerUiState()
            )

    private val _events = Channel<ColorPickerEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun insert(color: LabelColor) {
        viewModelScope.launch {
            labelColorsRepository.insertColor(color)
        }
    }

    fun delete(color: LabelColor) {
        viewModelScope.launch {
            if (color.id != 0 && labelColorsRepository.isColorInUse(color.id)) {
                _events.send(
                    ColorPickerEvent.ShowSnackbar(
                        messageResId = R.string.error_color_in_use
                    )
                )
                return@launch
            }
            labelColorsRepository.deleteColor(color)
        }
    }

}
