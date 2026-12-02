package com.literandltx.betime.ui.screens.labelarchive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.literandltx.betime.R
import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.preferences.AppThemeMode
import com.literandltx.betime.data.preferences.AppThemeModeProvider
import com.literandltx.betime.ui.theme.TimerTheme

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

@Preview(group = "Populated", showBackground = true)
@Composable
private fun ArchiveLabelsListPreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background
        ) {
            ArchiveLabelsList(
                labels = listOf(
                    Label(
                        id = 1,
                        name = "Work",
                        colorArgb = 0xFF2E7D32.toInt(),
                        orderIndex = 0,
                        isArchived = false
                    ),
                    Label(
                        id = 2,
                        name = "Focus Work",
                        colorArgb = 0xFFC62828.toInt(),
                        orderIndex = 1,
                        parentId = 1,
                        isArchived = true
                    ),
                    Label(
                        id = 3,
                        name = "sub 2",
                        colorArgb = 0xFFF9A825.toInt(),
                        orderIndex = 2,
                        parentId = 1,
                        isArchived = true
                    ),
                    Label(
                        id = 4,
                        name = "Chill",
                        colorArgb = 0xFFC2185B.toInt(),
                        orderIndex = 3,
                        isArchived = true
                    )
                ),
                onUnarchiveLabel = {},
                modifier = Modifier.padding(
                    dimensionResource(R.dimen.padding_content_horizontal)
                )
            )
        }
    }
}

@Preview(group = "Edge Cases", showBackground = true)
@Composable
private fun ArchiveLabelsListEmptyPreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background
        ) {
            ArchiveLabelsList(
                labels = emptyList(),
                onUnarchiveLabel = {},
                modifier = Modifier.padding(
                    dimensionResource(R.dimen.padding_content_horizontal)
                )
            )
        }
    }
}
