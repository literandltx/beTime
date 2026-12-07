package com.literandltx.betime.ui.screens.activity.shared

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.data.preferences.AppThemeMode
import com.literandltx.betime.data.preferences.AppThemeModeProvider
import com.literandltx.betime.ui.shared.GenericModal
import com.literandltx.betime.ui.shared.SelectableChip
import com.literandltx.betime.ui.shared.window.WindowInfo
import com.literandltx.betime.ui.theme.TimerTheme
import com.literandltx.betime.util.preview.sampleLabels
import com.literandltx.betime.util.preview.sampleLabelsWithColor

@Composable
fun LabelSelectorModal(
    isOpen: Boolean,
    onDismissRequest: () -> Unit,
    labels: List<LabelWithColor>,
    selectedLabels: Set<LabelWithColor>,
    onLabelsChanged: (Set<LabelWithColor>) -> Unit,
    windowInfo: WindowInfo,
) {
    GenericModal(
        isVisible = isOpen,
        onDismissRequest = onDismissRequest,
        title = "Labels",
        windowInfo = windowInfo
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            labels.forEach { label ->
                val isSelected = selectedLabels.contains(label)

                SelectableChip(
                    text = label.label.name,
                    isSelected = isSelected,
                    onClick = {
                        val newSelected = if (isSelected) {
                            selectedLabels - label
                        } else {
                            selectedLabels + label
                        }
                        onLabelsChanged(newSelected)
                    },
                    borderColor = Color(label.color.colorArgb)
                )
            }
        }
    }
}

@Preview(name = "Activity Modals - Label Selector", showBackground = true, widthDp = 400, heightDp = 800)
@Composable
fun LabelSelectorModalFullscreenPreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            LabelSelectorModal(
                isOpen = true,
                onDismissRequest = {},
                labels = sampleLabelsWithColor,
                selectedLabels = setOf(sampleLabelsWithColor[0], sampleLabelsWithColor[2]),
                onLabelsChanged = {},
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
