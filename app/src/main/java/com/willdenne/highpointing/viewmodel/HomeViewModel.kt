package com.willdenne.highpointing.viewmodel

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.willdenne.highpointing.remote.HighPointRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val highPointRepository: HighPointRepository
) : ViewModel() {

    var listState: LazyListState? = null

    private val _uiState: MutableStateFlow<HomeScreenState> = MutableStateFlow(
        HomeScreenState.Loading
    )
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            if (highPointRepository.getAndSaveHighPoints().isFailure) {
                Timber.d("Display a toast?")
                if (highPointRepository.highPoints.firstOrNull().isNullOrEmpty()) {
                    _uiState.value =
                        HomeScreenState.Error("Unable to load high points. Please check your connection and try again.")
                }
            }
        }
        viewModelScope.launch {
            highPointRepository.highPoints.collect { highPoints ->
                val homeUiModel = HomeUiModel(
                    highPoints = highPoints.map {
                        HomeHighPoint(
                            name = it.name,
                            state = it.state,
                            urlKey = it.urlKey,
                            elevation = it.elevation,
                            timeInMillis = it.timeStamp
                        )
                    },
                    totalHighPoints = highPoints.size,
                    totalElevation = highPoints.sumOf { it.elevation },
                    sortMode = SortMode.ELEVATION_HIGH
                )
                _uiState.value = HomeScreenState.Success(homeUiModel)
            }
        }
    }

    fun setSortMode(sortMode: SortMode) {
        val currentState = _uiState.value
        if (currentState is HomeScreenState.Success) {
            val sortedHighPoints = when (sortMode) {
                SortMode.ELEVATION_HIGH -> currentState.homeUiModel.highPoints.sortedByDescending { it.elevation }
                SortMode.ELEVATION_LOW -> currentState.homeUiModel.highPoints.sortedBy { it.elevation }
                SortMode.PEAK_ALPHA -> currentState.homeUiModel.highPoints.sortedBy { it.name }
                SortMode.STATE_ALPHA -> currentState.homeUiModel.highPoints.sortedBy { it.state }
                SortMode.DATE -> currentState.homeUiModel.highPoints.sortedByDescending { it.timeInMillis }
            }
            _uiState.value = HomeScreenState.Success(
                homeUiModel = currentState.homeUiModel.copy(
                    highPoints = sortedHighPoints,
                    sortMode = sortMode
                )
            )
        }
    }
}

sealed class HomeScreenState {
    object Loading : HomeScreenState()
    data class Success(val homeUiModel: HomeUiModel) : HomeScreenState()
    data class Error(val message: String) : HomeScreenState()
}

data class HomeUiModel(
    val highPoints: List<HomeHighPoint>,
    val totalHighPoints: Int,
    val totalElevation: Int,
    val sortMode: SortMode
)

enum class SortMode {
    ELEVATION_HIGH,
    ELEVATION_LOW,
    PEAK_ALPHA,
    STATE_ALPHA,
    DATE
}

data class HomeHighPoint(
    val name: String,
    val state: String,
    val urlKey: String,
    val elevation: Int,
    val timeInMillis: Long
)

