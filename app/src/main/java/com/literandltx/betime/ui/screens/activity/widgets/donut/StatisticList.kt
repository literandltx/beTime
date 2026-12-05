package com.literandltx.betime.ui.screens.activity.widgets.donut

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SubdirectoryArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.literandltx.betime.R
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.ui.shared.LabelIcon
import com.literandltx.betime.util.formatDetailedTime

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RowStatsList(
    stats: Map<LabelWithColor?, Int>,
    modifier: Modifier = Modifier,
    initialShowPercentage: Boolean = false
) {
    var showPercentage by remember { mutableStateOf(initialShowPercentage) }
    val sortedStats = remember(stats) {
        stats.entries
            .filter { it.value > 0 }
            .sortedByDescending { it.value }
    }
    val totalTimeAll = remember(sortedStats) {
        sortedStats.sumOf { it.value }
    }
    val scrollState = rememberScrollState()

    FlowRow(
        modifier = modifier
            .verticalScroll(scrollState)
            .clickable { showPercentage = !showPercentage },
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        sortedStats.forEach { (labelWithColor, time) ->
            StatsListItem(
                labelWithColor = labelWithColor,
                time = time,
                showPercentage = showPercentage,
                totalTimeAll = totalTimeAll,
                inFlowRow = true
            )
        }
    }
}

@Composable
fun ColumnStatsList(
    stats: Map<LabelWithColor?, Int>,
    modifier: Modifier = Modifier,
    initialShowPercentage: Boolean = false
) {
    var showPercentage by remember { mutableStateOf(initialShowPercentage) }
    val sortedStats = remember(stats) {
        stats.entries
            .filter { it.value > 0 }
            .sortedByDescending { it.value }
    }
    val totalTimeAll = remember(sortedStats) {
        sortedStats.sumOf { it.value }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .clickable { showPercentage = !showPercentage },
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(
            items = sortedStats,
            key = { (labelWithColor, _) -> labelWithColor?.label?.id ?: -1L }
        ) { (labelWithColor, time) ->
            StatsListItem(
                labelWithColor = labelWithColor,
                time = time,
                showPercentage = showPercentage,
                totalTimeAll = totalTimeAll,
                inFlowRow = false,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun StatsListItem(
    labelWithColor: LabelWithColor?,
    time: Int,
    showPercentage: Boolean,
    totalTimeAll: Int,
    modifier: Modifier = Modifier,
    inFlowRow: Boolean = false
) {
    val context = LocalContext.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.padding(vertical = if (inFlowRow) 2.dp else 4.dp)
    ) {
        if (labelWithColor?.label?.parentId != null) {
            Icon(
                imageVector = Icons.Outlined.SubdirectoryArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(14.dp)
                    .padding(end = 2.dp)
            )
        }

        LabelIcon(tint = labelWithColor?.color?.composeColor)

        Spacer(modifier = Modifier.width(6.dp))

        val labelName = labelWithColor?.label?.name ?: stringResource(R.string.noLabelMessage)
        val displayValue = formatStatDisplayValue(
            labelName = labelName,
            time = time,
            totalTimeAll = totalTimeAll,
            showPercentage = showPercentage,
            formattedTime = formatDetailedTime(time, context = context)
        )

        val textModifier = if (inFlowRow) {
            Modifier
        } else {
            Modifier.weight(1f)
        }

        Text(
            text = displayValue,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = if (inFlowRow) 1 else 2,
            overflow = TextOverflow.Ellipsis,
            modifier = textModifier
        )
    }
}

private fun formatStatDisplayValue(
    labelName: String,
    time: Int,
    totalTimeAll: Int,
    showPercentage: Boolean,
    formattedTime: String
): String {
    if (!showPercentage || totalTimeAll <= 0) {
        return "$labelName: $formattedTime"
    }

    val percentage = (time.toFloat() / totalTimeAll) * 100f
    val formattedPercentage = if (percentage in 0f..<0.1f) {
        "<0.1%"
    } else {
        "%.1f%%".format(percentage)
    }
    return "$labelName: $formattedPercentage"
}
