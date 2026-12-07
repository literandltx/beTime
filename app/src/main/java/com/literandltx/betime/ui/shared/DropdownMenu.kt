package com.literandltx.betime.ui.shared

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.SubdirectoryArrowRight
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.literandltx.betime.R
import com.literandltx.betime.ui.shared.window.WindowInfo
import com.literandltx.betime.ui.shared.window.iconSize

data class OptionMenuItem(
    @StringRes val resId: Int,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val enabled: Boolean = true
)

@Composable
fun OptionsMenu(
    items: List<OptionMenuItem>,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    if (items.isEmpty()) return

    val iconSize = windowInfo.iconSize()

    Box(modifier = modifier) {
        MoreOptionsIconButton(
            onClick = { expanded = true },
            modifier = Modifier.size(36.dp),
            size = iconSize
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(text = stringResource(item.resId)) },
                    onClick = {
                        expanded = false
                        item.onClick()
                    },
                    enabled = item.enabled,
                    leadingIcon = {
                        DropdownMenuIcon(
                            imageVector = item.icon,
                            size = iconSize
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun LabelOptionsMenu(
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onArchiveClick: () -> Unit,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier,
    onAddSubLabelClick: (() -> Unit)? = null
) {
    val items = remember(onEditClick, onDeleteClick, onArchiveClick, onAddSubLabelClick) {
        buildList {
            if (onAddSubLabelClick != null) {
                add(
                    OptionMenuItem(
                        resId = R.string.addSubLabelAction,
                        icon = Icons.Outlined.SubdirectoryArrowRight,
                        onClick = onAddSubLabelClick
                    )
                )
            }
            add(
                OptionMenuItem(
                    resId = R.string.editAction,
                    icon = Icons.Outlined.Edit,
                    onClick = onEditClick
                )
            )
            add(
                OptionMenuItem(
                    resId = R.string.archiveAction,
                    icon = Icons.Outlined.Archive,
                    onClick = onArchiveClick
                )
            )
            add(
                OptionMenuItem(
                    resId = R.string.deleteAction,
                    icon = Icons.Outlined.Delete,
                    onClick = onDeleteClick
                )
            )
        }
    }

    OptionsMenu(
        items = items,
        windowInfo = windowInfo,
        modifier = modifier
    )
}

@Composable
fun LabelArchiveOptionsMenu(
    onUnarchiveLabel: () -> Unit,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier,
) {
    val items = remember(onUnarchiveLabel) {
        buildList {
            add(
                OptionMenuItem(
                    resId = R.string.unarchiveAction,
                    icon = Icons.Outlined.Unarchive,
                    onClick = onUnarchiveLabel
                )
            )
        }
    }

    OptionsMenu(
        items = items,
        windowInfo = windowInfo,
        modifier = modifier
    )
}

@Composable
fun RecordOptionsMenu(
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier,
) {
    val items = remember(onEditClick, onDeleteClick) {
        buildList {
            add(
                OptionMenuItem(
                    resId = R.string.editAction,
                    icon = Icons.Outlined.Edit,
                    onClick = onEditClick
                )
            )
            add(
                OptionMenuItem(
                    resId = R.string.deleteAction,
                    icon = Icons.Outlined.Delete,
                    onClick = onDeleteClick
                )
            )
        }
    }

    OptionsMenu(
        items = items,
        windowInfo = windowInfo,
        modifier = modifier
    )
}
