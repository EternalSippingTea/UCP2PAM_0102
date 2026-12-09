package com.example.ucp_2.view.hewan

import com.example.ucp_2.view.TernakTopAppBar
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp_2.R
import com.example.ucp_2.modeldata.DataHewan
import com.example.ucp_2.uicontroller.route.hewan.DestinasiDetail
import com.example.ucp_2.viewmodel.hewan.DetailViewModel
import com.example.ucp_2.viewmodel.PenyediaViewModel
import com.example.ucp_2.viewmodel.hewan.StatusUiDetail
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailHewanScreen(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiDetail.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        },
        floatingActionButton = {
            val uiState = viewModel.statusUiDetail
            FloatingActionButton(
                onClick = {
                    if (uiState is StatusUiDetail.Success) {
                        navigateToEditItem(uiState.hewan.id)
                    }
                },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = stringResource(R.string.update)
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        val coroutineScope = rememberCoroutineScope()
        BodyDetailHewan(
            statusUiDetail = viewModel.statusUiDetail,
            pesanErrorHapus = viewModel.pesanErrorHapus,
            retryAction = viewModel::getSatuHewan,
            onDelete = {
                coroutineScope.launch {
                    if (viewModel.hapusHewan()) navigateBack()
                }
            },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        )
    }
}

@Composable
private fun BodyDetailHewan(
    statusUiDetail: StatusUiDetail,
    pesanErrorHapus: String?,
    retryAction: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        var deleteConfirmationRequired by rememberSaveable { mutableStateOf(false) }

        when (statusUiDetail) {
            is StatusUiDetail.Success -> {
                DetailDataHewan(
                    hewan = statusUiDetail.hewan,
                    modifier = Modifier.fillMaxWidth()
                )
                if (pesanErrorHapus != null) {
                    Text(text = pesanErrorHapus, color = MaterialTheme.colorScheme.error)
                }
                OutlinedButton(
                    onClick = { deleteConfirmationRequired = true },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.delete))
                }
            }
            is StatusUiDetail.Loading -> LoadingScreen(modifier = Modifier.fillMaxWidth())
            is StatusUiDetail.Error -> ErrorScreen(
                pesan = statusUiDetail.pesan,
                retryAction = retryAction,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (deleteConfirmationRequired) {
            AlertDialog(
                onDismissRequest = { /* Do nothing */ },
                title = { Text(stringResource(R.string.attention)) },
                text = { Text(stringResource(R.string.tanya_hapus)) },
                dismissButton = {
                    TextButton(onClick = { deleteConfirmationRequired = false }) {
                        Text(stringResource(R.string.no))
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        deleteConfirmationRequired = false
                        onDelete()
                    }) {
                        Text(stringResource(R.string.yes))
                    }
                }
            )
        }
    }
}

@Composable
fun DetailDataHewan(
    hewan: DataHewan,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BarisDetailData(labelResID = R.string.nama1, itemDetail = hewan.nama)
            BarisDetailData(labelResID = R.string.jenis1, itemDetail = hewan.jenis)
            BarisDetailData(labelResID = R.string.tanggal_lahir, itemDetail = hewan.tanggalLahir ?: "-")
            BarisDetailData(labelResID = R.string.harga1, itemDetail = formatHarga(hewan.harga))
            BarisDetailData(labelResID = R.string.status, itemDetail = hewan.status)
        }
    }
}

@Composable
private fun BarisDetailData(
    @StringRes labelResID: Int,
    itemDetail: String,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.padding(horizontal = 16.dp)) {
        Text(stringResource(labelResID))
        Spacer(modifier = Modifier.weight(1f))
        Text(text = itemDetail, fontWeight = FontWeight.Bold)
    }
}
