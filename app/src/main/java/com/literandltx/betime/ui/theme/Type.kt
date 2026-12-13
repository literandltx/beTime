package com.literandltx.betime.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.literandltx.betime.R
import com.literandltx.betime.ui.shared.window.WindowMode

val Montserrat = FontFamily(
    Font(R.font.montserrat_regular, FontWeight.Normal),
    Font(R.font.montserrat_bold, FontWeight.Bold)
)

val NotoSansMono = FontFamily(
    Font(R.font.noto_sans_mono_thin, FontWeight.Thin),
    Font(R.font.noto_sans_mono_extra_light, FontWeight.ExtraLight),
    Font(R.font.noto_sans_mono_light, FontWeight.Light),
    Font(R.font.noto_sans_mono_regular, FontWeight.Normal)
)

val GoogleSansMono = FontFamily(
    Font(R.font.google_sans_code_light, FontWeight.Light),
    Font(R.font.google_sans_code_regular, FontWeight.Normal),
    Font(R.font.google_sans_code_medium, FontWeight.Medium),
)


private val BaseSans = TextStyle(fontFamily = Montserrat, fontWeight = FontWeight.Normal)

//private val BaseMono = TextStyle(fontFamily = GoogleSansMono, fontWeight = FontWeight.Normal)
private val BaseMono = TextStyle(fontFamily = NotoSansMono, fontWeight = FontWeight.Normal)

@Composable
fun rememberAdaptiveTypography(windowMode: WindowMode): Typography {
    val scale = when (windowMode) {
        WindowMode.SMALL_PORTRAIT,
        WindowMode.SMALL_LANDSCAPE -> 1f
        WindowMode.LARGE -> 1.2f
        WindowMode.EXTRA_LARGE -> 1.4f
    }

    return remember(scale) {
        Typography(
            displayLarge = BaseMono.copy(
                fontSize = 36.sp * scale,
                fontWeight = FontWeight.Light
            ),
            displayMedium = BaseMono.copy(
                fontSize = 24.sp * scale,
                fontWeight = FontWeight.Light
            ),
            displaySmall = BaseMono.copy(
                fontSize = 20.sp * scale,
                fontWeight = FontWeight.Light
            ),

            headlineLarge = BaseMono.copy(
                fontSize = 20.sp * scale
            ),
            headlineMedium = BaseMono.copy(
                fontSize = 16.sp * scale
            ),
            headlineSmall = BaseMono.copy(
                fontSize = 14.sp * scale
            ),

            titleLarge = BaseSans.copy(
                fontSize = 20.sp * scale
            ),
            titleMedium = BaseSans.copy(
                fontSize = 16.sp * scale
            ),
            titleSmall = BaseSans.copy(
                fontSize = 14.sp * scale
            ),

            bodyLarge = BaseSans.copy(
                fontSize = 14.sp * scale
            ),
            bodyMedium = BaseSans.copy(
                fontSize = 12.sp * scale
            ),
            bodySmall = BaseSans.copy(
                fontWeight = FontWeight.Light,
                fontSize = 10.sp * scale
            ),

            labelMedium = BaseSans.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp * scale
            ),
            labelSmall = BaseSans.copy(
                fontWeight = FontWeight.Light,
                fontSize = 12.sp * scale
            )
        )
    }
}
