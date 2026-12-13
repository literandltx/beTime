package com.literandltx.betime.ui.shared

import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLengthReject
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.then
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun EditableTextField(
    placeholder: String,
    modifier: Modifier = Modifier,
    state: TextFieldState = rememberTextFieldState(),
    inputTransformation: InputTransformation? = null,
    textStyle: TextStyle = MaterialTheme.typography.titleMedium,
    cursorColor: Color = MaterialTheme.colorScheme.primary,
    onConfirm: () -> Unit = {}
) {
    BaseEditableField(
        placeholder = placeholder,
        modifier = modifier,
        state = state,
        inputTransformation = inputTransformation,
        textStyle = textStyle,
        cursorColor = cursorColor,
        keyboardType = KeyboardType.Text,
        onConfirm = onConfirm
    )
}

@Composable
fun EditableNumberField(
    placeholder: String,
    modifier: Modifier = Modifier,
    state: TextFieldState = rememberTextFieldState(),
    maxLength: Int = 9, // 9 digits always fit into Int
    textStyle: TextStyle = MaterialTheme.typography.headlineMedium,
    cursorColor: Color = MaterialTheme.colorScheme.primary,
    onConfirm: () -> Unit = {}
) {
    BaseEditableField(
        placeholder = placeholder,
        modifier = modifier,
        state = state,
        inputTransformation = InputTransformation
            .maxLengthReject(maxLength)
            .then(DigitsOnly),
        textStyle = textStyle,
        cursorColor = cursorColor,
        keyboardType = KeyboardType.Number,
        onConfirm = onConfirm
    )
}

@Composable
private fun BaseEditableField(
    placeholder: String,
    modifier: Modifier,
    state: TextFieldState,
    inputTransformation: InputTransformation?,
    textStyle: TextStyle,
    cursorColor: Color,
    keyboardType: KeyboardType,
    onConfirm: () -> Unit
) {
    BasicTextField(
        state = state,
        modifier = modifier,
        inputTransformation = inputTransformation,
        textStyle = textStyle.copy(color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(cursorColor),
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = ImeAction.Done
        ),
        onKeyboardAction = { performDefaultAction ->
            if (state.text.isNotBlank()) {
                onConfirm()
            }
            performDefaultAction()
        },
        decorator = { innerTextField ->
            if (state.text.isEmpty()) {
                Text(
                    text = placeholder,
                    style = textStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            innerTextField()
        }
    )
}

private val DigitsOnly = InputTransformation {
    if (!asCharSequence().all { it.isDigit() }) revertAllChanges()
}
