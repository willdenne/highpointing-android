package com.willdenne.highpointing.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.willdenne.highpointing.remote.HighPointRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = HighPointViewModel.Factory::class)
class HighPointViewModel @AssistedInject constructor(
    @Assisted private val stateKey: String,
    private val highPointRepository: HighPointRepository
) : ViewModel() {

    private val _uiState: MutableStateFlow<HighPointScreenState> = MutableStateFlow(
        HighPointScreenState.Loading
    )
    val uiState = _uiState.asStateFlow()

    fun selectImage(imageUrl: String) {
        val currentState = _uiState.value
        if (currentState is HighPointScreenState.Success) {
            _uiState.value = currentState.copy(
                highPoint = currentState.highPoint.copy(
                    selectedImage = imageUrl
                )
            )
        }
    }
    
    init {
        viewModelScope.launch {
            val highPoint = highPointRepository.getHighPointByUrlKey(stateKey) ?: return@launch
            _uiState.value = HighPointScreenState.Success(
                HighPointUiModel(
                    name = highPoint.name,
                    elevation = highPoint.elevation,
                    state = highPoint.state,
                    dateStamp = highPoint.dateStamp,
                    desc1 = highPoint.desc1,
                    desc2 = highPoint.desc2,
                    image1 = highPoint.image1,
                    image2 = highPoint.image2,
                    imageSelf = highPoint.imageSelf,
                    imageFlag = "https://flagpedia.net/data/us/w1160/${getStateCode(highPoint.state)}.png"
                )
            )
        }
    }

    private fun getStateCode(name: String): String {
         val stateCode = when (name) {
            "Alabama" -> "al"
            "Alaska" -> "ak"
            "Arizona" -> "az"
            "Arkansas" -> "ar"
            "California" -> "ca"
            "Colorado" -> "co"
            "Connecticut" -> "ct"
            "Delaware" -> "de"
            "Florida" -> "fl"
            "Georgia" -> "ga"
            "Hawaii" -> "hi"
            "Idaho" -> "id"
            "Illinois" -> "il"
            "Indiana" -> "in"
            "Iowa" -> "ia"
            "Kansas" -> "ks"
            "Kentucky" -> "ky"
            "Louisiana" -> "la"
            "Maine" -> "me"
            "Maryland" -> "md"
            "Massachusetts" -> "ma"
            "Michigan" -> "mi"
            "Minnesota" -> "mn"
            "Mississippi" -> "ms"
            "Missouri" -> "mo"
            "Montana" -> "mt"
            "Nebraska" -> "ne"
            "Nevada" -> "nv"
            "New Hampshire" -> "nh"
            "New Jersey" -> "nj"
            "New Mexico" -> "nm"
            "New York" -> "ny"
            "North Carolina" -> "nc"
            "North Dakota" -> "nd"
            "Ohio" -> "oh"
            "Oklahoma" -> "ok"
            "Oregon" -> "or"
            "Pennsylvania" -> "pa"
            "Rhode Island" -> "ri"
            "South Carolina" -> "sc"
            "South Dakota" -> "sd"
            "Tennessee" -> "tn"
            "Texas" -> "tx"
            "Utah" -> "ut"
            "Vermont" -> "vt"
            "Virginia" -> "va"
            "Washington" -> "wa"
            "West Virginia" -> "wv"
            "Wisconsin" -> "wi"
            "Wyoming" -> "wy"
            else -> ""
        }
        return stateCode
    }

    @AssistedFactory
    interface Factory {
        fun create(stateKey: String): HighPointViewModel
    }
}

sealed class HighPointScreenState {
    data object Loading: HighPointScreenState()
    data class Success(val highPoint: HighPointUiModel): HighPointScreenState()
}

data class HighPointUiModel(
    val name: String,
    val elevation: Int,
    val state: String,
    val dateStamp: String,
    val desc1: String,
    val desc2: String,
    val image1: String,
    val image2: String,
    val imageSelf: String,
    val imageFlag: String,
    val selectedImage: String = image1
)