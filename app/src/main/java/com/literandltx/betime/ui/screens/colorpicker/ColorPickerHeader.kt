package com.literandltx.betime.ui.screens.colorpicker

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.literandltx.betime.R
import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.ui.shared.BackHeader
import com.literandltx.betime.ui.shared.window.WindowInfo
import com.literandltx.betime.ui.shared.window.iconSize

@Composable
fun ColorPickerHeader(
    selectedColor: LabelColor?,
    windowInfo: WindowInfo,
    onBackClick: () -> Unit,
    onDeleteColor: (LabelColor) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHeader(
        title = stringResource(R.string.colorsTitle),
        onBackClick = onBackClick,
        windowInfo = windowInfo,
        dividerPadding = PaddingValues(0.dp),
        modifier = modifier,
        actions = {
            IconButton(
                onClick = {
                    selectedColor?.let(onDeleteColor)
                },
                enabled = selectedColor != null
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    modifier = Modifier.size(windowInfo.iconSize())
                )
            }
        }
    )
}
