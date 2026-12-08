package com.literandltx.betime.ui.screens.colorpicker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.literandltx.betime.R
import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.data.preferences.AppThemeMode
import com.literandltx.betime.data.preferences.AppThemeModeProvider
import com.literandltx.betime.ui.AppViewModelProvider
import com.literandltx.betime.ui.shared.AppSnackbar
import com.literandltx.betime.ui.theme.TimerTheme
import com.literandltx.betime.ui.shared.sampleColors
import com.literandltx.betime.ui.shared.window.WindowInfo
import java.util.Locale

@Composable
fun ColorPickerScreen(
    onBackClick: () -> Unit,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier,
    viewModel: ColorPickerViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )
) {
    val uiState by viewModel.colorPickerUiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val errorColorInUseMessage = stringResource(R.string.error_color_in_use)

    LaunchedEffect(viewModel.events) {
        viewModel.events.collect { event ->
            when (event) {
                is ColorPickerEvent.ShowSnackbar -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = errorColorInUseMessage,
                        actionLabel = event.actionLabel
                    )
                }
            }
        }
    }

    ColorPickerContent(
        colors = uiState.labelColorList,
        snackbarHostState = snackbarHostState,
        onBackClick = onBackClick,
        onAddColor = viewModel::insert,
        onDeleteColor = viewModel::delete,
        windowInfo = windowInfo,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorPickerContent(
    colors: List<LabelColor>,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onAddColor: (LabelColor) -> Unit,
    onDeleteColor: (LabelColor) -> Unit,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier
) {
    var selectedColorId by rememberSaveable {
        mutableIntStateOf(colors.firstOrNull()?.id ?: -1)
    }

    var hue by remember { mutableFloatStateOf(220f) }
    var saturation by remember { mutableFloatStateOf(0.8f) }
    var brightness by remember { mutableFloatStateOf(0.95f) }
    var hex by remember { mutableStateOf("") }

    val selectedColor = colors.firstOrNull { it.id == selectedColorId }
    val currentColor = Color.hsv(hue, saturation, brightness)

    LaunchedEffect(colors) {
        if (colors.none { it.id == selectedColorId }) {
            selectedColorId = colors.firstOrNull()?.id ?: -1
        }
    }

    LaunchedEffect(selectedColorId) {
        selectedColor?.let {
            val hsv = FloatArray(3)
            android.graphics.Color.colorToHSV(it.colorArgb, hsv)
            hue = hsv[0]
            saturation = hsv[1]
            brightness = hsv[2]
        }
    }

    LaunchedEffect(hue, saturation, brightness) {
        hex = String.format(
            Locale.US,
            "#%06X",
            currentColor.toArgb() and 0xFFFFFF
        )
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                AppSnackbar(snackbarData = data)
            }
        },
        topBar = {
            ColorPickerHeader(
                selectedColor = selectedColor,
                onBackClick = onBackClick,
                onDeleteColor = onDeleteColor,
                windowInfo = windowInfo
            )
        },
        bottomBar = {
            ColorPickerBottomBar(
                colors = colors,
                currentColor = currentColor,
                onAddColor = onAddColor
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = dimensionResource(R.dimen.padding_content_horizontal),
                    vertical = 16.dp
                ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SavedColorsSection(
                colors = colors,
                selectedColorId = selectedColorId,
                onColorSelected = { selectedColorId = it }
            )

            HexColorSection(
                hex = hex,
                currentColor = currentColor,
                onHexChange = { value ->
                    val normalized = value.uppercase(Locale.US)
                    hex = normalized

                    if (normalized.matches(Regex("#[0-9A-F]{6}"))) {
                        val parsed = normalized.toColorInt()
                        val hsv = FloatArray(3)
                        android.graphics.Color.colorToHSV(parsed, hsv)

                        hue = hsv[0]
                        saturation = hsv[1]
                        brightness = hsv[2]
                    }
                }
            )

            ColorWheelSection(
                hue = hue,
                saturation = saturation,
                brightness = brightness,
                selectedColor = currentColor,
                onColorChange = { newHue, newSaturation ->
                    hue = newHue
                    saturation = newSaturation
                },
                onBrightnessChange = { brightness = it }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ColorPickerContentPreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background
        ) {
            ColorPickerContent(
                colors = sampleColors,
                onBackClick = {},
                onAddColor = {},
                onDeleteColor = {},
                snackbarHostState = SnackbarHostState(),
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
