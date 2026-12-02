package com.literandltx.betime.ui.screens.labelarchive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.literandltx.betime.R
import com.literandltx.betime.data.model.Label

@Composable
fun ArchiveLabelsList(
    labels: List<Label>,
    onUnarchiveLabel: (Label) -> Unit,
    modifier: Modifier = Modifier
) {
    val labels = labels.filter { label -> label.isArchived }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        if (labels.isEmpty()) {
            item(key = "empty_state") {
                EmptyListItem()
            }
        } else {
            items(
                items = labels,
                key = { label -> label.id }
            ) { label ->
                if (label.isArchived) {
                    ArchivedLabelCard(
                        label = label,
                        onUnarchiveLabel = { onUnarchiveLabel(label) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyListItem(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.noItemsMessage),
            color = Color.Gray,
            fontSize = 16.sp
        )
    }
}
