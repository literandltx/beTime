package com.literandltx.betime.ui.screens.labelarchive

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.literandltx.betime.R
import com.literandltx.betime.ui.shared.BackHeader

@Composable
fun LabelArchiveHeader(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHeader(
        title = stringResource(R.string.labelsArchiveTitle),
        onBackClick = onBackClick,
        modifier = modifier
    )
}
