package com.literandltx.betime.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

val Shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

val Shapes.smallElement: Shape
    get() = RoundedCornerShape(6.dp)

val Shapes.chip: Shape
    get() = small

val Shapes.card: Shape
    get() = medium

val Shapes.dialog: Shape
    get() = extraLarge

val Shapes.badge: Shape
    get() = CircleShape
