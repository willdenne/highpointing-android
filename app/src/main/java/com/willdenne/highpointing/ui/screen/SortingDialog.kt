package com.willdenne.highpointing.ui.screen

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.willdenne.highpointing.R
import com.willdenne.highpointing.viewmodel.SortMode

@Composable
fun SortingDialog(
    onDismissRequest: () -> Unit,
    sortSelected: (SortMode) -> Unit
) {
    Dialog(onDismissRequest = { onDismissRequest() }) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            LazyColumn {
                items(SortMode.entries.size) { item ->
                    SortingOption(
                        sortMode = SortMode.entries[item],
                        onClick = { sortMode ->
                            sortSelected(sortMode)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SortingOption(
    sortMode: SortMode,
    onClick: (SortMode) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(8.dp),
        onClick = { onClick(sortMode) }
    ) {
        Text(
            text = when (sortMode) {
                SortMode.ELEVATION_HIGH -> stringResource(R.string.elevation_high)
                SortMode.ELEVATION_LOW -> stringResource(R.string.elevation_low)
                SortMode.PEAK_ALPHA -> stringResource(R.string.peak_alpha)
                SortMode.STATE_ALPHA -> stringResource(R.string.state_alpha)
                SortMode.DATE -> stringResource(R.string.date)
            },
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview
@Composable
fun SortingDialogPreview() {
    SortingDialog(
        onDismissRequest = {},
        sortSelected = {}
    )
}
