package com.literandltx.betime.ui.screens.preset.labels

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.ui.shared.WindowInfo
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

    val parentIdsWithSubLabels = remember(labels) {
        labels.filterNot { it.label.isArchived }.mapNotNull { it.label.parentId }.toSet()
    }

    val orderedHierarchy = remember(labels, collapsedParentIds) {
        buildHierarchy(labels, collapsedParentIds)
    }

    val list = remember(orderedHierarchy) { orderedHierarchy.toMutableStateList() }

    var draggedLabelId by remember { mutableStateOf<Int?>(null) }
    var dragX by remember { mutableFloatStateOf(0f) }

    val currentList by rememberUpdatedState(list)
    val currentLabels by rememberUpdatedState(labels)
    val currentOnReorderFinished by rememberUpdatedState(onReorderFinished)

    val indentDirection = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    val indentThreshold = with(LocalDensity.current) { 24.dp.toPx() }

    fun currentParentId(draggedId: Int): Int? = projectedParentId(
        visible = currentList,
        draggedId = draggedId,
        hasSubLabels = currentLabels.any { it.label.parentId == draggedId },
        dragX = dragX * indentDirection,
        threshold = indentThreshold
    )

    val projectedParent by remember {
        derivedStateOf { draggedLabelId?.let { currentParentId(it) } }
    }

    fun startDrag(labelId: Int) {
        draggedLabelId = labelId
        currentList.removeAll { it.label.parentId == labelId }
    }

    fun finishDrag() {
        val draggedId = draggedLabelId ?: return
        val newParentId = currentParentId(draggedId)

        val changed = resolveDrop(
            labels = currentLabels,
            visible = currentList,
            draggedId = draggedId,
            newParentId = newParentId,
            collapsedParentIds = collapsedParentIds
        )
        if (newParentId != null) {
            collapsedParentIds = collapsedParentIds - newParentId
        }

        val changedById = changed.associateBy { it.label.id }
        val result = buildHierarchy(
            currentLabels.map { changedById[it.label.id] ?: it },
            collapsedParentIds
        )
        currentList.clear()
        currentList.addAll(result)
        draggedLabelId = null

        if (changed.isNotEmpty()) {
            currentOnReorderFinished(changed)
        }
    }

    val lazyListState = rememberLazyListState()

    val isKeyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    val hasTopAddHeader = if (isAdding && addingParentId == null) 1 else 0

    val reorderableLazyColumnState = rememberReorderableLazyListState(lazyListState) { from, to ->
        val fromIndex = currentList.indexOfFirst { it.label.id == from.key }
        val toIndex = currentList.indexOfFirst { it.label.id == to.key }

        if (fromIndex >= 0 && toIndex >= 0) {
            currentList.add(toIndex, currentList.removeAt(fromIndex))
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
            reorderableLazyColumnState = reorderableLazyColumnState,
            draggedLabelId = draggedLabelId,
            projectedParentId = projectedParent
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
            onDragStarted = ::startDrag,
            onDragHorizontal = { dragX = it },
            onDragStopped = ::finishDrag,
            onDeleteClick = onDeleteClick,
            onArchiveClick = onArchiveClick,
            onToggleClick = onToggleClick
        ),
        windowInfo = windowInfo,
        modifier = modifier
    )
}
