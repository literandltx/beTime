package com.literandltx.betime.ui.screens.labelarchive

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.SubdirectoryArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.literandltx.betime.R
import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.data.preferences.AppThemeMode
import com.literandltx.betime.data.preferences.AppThemeModeProvider
import com.literandltx.betime.ui.shared.LabelArchiveOptionsMenu
import com.literandltx.betime.ui.shared.LabelIcon
import com.literandltx.betime.ui.shared.window.WindowInfo
import com.literandltx.betime.ui.shared.window.iconSize
import com.literandltx.betime.ui.theme.TimerTheme
import com.literandltx.betime.ui.theme.card

@Composable
fun ArchivedLabelCard(
    label: LabelWithColor,
    isArchivedItem: Boolean,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier,
    parentName: String? = null,
    shape: Shape = MaterialTheme.shapes.card,
    onUnarchiveLabel: () -> Unit = {}
) {
    val iconSize = windowInfo.iconSize()
    val isSubLabel = label.label.parentId != null
    val outlineColor = MaterialTheme.colorScheme.outlineVariant

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = if (isSubLabel) 24.dp else 0.dp)
            .then(
                if (isArchivedItem) {
                    Modifier.dashedBorder(
                        color = outlineColor,
                        strokeWidth = 1.dp,
                        cornerRadius = 12.dp
                    )
                } else {
                    Modifier
                }
            ),
        shape = shape,
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isArchivedItem) {
                0.dp
            } else {
                dimensionResource(R.dimen.card_elevation)
            }
        ),
        border = if (isArchivedItem) {
            null
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        },
        colors = CardDefaults.cardColors(
            containerColor = if (isArchivedItem) {
                MaterialTheme.colorScheme.surfaceContainerLowest
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            },
            contentColor = if (isArchivedItem) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = dimensionResource(R.dimen.padding_content_horizontal),
                    vertical = if (isSubLabel) {
                        dimensionResource(R.dimen.padding_medium)
                    } else {
                        dimensionResource(R.dimen.padding_large)
                    }
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSubLabel) {
                Icon(
                    imageVector = Icons.Outlined.SubdirectoryArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(iconSize)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }

            LabelIcon(
                tint = if (isArchivedItem) {
                    label.color.composeColor.copy(alpha = 0.65f)
                } else {
                    label.color.composeColor
                },
                size = iconSize,
                modifier = Modifier.padding(
                    end = dimensionResource(R.dimen.padding_small)
                )
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label.label.name,
                    style = if (isSubLabel) {
                        MaterialTheme.typography.bodyMedium
                    } else {
                        MaterialTheme.typography.bodyLarge
                    }
                )
                if (isArchivedItem && parentName != null) {
                    Text(
                        text = parentName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                    )
                }
            }

            if (isArchivedItem) {
                ArchivedStatusBadge(windowInfo = windowInfo)
                Spacer(modifier = Modifier.width(4.dp))
                LabelArchiveOptionsMenu(
                    windowInfo = windowInfo,
                    onUnarchiveLabel = onUnarchiveLabel
                )
            } else {
                Spacer(modifier = Modifier.size(dimensionResource(R.dimen.padding_action_button_placeholder)))
            }
        }
    }
}

@Composable
private fun ArchivedStatusBadge(
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Inventory2,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = "Archived",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun Modifier.dashedBorder(
    color: Color,
    strokeWidth: Dp,
    cornerRadius: Dp
): Modifier = drawWithContent {
    drawContent()
    val strokePx = strokeWidth.toPx()
    val radiusPx = cornerRadius.toPx()
    drawRoundRect(
        color = color,
        style = Stroke(
            width = strokePx,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
        ),
        cornerRadius = CornerRadius(radiusPx, radiusPx)
    )
}

@Preview(group = "Edge Cases", showBackground = true)
@Composable
private fun ArchivedLabelCardPreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier.padding(
                    dimensionResource(R.dimen.padding_content_horizontal)
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ArchivedLabelCard(
                    label = LabelWithColor(
                        label = Label(
                            id = 1,
                            colorId = 1,
                            name = "Work",
                            orderIndex = 0,
                            isArchived = false
                        ),
                        color = LabelColor(
                            id = 1,
                            colorArgb = 0xFF2E7D32.toInt(),
                        )
                    ),
                    isArchivedItem = false,
                    windowInfo = WindowInfo(
                        widthSizeClass = WindowWidthSizeClass.Compact,
                        heightSizeClass = WindowHeightSizeClass.Medium,
                        isLandscape = false,
                        isImeVisible = false
                    )
                )
                ArchivedLabelCard(
                    label = LabelWithColor(
                        label = Label(
                            id = 2,
                            colorId = 2,
                            name = "sub work",
                            orderIndex = 1,
                            parentId = 1,
                            isArchived = true
                        ),
                        color = LabelColor(
                            id = 2,
                            colorArgb = 0xFF1565C0.toInt(),
                        )
                    ),
                    isArchivedItem = true,
                    parentName = "Work",
                    windowInfo = WindowInfo(
                        widthSizeClass = WindowWidthSizeClass.Compact,
                        heightSizeClass = WindowHeightSizeClass.Medium,
                        isLandscape = false,
                        isImeVisible = false
                    )
                )
            }
        }
    }
}
