package com.literandltx.betime.ui.screens.preset.labels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.literandltx.betime.R
import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.ui.shared.WindowInfo
import com.literandltx.betime.ui.shared.rememberIsImeVisible
import sh.calvin.reorderable.ReorderableItem

@Composable
fun LabelsList(
    state: LabelsListState,
    actions: LabelsListActions,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier
) {
    val isImeVisible = rememberIsImeVisible()

    LazyColumn(
        state = state.lazyListState,
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = if (isImeVisible) 4.dp else 16.dp)
    ) {
        if (state.isAdding && state.addingParentId == null) {
            item(key = "add_label_form") {
                AddLabelItem(
                    colors = state.colors,
                    parentId = null,
                    onConfirm = actions.onConfirmAdd,
                    onCancel = actions.onCancelAdd,
                    windowInfo = windowInfo
                )
            }
        }

        if (state.list.isEmpty() && !state.isAdding) {
            item(key = "empty_state") {
                EmptyLabelsItem()
            }
        }

        items(
            items = state.list,
            key = { it.label.id }
        ) { labelWithColor ->
            val itemLabel = labelWithColor.label
            val isDragged = state.draggedLabelId == itemLabel.id
            val shownLabel = if (isDragged) {
                labelWithColor.copy(label = itemLabel.copy(parentId = state.projectedParentId))
            } else {
                labelWithColor
            }

            ReorderableItem(state.reorderableLazyColumnState, key = itemLabel.id) { _ ->
                if (state.editingLabelId == itemLabel.id) {
                    EditorLabelCard(
                        initialName = itemLabel.name,
                        initialColor = labelWithColor.color,
                        colors = state.colors,
                        parentId = itemLabel.parentId,
                        onConfirm = { updatedName, updatedColor, updatedParentId ->
                            actions.onConfirmEdit(
                                itemLabel.copy(
                                    name = updatedName,
                                    parentId = updatedParentId
                                ),
                                updatedColor
                            )
                        },
                        onCancel = actions.onCancelEdit,
                        windowInfo = windowInfo
                    )
                } else {
                    LabelCard(
                        label = shownLabel,
                        isActive = itemLabel.id == state.activeLabelId,
                        hasSubLabels = shownLabel.label.parentId == null &&
                                itemLabel.id in state.parentIdsWithSubLabels,
                        isSubLabelsCollapsed = isDragged || itemLabel.id in state.collapsedParentIds,
                        dragModifier = Modifier
                            .draggableHandle(
                                onDragStarted = { actions.onDragStarted(itemLabel.id) },
                                onDragStopped = { actions.onDragStopped() }
                            )
                            .trackHorizontalDrag(actions.onDragHorizontal),
                        onToggleCollapseSubLabels = {
                            actions.onToggleCollapseSubLabels(itemLabel.id)
                        },
                        onAddSubLabelClick = {
                            actions.onStartAddSubLabel(itemLabel.id)
                        },
                        onEditClick = {
                            actions.onStartEdit(labelWithColor)
                        },
                        onDeleteClick = {
                            actions.onDeleteClick(labelWithColor)
                        },
                        onArchiveClick = {
                            actions.onArchiveClick(labelWithColor)
                        },
                        onToggleClick = {
                            actions.onToggleClick(labelWithColor)
                        },
                        windowInfo = windowInfo
                    )
                }
            }

            if (state.isAdding && state.addingParentId == itemLabel.id) {
                AddLabelItem(
                    colors = state.colors,
                    parentId = itemLabel.id,
                    onConfirm = actions.onConfirmAdd,
                    onCancel = actions.onCancelAdd,
                    windowInfo = windowInfo,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun AddLabelItem(
    colors: List<LabelColor>,
    parentId: Int?,
    onConfirm: (name: String, color: LabelColor, parentId: Int?) -> Unit,
    onCancel: () -> Unit,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier
) {
    val initialColor = colors.firstOrNull() ?: return

    EditorLabelCard(
        initialName = "",
        initialColor = initialColor,
        colors = colors,
        parentId = parentId,
        placeholder = stringResource(R.string.newLabelPlaceholder),
        onConfirm = onConfirm,
        onCancel = onCancel,
        modifier = modifier,
        windowInfo = windowInfo
    )
}

@Composable
private fun EmptyLabelsItem(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.noItemsMessage),
            color = Color.Gray,
            fontSize = 16.sp
        )
    }
}
