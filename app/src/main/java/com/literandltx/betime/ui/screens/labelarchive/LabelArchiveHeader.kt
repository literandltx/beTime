package com.literandltx.betime.ui.screens.labelarchive

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.literandltx.betime.R
import com.literandltx.betime.ui.shared.BackHeader
import com.literandltx.betime.ui.shared.window.WindowInfo

@Composable
fun LabelArchiveHeader(
    onBackClick: () -> Unit,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier
) {
    BackHeader(
        title = stringResource(R.string.labelsArchiveTitle),
        onBackClick = onBackClick,
        windowInfo = windowInfo,
        dividerPadding = PaddingValues(0.dp),
        modifier = modifier,
    )
}
