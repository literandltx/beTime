package com.literandltx.betime.ui.screens.preset.timers

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.literandltx.betime.R
import com.literandltx.betime.data.preferences.AppThemeMode
import com.literandltx.betime.data.preferences.AppThemeModeProvider
import com.literandltx.betime.ui.shared.CloseIconButton
import com.literandltx.betime.ui.shared.ConfirmIconButton
import com.literandltx.betime.ui.shared.EditableTextField
import com.literandltx.betime.ui.theme.TimerTheme
import com.literandltx.betime.ui.theme.card

@Composable
fun EditorTimerCard(
    initialValue: Int,
    onConfirm: (value: Int) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = stringResource(R.string.timerValuePlaceholder),
) {
    val initialValueString = if (initialValue == 0) "" else initialValue.toString()
    val timerState = rememberTextFieldState(initialValueString)

    LaunchedEffect(initialValue) {
        val updatedValueString = if (initialValue == 0) "" else initialValue.toString()
        if (timerState.text.toString() != updatedValueString) {
            timerState.setTextAndPlaceCursorAtEnd(updatedValueString)
        }
    }

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val parsedValue = timerState.text.toString().toIntOrNull()
    val isConfirmEnabled = timerState.text.isNotBlank() && parsedValue != null

    val submitForm = {
        if (isConfirmEnabled) {
            onConfirm(parsedValue)
        }
    }

    Card(
        shape = MaterialTheme.shapes.card,
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(
            width = 0.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation)
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = dimensionResource(R.dimen.padding_content_horizontal),
                    vertical = dimensionResource(R.dimen.padding_medium)
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EditableTextField(
                state = timerState,
                placeholder = placeholder,
                inputTransformation = {
                    val text = asCharSequence().toString()
                    if (text.isNotEmpty() && text.toIntOrNull() == null) {
                        revertAllChanges()
                    }
                },
                cursorColor = MaterialTheme.colorScheme.primary,
                keyboardType = KeyboardType.Number,
                onConfirm = submitForm,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester)
            )
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_small)))
            ConfirmIconButton(
                onClick = submitForm,
                isEnabled = isConfirmEnabled,
                contentDescription = stringResource(R.string.confirmAction)
            )
            CloseIconButton(
                onClick = onCancel,
                contentDescription = stringResource(R.string.cancelAction)
            )
        }
    }
}

@Preview(group = "Themes", showBackground = true)
@Composable
private fun EditorTimerCardModePreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.padding(dimensionResource(R.dimen.padding_content_horizontal))) {
                EditorTimerCard(
                    initialValue = 25,
                    onConfirm = {},
                    onCancel = {}
                )
            }
        }
    }
}
