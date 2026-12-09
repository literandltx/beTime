package com.literandltx.betime.ui.screens.preset.labels

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.ui.shared.window.WindowInfo
import kotlinx.coroutines.delay
import sh.calvin.reorderable.rememberReorderableLazyListState
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun LabelsContent(
    labels: List<LabelWithColor>,
    colors: List<LabelColor>,
    activeLabelId: Int?,
    windowInfo: WindowInfo,
    isAdding: Boolean,
    addingParentId: Int?,
    editingLabelId: Int?,
    onConfirmAdd: (name: String, color: LabelColor, parentId: Int?) -> Unit,
    onCancelAdd: () -> Unit,
    onStartAddSubLabel: (parentId: Int) -> Unit,
    onStartEdit: (LabelWithColor) -> Unit,
    onConfirmEdit: (Label, LabelColor) -> Unit,
    onCancelEdit: () -> Unit,
    onReorderFinished: (List<LabelWithColor>) -> Unit,
    onDeleteClick: (LabelWithColor) -> Unit,
    onArchiveClick: (LabelWithColor) -> Unit,
    onToggleClick: (LabelWithColor) -> Unit,
    modifier: Modifier = Modifier
) {
    var collapsedParentIds by remember { mutableStateOf(setOf<Int>()) }

    val activeLabels = remember(labels) {
        labels.filterNot { it.label.isArchived }
    }

    val parentIdsWithSubLabels = remember(activeLabels) {
        activeLabels.mapNotNull { it.label.parentId }.toSet()
    }

    val orderedHierarchy = remember(activeLabels, collapsedParentIds) {
        val roots = activeLabels
            .filter { it.label.parentId == null }
            .sortedBy { it.label.orderIndex }
        val subsByParent = activeLabels
            .filter { it.label.parentId != null }
            .sortedBy { it.label.orderIndex }
            .groupBy { it.label.parentId }

        buildList {
            roots.forEach { root ->
                add(root)
                if (root.label.id !in collapsedParentIds) {
                    addAll(subsByParent[root.label.id].orEmpty())
                }
            }
        }
    }

    val list = remember(orderedHierarchy) { orderedHierarchy.toMutableStateList() }

    LaunchedEffect(orderedHierarchy) {
        if (list != orderedHierarchy) {
            list.clear()
            list.addAll(orderedHierarchy)
        }
    }

    val lazyListState = rememberLazyListState()

    val isKeyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    val hasTopAddHeader = if (isAdding && addingParentId == null) 1 else 0

    val reorderableLazyColumnState = rememberReorderableLazyListState(lazyListState) { from, to ->
        val fromIndex = from.index - hasTopAddHeader
        val toIndex = to.index - hasTopAddHeader

        if (fromIndex in list.indices && toIndex in list.indices) {
            val movingItem = list[fromIndex]
            val targetItem = list[toIndex]
            if (movingItem.label.parentId == targetItem.label.parentId) {
                list.add(toIndex, list.removeAt(fromIndex))
            }
        }
    }

    LaunchedEffect(isAdding, addingParentId) {
        if (isAdding && addingParentId == null && lazyListState.firstVisibleItemIndex > 0) {
            lazyListState.scrollToItem(index = 0, scrollOffset = 0)
        }
    }

    LaunchedEffect(editingLabelId, isKeyboardOpen) {
        if (isAdding || editingLabelId == null) return@LaunchedEffect

        val labelIndex = list.indexOfFirst { it.label.id == editingLabelId }
        if (labelIndex < 0) return@LaunchedEffect

        if (isKeyboardOpen) {
            delay(100.milliseconds)
        }

        lazyListState.animateScrollToItem(index = hasTopAddHeader + labelIndex)
    }

    LabelsList(
        state = LabelsListState(
            list = list,
            colors = colors,
            parentIdsWithSubLabels = parentIdsWithSubLabels,
            activeLabelId = activeLabelId,
            isAdding = isAdding,
            addingParentId = addingParentId,
            editingLabelId = editingLabelId,
            collapsedParentIds = collapsedParentIds,
            lazyListState = lazyListState,
            reorderableLazyColumnState = reorderableLazyColumnState
        ),
        actions = LabelsListActions(
            onConfirmAdd = onConfirmAdd,
            onCancelAdd = onCancelAdd,
            onStartAddSubLabel = { parentId ->
                collapsedParentIds = collapsedParentIds - parentId
                onStartAddSubLabel(parentId)
            },
            onStartEdit = onStartEdit,
            onConfirmEdit = onConfirmEdit,
            onCancelEdit = onCancelEdit,
            onToggleCollapseSubLabels = { parentId ->
                collapsedParentIds = if (parentId in collapsedParentIds) {
                    collapsedParentIds - parentId
                } else {
                    collapsedParentIds + parentId
                }
            },
            onReorderFinished = onReorderFinished,
            onDeleteClick = onDeleteClick,
            onArchiveClick = onArchiveClick,
            onToggleClick = onToggleClick
        ),
        windowInfo = windowInfo,
        modifier = modifier
    )
}
