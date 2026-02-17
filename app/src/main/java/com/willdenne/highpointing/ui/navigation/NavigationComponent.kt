package com.willdenne.highpointing.ui.navigation

import androidx.compose.runtime.Composable
import com.willdenne.highpointing.ui.screen.HighPointScreen
import com.willdenne.highpointing.ui.screen.HomeScreen

@Composable
fun NavigationComponent(
    viewModel: NavigationViewModel
) {
    val backStack = viewModel.backStack
    when (val screen = backStack.last()) {
        is Screen.Home -> HomeScreen(onNavigate = { viewModel.navigate(Screen.HighPoint(it)) })
        is Screen.HighPoint -> HighPointScreen(state = screen.state, onBack = { viewModel.popBackStack() })
    }
}
