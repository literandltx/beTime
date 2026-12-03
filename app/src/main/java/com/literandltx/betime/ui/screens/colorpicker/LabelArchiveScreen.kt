
package com.literandltx.betime.ui.screens.colorpicker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.literandltx.betime.R
import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.data.preferences.AppThemeMode
import com.literandltx.betime.data.preferences.AppThemeModeProvider
import com.literandltx.betime.ui.AppViewModelProvider
import com.literandltx.betime.ui.theme.TimerTheme
import java.util.Locale

@Composable
fun ColorPickerScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ColorPickerViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )
) {
    val uiState by viewModel.colorPickerUiState.collectAsStateWithLifecycle()

    ColorPickerContent(
        colors = uiState.labelColorList,
        onBackClick = onBackClick,
        onAddColor = viewModel::insert,
        onDeleteColor = viewModel::delete,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ColorPickerContent(
    colors: List<LabelColor>,
    onBackClick: () -> Unit,
    onAddColor: (LabelColor) -> Unit,
    onDeleteColor: (LabelColor) -> Unit,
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
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Colors") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            selectedColor?.let(onDeleteColor)
                        },
                        enabled = selectedColor != null
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete selected color"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    val nextOrderIndex =
                        (colors.maxOfOrNull { it.orderIndex } ?: -1) + 1

                    onAddColor(
                        LabelColor(
                            colorArgb = currentColor.toArgb(),
                            orderIndex = nextOrderIndex
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(52.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = null
                )
                Spacer(Modifier.size(8.dp))
                Text("Add color")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Saved colors",
                    style = MaterialTheme.typography.titleMedium
                )

                if (colors.isEmpty()) {
                    Text(
                        text = "No saved colors yet",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        maxItemsInEachRow = 10,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        colors.forEach { color ->
                            val isSelected = color.id == selectedColorId

                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(color.colorArgb))
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(
                                                2.dp,
                                                MaterialTheme.colorScheme.primary,
                                                CircleShape
                                            )
                                        } else {
                                            Modifier.border(
                                                1.dp,
                                                MaterialTheme.colorScheme.outlineVariant,
                                                CircleShape
                                            )
                                        }
                                    )
                                    .clickable {
                                        selectedColorId = color.id
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Preview",
                    style = MaterialTheme.typography.titleMedium
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(currentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = hex,
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            ColorSlider(
                title = "Hue",
                value = hue,
                valueRange = 0f..360f,
                valueLabel = "${hue.toInt()}°",
                onValueChange = { hue = it }
            )

            ColorSlider(
                title = "Saturation",
                value = saturation,
                valueRange = 0f..1f,
                valueLabel = "${(saturation * 100).toInt()}%",
                onValueChange = { saturation = it }
            )

            ColorSlider(
                title = "Brightness",
                value = brightness,
                valueRange = 0f..1f,
                valueLabel = "${(brightness * 100).toInt()}%",
                onValueChange = { brightness = it }
            )

            OutlinedTextField(
                value = hex,
                onValueChange = { value ->
                    hex = value.uppercase()

                    if (hex.matches(Regex("#[0-9A-F]{6}"))) {
                        runCatching {
                            val parsed = android.graphics.Color.parseColor(hex)
                            val hsv = FloatArray(3)
                            android.graphics.Color.colorToHSV(parsed, hsv)

                            hue = hsv[0]
                            saturation = hsv[1]
                            brightness = hsv[2]
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("HEX color") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

@Composable
private fun ColorSlider(
    title: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    valueLabel: String,
    onValueChange: (Float) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall
        )

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange
        )

        Text(
            text = valueLabel,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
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
            Box(modifier = Modifier.padding(dimensionResource(R.dimen.padding_content_horizontal))) {
                ColorPickerContent(
                    colors = listOf(
                        LabelColor(id = 1, colorArgb = 0xFF3478F6.toInt(), orderIndex = 0),
                        LabelColor(id = 2, colorArgb = 0xFFF34F59.toInt(), orderIndex = 1),
                        LabelColor(id = 3, colorArgb = 0xFF4CAF50.toInt(), orderIndex = 2),
                        LabelColor(id = 4, colorArgb = 0xFFFFB900.toInt(), orderIndex = 3),
                        LabelColor(id = 5, colorArgb = 0xFFAB47BC.toInt(), orderIndex = 4),
                        LabelColor(id = 6, colorArgb = 0xFFFF7043.toInt(), orderIndex = 5),
                        LabelColor(id = 7, colorArgb = 0xFF26A69A.toInt(), orderIndex = 6),
                        LabelColor(id = 8, colorArgb = 0xFFEC407A.toInt(), orderIndex = 7)
                    ),
                    onBackClick = {},
                    onAddColor = {},
                    onDeleteColor = {}
                )
            }
        }
    }
}
