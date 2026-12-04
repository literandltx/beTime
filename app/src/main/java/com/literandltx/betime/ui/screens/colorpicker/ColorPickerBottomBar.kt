package com.literandltx.betime.ui.screens.colorpicker

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.literandltx.betime.data.model.LabelColor
import com.literandltx.betime.ui.theme.card

@Composable
fun ColorPickerBottomBar(
    colors: List<LabelColor>,
    currentColor: Color,
    onAddColor: (LabelColor) -> Unit
) {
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
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = 36.dp
                )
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
