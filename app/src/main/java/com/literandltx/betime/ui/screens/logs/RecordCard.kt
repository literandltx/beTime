package com.literandltx.betime.ui.screens.logs

import android.text.format.DateFormat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Dp
import com.literandltx.betime.R
import com.literandltx.betime.data.model.DateTimePickMode
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.data.model.TimerRecordWithLabel
import com.literandltx.betime.data.preferences.AppThemeMode
import com.literandltx.betime.data.preferences.AppThemeModeProvider
import com.literandltx.betime.ui.shared.LabelIcon
import com.literandltx.betime.ui.shared.RecordOptionsMenu
import com.literandltx.betime.ui.shared.window.WindowInfo
import com.literandltx.betime.ui.shared.window.iconSize
import com.literandltx.betime.ui.theme.TimerTheme
import com.literandltx.betime.ui.theme.card
import com.literandltx.betime.ui.shared.singleSampleTimerRecordWithDetails
import com.literandltx.betime.ui.shared.singleSampleTimerRecordDetailsWithoutLabel
import com.literandltx.betime.util.formatRecordTime
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun RecordCard(
    timerRecordWithDetails: TimerRecordWithLabel,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier,
    force24Hour: Boolean? = null,
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
) {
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
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = dimensionResource(R.dimen.padding_content_horizontal),
                    vertical = dimensionResource(R.dimen.padding_large)
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RecordCardInfo(
                timerRecordWithDetails = timerRecordWithDetails,
                force24Hour = force24Hour,
                windowInfo = windowInfo,
                modifier = Modifier.weight(1f)
            )
            RecordOptionsMenu(
                onEditClick = onEditClick,
                onDeleteClick = onDeleteClick,
                windowInfo = windowInfo
            )
        }
    }
}

@Composable
private fun RecordCardInfo(
    timerRecordWithDetails: TimerRecordWithLabel,
    force24Hour: Boolean?,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            Text(
                text = stringResource(
                    R.string.recordDurationFormat,
                    formatRecordTime(
                        totalSeconds = timerRecordWithDetails.record.value,
                        context = LocalContext.current
                    )
                ),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )

            RecordLabelBadge(
                label = timerRecordWithDetails.label,
                windowInfo = windowInfo
            )
        }

        FormattedTimerText(
            startTimestamp = timerRecordWithDetails.record.startTimestamp,
            dateTimeMode = timerRecordWithDetails.record.dateTimeMode,
            force24Hour = force24Hour
        )
    }
}

@Composable
private fun RecordLabelBadge(
    label: LabelWithColor?,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        LabelIcon(
            tint = label?.color?.composeColor,
            size = windowInfo.iconSize()
        )
        Text(
            text = label?.label?.name ?: stringResource(R.string.noLabelMessage),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FormattedTimerText(
    startTimestamp: Long,
    dateTimeMode: DateTimePickMode,
    force24Hour: Boolean?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val locale = LocalLocale.current
    val is24Hour = remember(context, force24Hour) {
        force24Hour ?: DateFormat.is24HourFormat(context)
    }

    val pattern = when (dateTimeMode) {
        DateTimePickMode.DATE_AND_TIME -> if (is24Hour) "MMM d, yyyy, HH:mm:ss" else "MMM d, yyyy, h:mm:ss a"
        DateTimePickMode.DATE_ONLY -> "MMM d, yyyy"
        DateTimePickMode.TIME_ONLY -> if (is24Hour) "HH:mm" else "h:mm a"
    }

    val formattedTime = remember(startTimestamp, locale, pattern) {
        if (startTimestamp <= 0L) {
            ""
        } else {
            val sdf = SimpleDateFormat(pattern, locale.platformLocale)
            sdf.format(Date(startTimestamp))
        }
    }

    if (formattedTime.isNotEmpty()) {
        Text(
            text = formattedTime,
            modifier = modifier,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
    }
}

@Preview(group = "Themes", showBackground = true)
@Composable
private fun RecordCardPreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.padding(dimensionResource(R.dimen.padding_content_horizontal))) {
                RecordCard(
                    timerRecordWithDetails = singleSampleTimerRecordWithDetails,
                    onEditClick = {},
                    onDeleteClick = {},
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

@Preview(group = "Edge Cases", showBackground = true)
@Composable
private fun RecordCardNoLabelPreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.padding(dimensionResource(R.dimen.padding_content_horizontal))) {
                RecordCard(
                    timerRecordWithDetails = singleSampleTimerRecordDetailsWithoutLabel,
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
