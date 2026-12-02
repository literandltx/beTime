package com.literandltx.betime.ui.screens.labelarchive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.literandltx.betime.R
import com.literandltx.betime.data.model.Label

private data class ArchiveListItem(
    val label: Label,
    val isArchivedItem: Boolean,
    val parentName: String? = null
)

@Composable
fun ArchiveLabelsList(
    labels: List<Label>,
    onUnarchiveLabel: (Label) -> Unit,
    modifier: Modifier = Modifier
) {
    val archiveItems = remember(labels) {
        val labelsById = labels.associateBy { it.id }
        val roots = labels.filter { it.parentId == null }.sortedBy { it.orderIndex }
        val subsByParent = labels
            .filter { it.parentId != null }
            .sortedBy { it.orderIndex }
            .groupBy { it.parentId }

        buildList {
            roots.forEach { root ->
                val archivedSubs = subsByParent[root.id].orEmpty().filter { it.isArchived }
                val hasArchivedSubs = archivedSubs.isNotEmpty()

                if (root.isArchived || hasArchivedSubs) {
                    add(
                        ArchiveListItem(
                            label = root,
                            isArchivedItem = root.isArchived,
                            parentName = null
                        )
                    )
                }

                archivedSubs.forEach { sub ->
                    add(
                        ArchiveListItem(
                            label = sub,
                            isArchivedItem = true,
                            parentName = labelsById[sub.parentId]?.name
                        )
                    )
                }
            }

            val rootIds = roots.map { it.id }.toSet()
            labels
                .filter { it.isArchived && it.parentId != null && it.parentId !in rootIds }
                .sortedBy { it.orderIndex }
                .forEach { orphanSub ->
                    add(
                        ArchiveListItem(
                            label = orphanSub,
                            isArchivedItem = true,
                            parentName = labelsById[orphanSub.parentId]?.name
                        )
                    )
                }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        if (archiveItems.isEmpty()) {
            item(key = "empty_state") {
                EmptyListItem()
            }
        } else {
            items(
                items = archiveItems,
                key = { item -> "${if (item.isArchivedItem) "arch" else "ctx"}_${item.label.id}" }
            ) { item ->
                ArchivedLabelCard(
                    label = item.label,
                    isArchivedItem = item.isArchivedItem,
                    parentName = item.parentName,
                    onUnarchiveLabel = { onUnarchiveLabel(item.label) }
                )
            }
        }
    }
}

@Composable
private fun EmptyListItem(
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
