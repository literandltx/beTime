package com.literandltx.betime.ui.screens.preset.labels

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.graphics.Color
import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelWithColor
import sh.calvin.reorderable.ReorderableLazyListState

data class LabelsListState(
    val list: List<LabelWithColor>,
    val parentIdsWithSubLabels: Set<Int>,
    val activeLabelId: Int?,
    val isAdding: Boolean,
    val addingParentId: Int?,
    val editingLabelId: Int?,
    val collapsedParentIds: Set<Int>,
    val lazyListState: LazyListState,
    val reorderableLazyColumnState: ReorderableLazyListState
)

data class LabelsListActions(
    val onConfirmAdd: (name: String, color: Color, parentId: Int?) -> Unit,
    val onCancelAdd: () -> Unit,
    val onStartAddSubLabel: (parentId: Int) -> Unit,
    val onStartEdit: (LabelWithColor) -> Unit,
    val onConfirmEdit: (Label, Color) -> Unit,
    val onCancelEdit: () -> Unit,
    val onToggleCollapseSubLabels: (parentId: Int) -> Unit,
    val onReorderFinished: (List<LabelWithColor>) -> Unit,
    val onDeleteClick: (LabelWithColor) -> Unit,
    val onArchiveClick: (LabelWithColor) -> Unit,
    val onToggleClick: (LabelWithColor) -> Unit
)
