package com.example.myfirebase.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirebase.modeldata.Siswa
import com.example.myfirebase.repositori.RepositorySiswa
import com.example.myfirebase.view.route.DestinasiDetail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {

    private val siswaId: String =
        checkNotNull(
            savedStateHandle[DestinasiDetail.itemIdArg]
        )

    var siswa by mutableStateOf<Siswa?>(null)
        private set

    var isLoading by mutableStateOf(true)
        private set

    var isDeleting by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {

            isLoading = true
            errorMessage = null

            try {
                siswa = repositorySiswa.getSatuSiswa(siswaId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                siswa = null
                errorMessage = e.localizedMessage
                    ?: "Gagal mengambil detail siswa"
            } finally {
                isLoading = false
            }
        }
    }

    suspend fun deleteSiswa(): Boolean {

        if (isDeleting) return false

        isDeleting = true
        errorMessage = null

        return try {
            repositorySiswa.deleteDataSiswa(siswaId)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            errorMessage = e.localizedMessage
                ?: "Gagal menghapus data siswa"
            false
        } finally {
            isDeleting = false
        }
    }
}