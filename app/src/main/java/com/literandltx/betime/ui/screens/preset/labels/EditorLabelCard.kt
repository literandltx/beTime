package com.literandltx.betime.ui.screens.preset.labels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.literandltx.betime.R
import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.data.preferences.AppThemeMode
import com.literandltx.betime.data.preferences.AppThemeModeProvider
import com.literandltx.betime.ui.shared.CloseIconButton
import com.literandltx.betime.ui.shared.ConfirmIconButton
import com.literandltx.betime.ui.shared.EditableTextField
import com.literandltx.betime.ui.shared.window.WindowInfo
import com.literandltx.betime.ui.shared.window.iconSize
import com.literandltx.betime.ui.theme.TimerTheme
import com.literandltx.betime.ui.theme.card
import com.literandltx.betime.ui.shared.sampleColors
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EditorLabelCard(
    initialName: String,
    initialColor: LabelColor,
    colors: List<LabelColor>,
    onConfirm: (name: String, color: LabelColor, parentId: Int?) -> Unit,
    onCancel: () -> Unit,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier,
    parentId: Int? = null,
    placeholder: String = stringResource(R.string.newLabelPlaceholder),
) {
    val iconSize = windowInfo.iconSize()
    val nameState = rememberTextFieldState(initialName)

    var selectedColor by remember(initialColor) {
        mutableStateOf(initialColor)
    }

    val focusRequester = remember { FocusRequester() }
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)

    LaunchedEffect(initialName) {
        if (nameState.text.toString() != initialName) {
            nameState.setTextAndPlaceCursorAtEnd(initialName)
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        delay(100.milliseconds)
        bringIntoViewRequester.bringIntoView()
    }

    LaunchedEffect(imeBottom) {
        if (imeBottom > 0) {
            delay(50.milliseconds)
            bringIntoViewRequester.bringIntoView()
        }
    }

    val submitForm = {
        onConfirm(nameState.text.toString().trim(), selectedColor, parentId)
    }

    Card(
        shape = MaterialTheme.shapes.card,
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(
            width = Dp.Hairline,
            color = MaterialTheme.colorScheme.outlineVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation)
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(start = if (parentId != null) 24.dp else 0.dp)
            .bringIntoViewRequester(bringIntoViewRequester)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = dimensionResource(R.dimen.padding_content_horizontal),
                    vertical = dimensionResource(R.dimen.padding_medium)
                ),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_extra_small))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocalOffer,
                    contentDescription = null,
                    tint = selectedColor.composeColor,
                    modifier = Modifier.size(iconSize)
                )
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_small)))
                EditableTextField(
                    state = nameState,
                    placeholder = placeholder,
                    cursorColor = selectedColor.composeColor,
                    onConfirm = submitForm,
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester)
                )
                ConfirmIconButton(
                    onClick = submitForm,
                    isEnabled = nameState.text.isNotBlank(),
                    contentDescription = stringResource(R.string.confirmAction),
                    size = iconSize
                )
                CloseIconButton(
                    onClick = onCancel,
                    contentDescription = stringResource(R.string.cancelAction),
                    size = iconSize
                )
            }

            LabelSelector(
                colors = colors,
                selectedColor = selectedColor,
                onColorSelected = { selectedColor = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, start = 16.dp, end = 16.dp)
            )
        }
    }
}

@Preview(group = "Themes", showBackground = true)
@Composable
private fun EditorLabelCardEditModePreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.padding(dimensionResource(R.dimen.padding_content_horizontal))) {
                EditorLabelCard(
                    initialName = "Deep Work",
                    initialColor = sampleColors[1],
                    onConfirm = { _, _, _ -> },
                    onCancel = {},
                    colors = sampleColors,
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
