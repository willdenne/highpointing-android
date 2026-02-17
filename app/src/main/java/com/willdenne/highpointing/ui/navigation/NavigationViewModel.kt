package com.willdenne.highpointing.ui.navigation

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NavigationViewModel @Inject constructor(): ViewModel() {
    val backStack = mutableStateListOf<Screen>(Screen.Home)

        fun navigate(screen: Screen) {
            backStack.add(screen)
        }

        fun popBackStack() {
            if (backStack.size > 1) {
                backStack.removeAt(backStack.lastIndex)
            }
        }
}