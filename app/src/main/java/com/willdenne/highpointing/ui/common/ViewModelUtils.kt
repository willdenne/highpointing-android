package com.willdenne.highpointing.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner

@Composable
fun rememberScopedViewModelStoreOwner(key: Any? = null): ViewModelStoreOwner {
    val parent = LocalViewModelStoreOwner.current
    val viewModelStore = remember(key) { ViewModelStore() }
    DisposableEffect(viewModelStore) {
        onDispose {
            viewModelStore.clear()
        }
    }
    return remember(viewModelStore, parent) {
        object : ViewModelStoreOwner, HasDefaultViewModelProviderFactory {
            override val viewModelStore: ViewModelStore = viewModelStore

            override val defaultViewModelProviderFactory: ViewModelProvider.Factory
                get() = (parent as? HasDefaultViewModelProviderFactory)?.defaultViewModelProviderFactory
                    ?: ViewModelProvider.NewInstanceFactory()

            override val defaultViewModelCreationExtras: CreationExtras
                get() = (parent as? HasDefaultViewModelProviderFactory)?.defaultViewModelCreationExtras
                    ?: CreationExtras.Empty
        }
    }
}
