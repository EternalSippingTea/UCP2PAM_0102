package com.example.ucp_2.view.hewan

import com.example.ucp_2.view.TernakTopAppBar
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp_2.R
import com.example.ucp_2.modeldata.DataHewan
import com.example.ucp_2.uicontroller.route.hewan.DestinasiHome
import com.example.ucp_2.viewmodel.hewan.HomeViewModel
import com.example.ucp_2.viewmodel.PenyediaViewModel
import com.example.ucp_2.viewmodel.hewan.StatusUiHewan
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navigateToItemEntry: () -> Unit,
    navigateToItemDetail: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val coroutineScope = rememberCoroutineScope()
    val username by viewModel.username.collectAsState()
    var logoutConfirmationRequired by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiHome.titleRes),
                canNavigateBack = false,
                scrollBehavior = scrollBehavior,
                actions = {
                    IconButton(onClick = viewModel::loadHewan) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh))
                    }
                    IconButton(onClick = { logoutConfirmationRequired = true }) {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.logout)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToItemEntry,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.entry_hewan)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Text(
                text = stringResource(R.string.halo, username),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            OutlinedTextField(
                value = viewModel.kataKunci,
                onValueChange = viewModel::updateKataKunci,
                label = { Text(stringResource(R.string.cari)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
            val pilihanFilter = listOf("semua", "tersedia", "terjual")
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                pilihanFilter.forEach { item ->
                    RadioButton(
                        selected = viewModel.filterStatus == item,
                        onClick = { viewModel.updateFilterStatus(item) }
                    )
                    Text(text = item)
                }
            }
            HomeBody(
                statusUiHewan = viewModel.statusUiHewan,
                cariHewan = viewModel::cariHewan,
                onHewanClick = navigateToItemDetail,
                retryAction = viewModel::loadHewan,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (logoutConfirmationRequired) {
            AlertDialog(
                onDismissRequest = { /* Do nothing */ },
                title = { Text(stringResource(R.string.logout)) },
                text = { Text(stringResource(R.string.tanya_logout)) },
                dismissButton = {
                    TextButton(onClick = { logoutConfirmationRequired = false }) {
                        Text(stringResource(R.string.no))
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        logoutConfirmationRequired = false
                        coroutineScope.launch { viewModel.logout() }
                    }) {
                        Text(stringResource(R.string.yes))
                    }
                }
            )
        }
    }
}

@Composable
fun HomeBody(
    statusUiHewan: StatusUiHewan,
    cariHewan: (List<DataHewan>) -> List<DataHewan>,
    onHewanClick: (Int) -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        when (statusUiHewan) {
            is StatusUiHewan.Loading -> LoadingScreen(modifier = Modifier.fillMaxSize())
            is StatusUiHewan.Success -> {
                val hasilCari = cariHewan(statusUiHewan.hewan)
                if (hasilCari.isEmpty()) {
                    Text(
                        text = stringResource(R.string.data_kosong),
                        modifier = Modifier.padding(32.dp)
                    )
                } else {
                    DaftarHewan(
                        itemHewan = hasilCari,
                        onHewanClick = { onHewanClick(it.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            is StatusUiHewan.Error -> ErrorScreen(
                pesan = statusUiHewan.pesan,
                retryAction = retryAction,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Text(
            text = stringResource(R.string.loading),
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}

@Composable
fun ErrorScreen(pesan: String, retryAction: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = stringResource(R.string.gagal))
        Text(
            text = pesan,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(16.dp)
        )
        Button(onClick = retryAction) {
            Text(stringResource(R.string.retry))
        }
    }
}

@Composable
fun DaftarHewan(
    itemHewan: List<DataHewan>,
    onHewanClick: (DataHewan) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        items(items = itemHewan, key = { it.id }) { hewan ->
            ItemHewan(
                hewan = hewan,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clickable { onHewanClick(hewan) }
            )
        }
    }
}

@Composable
fun ItemHewan(
    hewan: DataHewan,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = hewan.status,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (hewan.status == "tersedia") {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }
            Text(
                text = hewan.jenis,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = formatHarga(hewan.harga),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// contoh: 15000000 -> 15.000.000
fun formatHarga(harga: Int): String {
    return NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(harga)
}
