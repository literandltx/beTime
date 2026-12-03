
package com.literandltx.betime.ui.screens.colorpicker

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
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
import kotlin.math.atan2
import kotlin.math.min
import kotlin.math.sqrt
import androidx.core.graphics.toColorInt
import com.literandltx.betime.ui.theme.card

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
            Column {
                CenterAlignedTopAppBar(
                    title = {
                        Text("Colors")
                    },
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

                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface
            ) {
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
                        .padding(start = 16.dp, end = 16.dp, bottom = 36.dp)
                        .height(52.dp),
                    shape = MaterialTheme.shapes.card
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null
                    )
                    Spacer(Modifier.size(8.dp))
                    Text("Add color")
                }
            }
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
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    if (colors.isEmpty()) {
                        Text(
                            text = "No saved colors yet",
                            modifier = Modifier.padding(20.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            maxItemsInEachRow = 8,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            colors.forEach { color ->
                                val isSelected = color.id == selectedColorId

                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(color.colorArgb))
                                        .border(
                                            width = if (isSelected) 3.dp else 1.dp,
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant
                                            },
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            selectedColorId = color.id
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .background(
                                                    Color.Black.copy(alpha = 0.3f),
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected color",
                                                tint = Color.White,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = hex,
                    onValueChange = { value ->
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
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    trailingIcon = {
                        Box(
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(currentColor)
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant,
                                    RoundedCornerShape(10.dp)
                                )
                        )
                    }
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        ColorWheel(
                            hue = hue,
                            saturation = saturation,
                            selectedColor = currentColor,
                            onColorChange = { newHue, newSaturation ->
                                hue = newHue
                                saturation = newSaturation
                            },
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .aspectRatio(1f)
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Brightness",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    text = "${(brightness * 100).toInt()}%",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }

                            Slider(
                                value = brightness,
                                onValueChange = { brightness = it },
                                valueRange = 0f..1f
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorWheel(
    hue: Float,
    saturation: Float,
    selectedColor: Color,
    onColorChange: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val hueColors = remember {
        listOf(
            Color.Red,
            Color.Yellow,
            Color.Green,
            Color.Cyan,
            Color.Blue,
            Color.Magenta,
            Color.Red
        )
    }

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val center = Offset(
                        size.width / 2f,
                        size.height / 2f
                    )
                    val radius = min(size.width, size.height) / 2f - 12.dp.toPx()

                    val dx = offset.x - center.x
                    val dy = offset.y - center.y

                    val angle = Math.toDegrees(
                        atan2(dy, dx).toDouble()
                    ).toFloat()

                    val newHue = (angle + 360f) % 360f
                    val newSaturation = (
                            sqrt(dx * dx + dy * dy) / radius
                            ).coerceIn(0f, 1f)

                    onColorChange(newHue, newSaturation)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    val center = Offset(
                        size.width / 2f,
                        size.height / 2f
                    )
                    val radius = min(size.width, size.height) / 2f - 12.dp.toPx()

                    val dx = change.position.x - center.x
                    val dy = change.position.y - center.y

                    val angle = Math.toDegrees(
                        atan2(dy, dx).toDouble()
                    ).toFloat()

                    val newHue = (angle + 360f) % 360f
                    val newSaturation = (
                            sqrt(dx * dx + dy * dy) / radius
                            ).coerceIn(0f, 1f)

                    onColorChange(newHue, newSaturation)
                }
            }
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = min(size.width, size.height) / 2f - 12.dp.toPx()

        drawCircle(
            brush = Brush.sweepGradient(hueColors),
            radius = radius,
            center = center
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color.Transparent),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )

        val angle = Math.toRadians(hue.toDouble())

        val selectedPosition = Offset(
            x = center.x + (kotlin.math.cos(angle) * radius * saturation).toFloat(),
            y = center.y + (kotlin.math.sin(angle) * radius * saturation).toFloat()
        )

        drawCircle(
            color = Color.Black.copy(alpha = 0.25f),
            radius = 12.dp.toPx(),
            center = selectedPosition,
            style = Stroke(width = 3.dp.toPx())
        )

        drawCircle(
            color = Color.White,
            radius = 10.dp.toPx(),
            center = selectedPosition,
            style = Stroke(width = 3.dp.toPx())
        )

        drawCircle(
            color = selectedColor,
            radius = 7.dp.toPx(),
            center = selectedPosition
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
            Box(
                modifier = Modifier.padding(
                    dimensionResource(R.dimen.padding_content_horizontal)
                )
            ) {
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
