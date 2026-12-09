package com.literandltx.betime.ui.screens.preset.timers

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.literandltx.betime.R
import com.literandltx.betime.data.preferences.AppThemeMode
import com.literandltx.betime.data.preferences.AppThemeModeProvider
import com.literandltx.betime.ui.shared.DeleteIcon
import com.literandltx.betime.ui.theme.TimerTheme
import com.literandltx.betime.ui.theme.card

@Composable
fun TimerCard(
    text: String,
    isEditing: Boolean,
    isActive: Boolean,
    onSelectClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.card
) {
    val primaryColor = MaterialTheme.colorScheme.primary

    val outlineColor = if (isActive) {
        primaryColor
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.24f)
    }

    val containerColor = if (isActive) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }

    val textColor = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface

    Box(
        modifier = modifier
            .padding(
                top = dimensionResource(R.dimen.padding_small),
                end = dimensionResource(R.dimen.padding_small)
            )
    ) {
        TimerCardContent(
            text = text,
            isActive = isActive,
            containerColor = containerColor,
            textColor = textColor,
            shape = shape,
            onSelectClick = onSelectClick
        )

        if (isEditing) {
            TimerDeleteBadge(
                isActive = isActive,
                primaryColor = primaryColor,
                outlineColor = outlineColor,
                onDeleteClick = onDeleteClick
            )
        }
    }
}

@Composable
private fun TimerCardContent(
    text: String,
    isActive: Boolean,
    containerColor: Color,
    textColor: Color,
    shape: Shape,
    onSelectClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onSelectClick,
        modifier = modifier,
        shape = shape,
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation)
        ),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(
            width = if (isActive) 1.dp else 0.dp,
            color = if (isActive) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .padding(dimensionResource(R.dimen.padding_large))
        ) {
            Text(
                text = text,
                color = textColor,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun BoxScope.TimerDeleteBadge(
    isActive: Boolean,
    primaryColor: Color,
    outlineColor: Color,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeOffset = 8.dp
    val circleColor = if (isActive) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val borderColor = if (isActive) {
        primaryColor.copy(alpha = 0.4f)
    } else {
        outlineColor
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .align(Alignment.TopEnd)
            .offset(x = badgeOffset, y = -badgeOffset)
            .size(dimensionResource(R.dimen.timer_delete_badge_size))
            .clip(CircleShape)
            .background(circleColor, CircleShape)
            .border(1.dp, borderColor, CircleShape)
            .clickable(onClick = onDeleteClick)
    ) {
        DeleteIcon(
            alphaAnim = 1f,
            contentDescription = stringResource(R.string.deleteAction),
        )
    }
}

@Preview(group = "States", showBackground = true)
@Composable
private fun TimerCardStatesPreview() {
    TimerTheme(themeMode = AppThemeMode.DARK) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large)),
                modifier = Modifier.padding(dimensionResource(R.dimen.padding_extra_large))
            ) {
                TimerCard(
                    text = "25m",
                    isEditing = false,
                    isActive = false,
                    onSelectClick = {},
                    onDeleteClick = {}
                )
                TimerCard(
                    text = "50m",
                    isEditing = false,
                    isActive = true,
                    onSelectClick = {},
                    onDeleteClick = {}
                )
                TimerCard(
                    text = "15m",
                    isEditing = true,
                    isActive = false,
                    onSelectClick = {},
                    onDeleteClick = {}
                )
                TimerCard(
                    text = "45m",
                    isEditing = true,
                    isActive = true,
                    onSelectClick = {},
                    onDeleteClick = {}
                )
            }
        }
    }
}

@Preview(group = "Themes", showBackground = true)
@Composable
private fun TimerCardModePreview(
    @PreviewParameter(AppThemeModeProvider::class) themeMode: AppThemeMode
) {
    TimerTheme(themeMode = themeMode) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.padding(dimensionResource(R.dimen.padding_extra_large))) {
                TimerCard(
                    text = "25m",
                    isEditing = true,
                    isActive = true,
                    onSelectClick = {},
                    onDeleteClick = {}
                )
            }
        }
    }
}
