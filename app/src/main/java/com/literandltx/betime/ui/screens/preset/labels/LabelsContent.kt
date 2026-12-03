package com.literandltx.betime.ui.screens.preset.labels

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.literandltx.betime.data.model.Label
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
fun LabelsContent(
    labels: List<Label>,
    activeLabelId: Int?,
    isAdding: Boolean,
    addingParentId: Int?,
    editingLabelId: Int?,
    onConfirmAdd: (name: String, color: Color, parentId: Int?) -> Unit,
    onCancelAdd: () -> Unit,
    onStartAddSubLabel: (parentId: Int) -> Unit,
    onStartEdit: (Label) -> Unit,
    onConfirmEdit: (Label) -> Unit,
    onCancelEdit: () -> Unit,
    onReorderFinished: (List<Label>) -> Unit,
    onDeleteClick: (Label) -> Unit,
    onArchiveClick: (Label) -> Unit,
    onToggleClick: (Label) -> Unit,
    modifier: Modifier = Modifier
) {
    var collapsedParentIds by remember { mutableStateOf(setOf<Int>()) }

    val activeLabels = remember(labels) {
        labels.filterNot { it.isArchived }
    }

    val parentIdsWithSubLabels = remember(activeLabels) {
        activeLabels.mapNotNull { it.parentId }.toSet()
    }

    val orderedHierarchy = remember(activeLabels, collapsedParentIds) {
        val roots = activeLabels.filter { it.parentId == null }.sortedBy { it.orderIndex }
        val subsByParent = activeLabels
            .filter { it.parentId != null }
            .sortedBy { it.orderIndex }
            .groupBy { it.parentId }

        buildList {
            roots.forEach { root ->
                add(root)
                if (root.id !in collapsedParentIds) {
                    addAll(subsByParent[root.id].orEmpty())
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
    val hasTopAddHeader = if (isAdding && addingParentId == null) 1 else 0

    val reorderableLazyColumnState = rememberReorderableLazyListState(lazyListState) { from, to ->
        val fromIndex = from.index - hasTopAddHeader
        val toIndex = to.index - hasTopAddHeader

        if (fromIndex in list.indices && toIndex in list.indices) {
            val movingItem = list[fromIndex]
            val targetItem = list[toIndex]
            if (movingItem.parentId == targetItem.parentId) {
                list.add(toIndex, list.removeAt(fromIndex))
            }
        }
    }

    LaunchedEffect(isAdding, addingParentId) {
        if (isAdding && addingParentId == null && lazyListState.firstVisibleItemIndex > 0) {
            lazyListState.scrollToItem(index = 0, scrollOffset = 0)
        }
    }

    LaunchedEffect(editingLabelId) {
        if (isAdding || editingLabelId == null) return@LaunchedEffect

        val labelIndex = list.indexOfFirst { it.id == editingLabelId }
        if (labelIndex < 0) return@LaunchedEffect

        lazyListState.animateScrollToItem(index = hasTopAddHeader + labelIndex)
    }

    LabelsList(
        state = LabelsListState(
            list = list,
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
        modifier = modifier
    )
}
