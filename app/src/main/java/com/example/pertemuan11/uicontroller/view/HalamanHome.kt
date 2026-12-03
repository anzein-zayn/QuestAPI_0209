package com.example.pertemuan11.uicontroller.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pertemuan11.R
import com.example.pertemuan11.modeldata.DataSiswa
import com.example.pertemuan11.uicontroller.route.DestinasiHome
import com.example.pertemuan11.uicontroller.viewmodel.HomeViewModel
import com.example.pertemuan11.uicontroller.viewmodel.PenyediaViewModel
import com.example.pertemuan11.uicontroller.viewmodel.StatusUiSiswa

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navigateToItemEntry: () -> Unit,
    navigateToItemUpdate: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    LaunchedEffect(Unit) {
        viewModel.loadSiswa()
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(DestinasiHome.titleRes)) },
                scrollBehavior = scrollBehavior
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
                    contentDescription = stringResource(R.string.btn_submit)
                )
            }
        }
    ) { innerPadding ->
        HomeStatus(
            homeUiState = viewModel.listSiswa,
            retryAction = { viewModel.loadSiswa() },
            onSiswaClick = { navigateToItemUpdate(it.id) },
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun HomeStatus(
    homeUiState: StatusUiSiswa,
    retryAction: () -> Unit,
    onSiswaClick: (DataSiswa) -> Unit = {},
    modifier: Modifier = Modifier
) {
    when (homeUiState) {
        is StatusUiSiswa.Loading -> LoadingScreen(modifier = modifier.fillMaxSize())
        is StatusUiSiswa.Success ->
            if (homeUiState.siswa.isEmpty()) {
                Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = stringResource(R.string.deskripsi_no_item))
                }
            } else {
                SiswaLayout(
                    dataSiswa = homeUiState.siswa,
                    onSiswaClick = onSiswaClick,
                    modifier = modifier.fillMaxWidth()
                )
            }
        is StatusUiSiswa.Error ->
            ErrorScreen(homeUiState.message, retryAction, modifier = modifier.fillMaxSize())
    }
}

@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorScreen(message: String, retryAction: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = stringResource(R.string.gagal), modifier = Modifier.padding(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Button(onClick = retryAction, modifier = Modifier.padding(16.dp)) {
            Text(stringResource(R.string.retry))
        }
    }
}

@Composable
fun SiswaLayout(
    dataSiswa: List<DataSiswa>,
    onSiswaClick: (DataSiswa) -> Unit = {},
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(dataSiswa) { siswa ->
            SiswaCard(
                dataSiswa = siswa,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSiswaClick(siswa) }
            )
        }
    }
}

@Composable
fun SiswaCard(
    dataSiswa: DataSiswa,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dataSiswa.nama,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null
                )
                Text(
                    text = dataSiswa.telpon,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
            Text(
                text = dataSiswa.alamat,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}