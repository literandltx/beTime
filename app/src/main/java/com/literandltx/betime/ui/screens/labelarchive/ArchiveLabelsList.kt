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
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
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
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.data.preferences.AppThemeMode
import com.literandltx.betime.data.preferences.AppThemeModeProvider
import com.literandltx.betime.ui.shared.window.WindowInfo
import com.literandltx.betime.ui.theme.TimerTheme
import com.literandltx.betime.util.preview.sampleArchiveLabelsWithColor

private data class ArchiveListItem(
    val label: LabelWithColor,
    val isArchivedItem: Boolean,
    val parentName: String? = null
)

@Composable
fun ArchiveLabelsList(
    labels: List<LabelWithColor>,
    windowInfo: WindowInfo,
    onUnarchiveLabel: (Label) -> Unit,
    modifier: Modifier = Modifier
) {
    val archiveItems = remember(labels) {
        val labelsById = labels.associateBy { it.label.id }
        val roots = labels
            .filter { it.label.parentId == null }
            .sortedBy { it.label.orderIndex }
        val subsByParent = labels
            .filter { it.label.parentId != null }
            .sortedBy { it.label.orderIndex }
            .groupBy { it.label.parentId }

        buildList {
            roots.forEach { root ->
                val archivedSubs = subsByParent[root.label.id]
                    .orEmpty()
                    .filter { it.label.isArchived }
                val hasArchivedSubs = archivedSubs.isNotEmpty()

                if (root.label.isArchived || hasArchivedSubs) {
                    add(
                        ArchiveListItem(
                            label = root,
                            isArchivedItem = root.label.isArchived,
                            parentName = null
                        )
                    )
                }

                archivedSubs.forEach { sub ->
                    add(
                        ArchiveListItem(
                            label = sub,
                            isArchivedItem = true,
                            parentName = labelsById[sub.label.parentId]?.label?.name
                        )
                    )
                }
            }

            val rootIds = roots.map { it.label.id }.toSet()
            labels
                .filter { it.label.isArchived && it.label.parentId != null && it.label.parentId !in rootIds }
                .sortedBy { it.label.orderIndex }
                .forEach { orphanSub ->
                    add(
                        ArchiveListItem(
                            label = orphanSub,
                            isArchivedItem = true,
                            parentName = labelsById[orphanSub.label.parentId]?.label?.name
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
                key = { item -> "${if (item.isArchivedItem) "arch" else "ctx"}_${item.label.label.id}" }
            ) { item ->
                ArchivedLabelCard(
                    label = item.label,
                    isArchivedItem = item.isArchivedItem,
                    parentName = item.parentName,
                    onUnarchiveLabel = { onUnarchiveLabel(item.label.label) },
                    windowInfo = windowInfo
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
                labels = sampleArchiveLabelsWithColor,
                onUnarchiveLabel = {},
                windowInfo = WindowInfo(
                    widthSizeClass = WindowWidthSizeClass.Compact,
                    heightSizeClass = WindowHeightSizeClass.Medium,
                    isLandscape = false,
                    isImeVisible = false
                ),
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
                windowInfo = WindowInfo(
                    widthSizeClass = WindowWidthSizeClass.Compact,
                    heightSizeClass = WindowHeightSizeClass.Medium,
                    isLandscape = false,
                    isImeVisible = false
                ),
                modifier = Modifier.padding(
                    dimensionResource(R.dimen.padding_content_horizontal)
                )
            )
        }
    }
}
