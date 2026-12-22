package com.literandltx.betime.ui.screens.labelarchive

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.literandltx.betime.data.model.Label
import com.literandltx.betime.data.model.LabelWithColor
import com.literandltx.betime.ui.AppViewModelProvider
import com.literandltx.betime.ui.shared.window.LocalWindowInfo
import com.literandltx.betime.ui.shared.window.WindowInfo

@Composable
fun LabelArchiveScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LabelArchiveViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.labelArchiveUiState.collectAsStateWithLifecycle()
    val windowInfo = LocalWindowInfo.current

    LabelArchiveContent(
        labels = uiState.labelList,
        windowInfo = windowInfo,
        onBackClick = onBackClick,
        onUnarchiveLabel = viewModel::setAsUnarchived,
        modifier = modifier
    )
}

@Composable
private fun LabelArchiveContent(
    labels: List<LabelWithColor>,
    onBackClick: () -> Unit,
    onUnarchiveLabel: (Label) -> Unit,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            LabelArchiveHeader(
                onBackClick = onBackClick,
                windowInfo = windowInfo
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(
                    start = 12.dp,
                    end = 12.dp,
                    top = 12.dp,
                    bottom = 24.dp
                )
        ) {
            ArchiveLabelsList(
                labels = labels,
                windowInfo = windowInfo,
                onUnarchiveLabel = onUnarchiveLabel,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
