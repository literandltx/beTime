package com.literandltx.betime.ui.screens.colorpicker

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.literandltx.betime.R
import com.literandltx.betime.ui.theme.dialog
import kotlin.math.atan2
import kotlin.math.min
import kotlin.math.sqrt

@Composable
fun ColorWheelSection(
    hue: Float,
    saturation: Float,
    brightness: Float,
    selectedColor: Color,
    onColorChange: (Float, Float) -> Unit,
    onBrightnessChange: (Float) -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.dialog,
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
        modifier = Modifier.fillMaxWidth(),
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
                selectedColor = selectedColor,
                onColorChange = onColorChange,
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
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Slider(
                    value = brightness,
                    onValueChange = onBrightnessChange,
                    valueRange = 0f..1f
                )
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
