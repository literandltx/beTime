package com.literandltx.betime.ui.screens.labelarchive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.data.repository.LabelsRepository
import com.literandltx.betime.util.constants.STOP_TIMEOUT_MILLIS
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LabelArchiveUiState(
    val labelList: List<LabelWithColor> = emptyList(),
)

class LabelArchiveViewModel(
    val labelRepository: LabelsRepository,
) : ViewModel() {

    val labelArchiveUiState: StateFlow<LabelArchiveUiState> = labelRepository.observeAllLabelsWithColor()
        .map { labels ->
            LabelArchiveUiState(
                labelList = labels
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = LabelArchiveUiState()
        )

    fun setAsUnarchived(label: Label) {
        viewModelScope.launch {
            labelRepository.unarchiveLabel(label)
        }
    }

}
