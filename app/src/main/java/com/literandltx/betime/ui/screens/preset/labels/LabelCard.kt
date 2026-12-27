package com.literandltx.betime.ui.screens.preset.labels

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.SubdirectoryArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.literandltx.betime.R
import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.data.preferences.AppThemeMode
import com.literandltx.betime.data.preferences.AppThemeModeProvider
import com.literandltx.betime.ui.shared.LabelIcon
import com.literandltx.betime.ui.shared.LabelOptionsMenu
import com.literandltx.betime.ui.shared.ReorderHandleIcon
import com.literandltx.betime.ui.shared.previewWindowInfo
import com.literandltx.betime.ui.shared.WindowInfo
import com.literandltx.betime.ui.shared.iconSize
import com.literandltx.betime.ui.theme.TimerTheme
import com.literandltx.betime.ui.theme.card

private const val LEVEL_ANIMATION_MILLIS = 150

@Composable
fun LabelCard(
    label: LabelWithColor,
    isActive: Boolean,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier,
    hasSubLabels: Boolean = false,
    isSubLabelsCollapsed: Boolean = false,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onArchiveClick: () -> Unit,
    onToggleClick: () -> Unit,
    dragModifier: Modifier = Modifier,
    onToggleCollapseSubLabels: () -> Unit = {},
    onAddSubLabelClick: (() -> Unit)? = null
) {
    val iconSize = windowInfo.iconSize()
    val isSubLabel = label.label.parentId != null

    val startIndent by animateDpAsState(
        targetValue = if (isSubLabel) 24.dp else 0.dp,
        animationSpec = tween(LEVEL_ANIMATION_MILLIS),
        label = "labelStartIndent"
    )
    val verticalPadding by animateDpAsState(
        targetValue = dimensionResource(
            if (isSubLabel) R.dimen.padding_medium else R.dimen.padding_large
        ),
        animationSpec = tween(LEVEL_ANIMATION_MILLIS),
        label = "labelVerticalPadding"
    )

    Card(
        shape = MaterialTheme.shapes.card,
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(
            width = if (isActive) 0.5.dp else 0.dp,
            color = if (isActive) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation)
        ),
        onClick = onToggleClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = startIndent)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = dimensionResource(R.dimen.padding_content_horizontal),
                    vertical = verticalPadding
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedVisibility(
                visible = isSubLabel,
                enter = expandHorizontally(tween(LEVEL_ANIMATION_MILLIS)) +
                        fadeIn(tween(LEVEL_ANIMATION_MILLIS)),
                exit = shrinkHorizontally(tween(LEVEL_ANIMATION_MILLIS)) +
                        fadeOut(tween(LEVEL_ANIMATION_MILLIS))
            ) {
                Row {
                    Icon(
                        imageVector = Icons.Outlined.SubdirectoryArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(iconSize)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
            }
            ReorderHandleIcon(
                modifier = dragModifier,
                size = iconSize
            )
            LabelIcon(
                tint = label.color.composeColor,
                size = iconSize,
                modifier = Modifier.padding(
                    horizontal = dimensionResource(R.dimen.padding_small)
                )
            )
            Text(
                text = label.label.name,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.weight(1f))
            if (!isSubLabel && hasSubLabels) {
                IconButton(
                    onClick = onToggleCollapseSubLabels,
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_size_large))
                ) {
                    Icon(
                        imageVector = if (isSubLabelsCollapsed) {
                            Icons.Outlined.ExpandMore
                        } else {
                            Icons.Outlined.ExpandLess
                        },
                        contentDescription = stringResource(
                            if (isSubLabelsCollapsed) {
                                R.string.showSubLabelsAction
                            } else {
                                R.string.hideSubLabelsAction
                            }
                        )
                    )
                }
            }
            LabelOptionsMenu(
                onEditClick = onEditClick,
                onDeleteClick = onDeleteClick,
                onArchiveClick = onArchiveClick,
                windowInfo = windowInfo,
                onAddSubLabelClick = if (!isSubLabel) onAddSubLabelClick else null
            )
        }
    }
}

@Preview(group = "Edge Cases", showBackground = true)
@Composable
private fun LabelCardPreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(
                modifier = Modifier.padding(
                    dimensionResource(R.dimen.padding_content_horizontal)
                )
            ) {
                LabelCard(
                    label = LabelWithColor(
                        label = Label(
                            id = 1,
                            colorId = 1,
                            name = "Work & Coding",
                            orderIndex = 0,
                        ),
                        color = LabelColor(
                            id = 1,
                            colorArgb = 0xFF6200EE.toInt(),
                        )
                    ),
                    isActive = false,
                    dragModifier = Modifier,
                    onEditClick = { },
                    onDeleteClick = { },
                    onArchiveClick = { },
                    onToggleClick = { },
                    windowInfo = previewWindowInfo
                )
            }
        }
    }
}
