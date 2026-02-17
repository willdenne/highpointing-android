package com.willdenne.highpointing.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.willdenne.highpointing.R
import com.willdenne.highpointing.ui.common.Loading
import com.willdenne.highpointing.viewmodel.HomeHighPoint
import com.willdenne.highpointing.viewmodel.HomeScreenState
import com.willdenne.highpointing.viewmodel.HomeUiModel
import com.willdenne.highpointing.viewmodel.HomeViewModel
import com.willdenne.highpointing.viewmodel.SortMode
import java.util.Locale

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
) {
    val viewModel = hiltViewModel<HomeViewModel>()
    if (viewModel.listState == null) {
        viewModel.listState = rememberLazyListState()
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    when (state) {
        is HomeScreenState.Loading -> {
            Loading()
        }

        is HomeScreenState.Success -> {
            HomeScreenContent(
                homeUiModel = (state as HomeScreenState.Success).homeUiModel,
                onNavigate = onNavigate,
                setSortMode = { sortMode ->
                    viewModel.setSortMode(sortMode)
                },
                listState = viewModel.listState!!
            )
        }

        is HomeScreenState.Error -> {
        }
    }
}

@Composable
fun HomeScreenContent(
    homeUiModel: HomeUiModel,
    onNavigate: (String) -> Unit,
    setSortMode: (SortMode) -> Unit,
    listState: LazyListState
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            Card(
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary),
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(R.string.ft, String.format(Locale.US, "%,d", homeUiModel.totalElevation)),
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.total_elevation),
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }
            Card(
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary),
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = homeUiModel.totalHighPoints.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(R.string.total_highpoints),
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                modifier = Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.bodyLarge,
                text = stringResource(R.string.sort_by)
            )
            val dialogState = remember { mutableStateOf(false) }
            if (dialogState.value) {
                SortingDialog(
                    onDismissRequest = {
                        dialogState.value = false
                    },
                    sortSelected = { sortMode ->
                        setSortMode(sortMode)
                        dialogState.value = false
                    }
                )
            }
            Card(
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                onClick = {
                    dialogState.value = true
                }
            ) {
                Text(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    text = when (homeUiModel.sortMode) {
                        SortMode.ELEVATION_HIGH -> stringResource(R.string.elevation_high)
                        SortMode.ELEVATION_LOW -> stringResource(R.string.elevation_low)
                        SortMode.PEAK_ALPHA -> stringResource(R.string.peak_alpha)
                        SortMode.STATE_ALPHA -> stringResource(R.string.state_alpha)
                        SortMode.DATE -> stringResource(R.string.date)
                    }
                )
            }
        }
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(homeUiModel.highPoints.size) { highPoint ->
                HighPointRow(homeUiModel.highPoints[highPoint], onNavigate)
            }
        }
    }
}

@Composable
fun HighPointRow(
    highPoint: HomeHighPoint,
    onNavigate: (String) -> Unit
) {
    Card(
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(8.dp)) {
            Column(
                modifier = Modifier.clickable {
                    onNavigate(highPoint.urlKey)
                }
            ) {
                Text(
                    text = "${highPoint.state}: ${highPoint.name}",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }
    }
}

@Preview
@Composable
fun HomeScreenContentPreview() {
    HomeScreenContent(
        homeUiModel = HomeUiModel(
            highPoints = listOf(
                HomeHighPoint(
                    name = "Mount Everest",
                    state = "Nepal",
                    urlKey = "mount-everest",
                    elevation = 8848,
                    timeInMillis = 0L
                ),
                HomeHighPoint(
                    name = "K2",
                    state = "Pakistan",
                    urlKey = "k2",
                    elevation = 8611,
                    timeInMillis = 0L
                )
            ),
            totalHighPoints = 2,
            totalElevation = 17459,
            sortMode = SortMode.ELEVATION_HIGH
        ),
        onNavigate = {},
        setSortMode = {},
        listState = rememberLazyListState()
    )
}
