package com.literandltx.betime.ui.screens.preset.labels

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChangeIgnoreConsumed
import com.literandltx.betime.data.model.LabelWithColor

internal fun buildHierarchy(
    labels: List<LabelWithColor>,
    collapsedParentIds: Set<Int>
): List<LabelWithColor> {
    val active = labels
        .filterNot { it.label.isArchived }
        .sortedBy { it.label.orderIndex }
    val subsByParent = active
        .filter { it.label.parentId != null }
        .groupBy { it.label.parentId }

    return buildList {
        active.filter { it.label.parentId == null }.forEach { root ->
            add(root)
            if (root.label.id !in collapsedParentIds) {
                addAll(subsByParent[root.label.id].orEmpty())
            }
        }
    }
}

internal fun projectedParentId(
    visible: List<LabelWithColor>,
    draggedId: Int,
    hasSubLabels: Boolean,
    dragX: Float,
    threshold: Float
): Int? {
    val index = visible.indexOfFirst { it.label.id == draggedId }
    if (index < 0) return null

    if (hasSubLabels) return null

    val isSubLabel = when {
        dragX > threshold -> true
        dragX < -threshold -> false
        else -> visible[index].label.parentId != null
    }
    if (!isSubLabel) return null

    return visible.take(index).lastOrNull { it.label.parentId == null }?.label?.id
}

internal fun resolveDrop(
    labels: List<LabelWithColor>,
    visible: List<LabelWithColor>,
    draggedId: Int,
    newParentId: Int?,
    collapsedParentIds: Set<Int>
): List<LabelWithColor> {
    val dragged = labels.firstOrNull { it.label.id == draggedId } ?: return emptyList()
    val oldParentId = dragged.label.parentId

    fun siblingsOf(parentId: Int?) = labels
        .filter { !it.label.isArchived && it.label.parentId == parentId && it.label.id != draggedId }
        .sortedBy { it.label.orderIndex }

    val target = siblingsOf(newParentId).toMutableList()
    val insertAt = if (newParentId != null && newParentId in collapsedParentIds) {
        target.size
    } else {
        val targetIds = target.map { it.label.id }.toSet()
        val previous = visible
            .take(visible.indexOfFirst { it.label.id == draggedId }.coerceAtLeast(0))
            .lastOrNull { it.label.id in targetIds }
        if (previous == null) 0 else target.indexOfFirst { it.label.id == previous.label.id } + 1
    }
    target.add(insertAt, dragged)

    fun reindex(group: List<LabelWithColor>, parentId: Int?) = group.mapIndexedNotNull { index, item ->
        val updated = item.label.copy(parentId = parentId, orderIndex = index)
        if (updated == item.label) null else item.copy(label = updated)
    }

    val oldGroup = if (oldParentId != newParentId) {
        reindex(siblingsOf(oldParentId), oldParentId)
    } else {
        emptyList()
    }

    return reindex(target, newParentId) + oldGroup
}

internal fun Modifier.trackHorizontalDrag(onDrag: (totalX: Float) -> Unit): Modifier =
    pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            var totalX = 0f
            onDrag(totalX)
            do {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                totalX += change.positionChangeIgnoreConsumed().x
                onDrag(totalX)
            } while (change.pressed)
        }
    }
