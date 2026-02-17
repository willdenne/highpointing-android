@file:OptIn(ExperimentalMaterial3Api::class)

package com.willdenne.highpointing.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import coil3.compose.AsyncImage
import com.willdenne.highpointing.R
import com.willdenne.highpointing.ui.common.Loading
import com.willdenne.highpointing.ui.common.rememberScopedViewModelStoreOwner
import com.willdenne.highpointing.viewmodel.HighPointScreenState
import com.willdenne.highpointing.viewmodel.HighPointUiModel
import com.willdenne.highpointing.viewmodel.HighPointViewModel
import java.util.Locale

@Composable
fun HighPointScreen(
    state: String,
    onBack: () -> Unit
) {
    val viewModelStoreOwner = rememberScopedViewModelStoreOwner(key = state)
    CompositionLocalProvider(
        LocalViewModelStoreOwner provides viewModelStoreOwner
    ) {
        val viewModel = hiltViewModel(
            creationCallback = { factory: HighPointViewModel.Factory ->
                factory.create(state)
            }
        )
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        when (uiState) {
            is HighPointScreenState.Loading -> {
                Loading()
            }
            is HighPointScreenState.Success -> {
                HighPointScreenContent(
                    highPointUiModel = (uiState as HighPointScreenState.Success).highPoint,
                    onBack = onBack,
                    selectImage = { imageUrl ->
                        viewModel.selectImage(imageUrl)
                    }
                )
            }
        }
    }
}

@Composable
fun HighPointScreenContent(
    highPointUiModel: HighPointUiModel,
    onBack: () -> Unit,
    selectImage: (String) -> Unit
) {
    BackHandler {
        onBack()
    }
    Scaffold(
        modifier = Modifier.padding(horizontal = 16.dp),
        topBar = {
            TopAppBar(
                title = { Text(text = highPointUiModel.name) },
                navigationIcon = {
                    IconButton(onClick = { onBack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back Button"
                        )
                    }
                },
                windowInsets = WindowInsets(0,0,0,0)
            )
        },
        contentWindowInsets = WindowInsets(0,0,0,0)
    ) { padding ->
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(scrollState)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = highPointUiModel.imageFlag,
                    contentDescription = "Flag of ${highPointUiModel.state}",
                    modifier = Modifier
                        .height(height = 64.dp)
                        .aspectRatio(1f),
                )
                Text(
                    text = highPointUiModel.state,
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
            Text(
                text = stringResource(
                    R.string.elevation_ft,
                    String.format(Locale.US, "%,d", highPointUiModel.elevation)
                ),
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = stringResource(
                    R.string.visited,
                    highPointUiModel.dateStamp
                ),
                style = MaterialTheme.typography.headlineSmall
            )
            AsyncImage(
                model = highPointUiModel.selectedImage,
                contentDescription = "Photo of ${highPointUiModel.name}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .padding(vertical = 16.dp),
            )
            Row (
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AsyncImage(
                    model = highPointUiModel.image1,
                    contentDescription = "Photo of ${highPointUiModel.name}",
                    modifier = Modifier
                        .weight(1f)
                        .height(100.dp)
                        .clickable {
                            selectImage(highPointUiModel.image1)
                        },
                )
                AsyncImage(
                    model = highPointUiModel.image2,
                    contentDescription = "Photo of ${highPointUiModel.name}",
                    modifier = Modifier
                        .weight(1f)
                        .height(100.dp)
                        .clickable {
                            selectImage(highPointUiModel.image2)
                        }
                )
                AsyncImage(
                    model = highPointUiModel.imageSelf,
                    contentDescription = "Selfie at ${highPointUiModel.name}",
                    modifier = Modifier
                        .weight(1f)
                        .height(100.dp)
                        .clickable {
                            selectImage(highPointUiModel.imageSelf)
                        }
                )
            }
            Text(
                text = highPointUiModel.desc1,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 16.dp)
            )
            Text(
                text = highPointUiModel.desc2,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }
    }
}

@Preview
@Composable
fun HighPointScreenPreview() {
    HighPointScreenContent(
        highPointUiModel = HighPointUiModel(
            name = "Mt Rainier",
            elevation = 14321,
            state = "Washington",
            dateStamp = "2024-06-01",
            desc1 = "This is a test description for the high point.",
            desc2 = "This is a second test description for the high point.",
            image1 = "https://mdenne.dev/static/colorado_columbines.jpeg",
            image2 = "https://mdenne.dev/static/colorado_columbines.jpeg",
            imageSelf = "https://mdenne.dev/static/colorado_columbines.jpeg",
            imageFlag = "https://flagpedia.net/data/us/w1160/ak.png"
        ),
        onBack = {},
        selectImage = {}
    )
}