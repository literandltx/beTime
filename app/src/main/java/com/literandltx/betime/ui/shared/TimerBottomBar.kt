package com.literandltx.betime.ui.shared

import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.literandltx.betime.R
import com.literandltx.betime.ui.screens.TimerScreen

@Composable
fun BottomBar(
    screens: List<TimerScreen>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit
) {
    NavigationBar(
        modifier = Modifier.height(
            dimensionResource(R.dimen.navigation_bar_height)
        )
    ) {
        screens.forEachIndexed { index, screen ->
            NavigationBarItem(
                selected = selectedIndex == index,
                onClick = {
                    onTabSelected(index)
                },
                icon = {
                    Icon(
                        painter = painterResource(id = screen.iconId),
                        contentDescription = screen.name
                    )
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BottomBarPreview() {
    MaterialTheme {
        BottomBar(
            screens = TimerScreen.entries,
            selectedIndex = 0,
            onTabSelected = {}
        )
    }
}
