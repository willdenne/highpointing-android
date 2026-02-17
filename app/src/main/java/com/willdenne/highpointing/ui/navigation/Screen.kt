package com.willdenne.highpointing.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface Screen : NavKey {
    @Serializable
    object Home : Screen

    @Serializable
    data class HighPoint(val state: String) : Screen
}