package com.literandltx.betime.ui.screens.preset.labels

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.literandltx.betime.R
import com.literandltx.betime.data.preferences.AppThemeMode
import com.literandltx.betime.data.preferences.AppThemeModeProvider
import com.literandltx.betime.ui.shared.AddIconButton
import com.literandltx.betime.ui.shared.ArchiveIconButton
import com.literandltx.betime.ui.shared.ColorPickerIconButton
import com.literandltx.betime.ui.shared.SectionHeader
import com.literandltx.betime.ui.shared.window.WindowInfo
import com.literandltx.betime.ui.shared.window.iconSize
import com.literandltx.betime.ui.theme.TimerTheme

@Composable
fun LabelsHeader(
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier,
    onStartAddClick: () -> Unit = {},
    onOpenArchiveClick: () -> Unit = {},
    onOpenColorPickerClick: () -> Unit = {}
) {
    val iconSize = windowInfo.iconSize()

    SectionHeader(
        title = stringResource(R.string.labelsHeaderTitle),
        modifier = modifier
    ) {
        AddIconButton(
            onClick = onStartAddClick,
            size = iconSize
        )
        ArchiveIconButton(
            onClick = onOpenArchiveClick,
            size = iconSize
        )
        ColorPickerIconButton(
            onClick = onOpenColorPickerClick,
            size = iconSize
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LabelsHeaderPreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                LabelsHeader(
                    windowInfo = WindowInfo(
                        widthSizeClass = WindowWidthSizeClass.Compact,
                        heightSizeClass = WindowHeightSizeClass.Medium,
                        isLandscape = false,
                        isImeVisible = false
                    ),
                    onStartAddClick = {},
                )
            }
        }
    }
}
