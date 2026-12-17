package com.example.myfirebase.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myfirebase.modeldata.Siswa
import com.example.myfirebase.viewmodel.DetailViewModel
import com.example.myfirebase.viewmodel.PenyediaViewModel
import com.example.myfirebase.viewmodel.StatusUIDetail
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailSiswaScreen(
    navigateToEditItem: (String) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(
        factory = PenyediaViewModel.Factory
    )
) {

    val coroutineScope = rememberCoroutineScope()
    val uiState = viewModel.statusUIDetail

    Scaffold(
        topBar = {
            SiswaTopAppBar(
                title = "Detail Siswa",
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },

        floatingActionButton = {
            if (uiState is StatusUIDetail.Success) {
                FloatingActionButton(
                    onClick = {
                        navigateToEditItem(uiState.statusiswa.id)
                    },
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit siswa"
                    )
                }
            }
        },

        modifier = modifier

    ) { innerPadding ->

        BodyDetailSiswa(
            statusUIDetail = uiState,
            isDeleting = viewModel.isDeleting,
            errorMessage = viewModel.errorMessage,

            onDelete = {
                coroutineScope.launch {
                    if (viewModel.hapusSatuSiswa()) {
                        navigateBack()
                    }
                }
            },

            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        )
    }
}

@Composable
private fun BodyDetailSiswa(
    statusUIDetail: StatusUIDetail,
    isDeleting: Boolean,
    errorMessage: String?,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {

    var deleteConfirmationRequired by rememberSaveable {
        mutableStateOf(false)
    }

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        when (statusUIDetail) {

            is StatusUIDetail.Success -> {

                DetailDataSiswa(
                    siswa = statusUIDetail.statusiswa,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = {
                        deleteConfirmationRequired = true
                    },
                    enabled = !isDeleting,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (isDeleting) {
                            "Menghapus..."
                        } else {
                            "Hapus Siswa"
                        }
                    )
                }
            }

            is StatusUIDetail.Loading -> {
                CircularProgressIndicator()
            }

            is StatusUIDetail.Error -> {
                Text(
                    text = statusUIDetail.message,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        errorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (deleteConfirmationRequired) {

            DeleteConfirmationDialog(
                onDeleteConfirm = {
                    deleteConfirmationRequired = false
                    onDelete()
                },

                onDeleteCancel = {
                    deleteConfirmationRequired = false
                }
            )
        }
    }
}

@Composable
fun DetailDataSiswa(
    siswa: Siswa,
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

            BarisDetailData(
                label = "Nama",
                itemDetail = siswa.nama
            )

            BarisDetailData(
                label = "Alamat",
                itemDetail = siswa.alamat
            )

            BarisDetailData(
                label = "Telepon",
                itemDetail = siswa.telpon
            )
        }
    }
}

@Composable
private fun BarisDetailData(
    label: String,
    itemDetail: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth()
    ) {

        Text(label)

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = itemDetail,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun DeleteConfirmationDialog(
    onDeleteConfirm: () -> Unit,
    onDeleteCancel: () -> Unit
) {

    AlertDialog(
        onDismissRequest = onDeleteCancel,

        title = {
            Text("Perhatian")
        },

        text = {
            Text("Apakah Anda yakin ingin menghapus data siswa?")
        },

        dismissButton = {
            TextButton(onClick = onDeleteCancel) {
                Text("Tidak")
            }
        },

        confirmButton = {
            TextButton(onClick = onDeleteConfirm) {
                Text("Ya")
            }
        }
    )
}