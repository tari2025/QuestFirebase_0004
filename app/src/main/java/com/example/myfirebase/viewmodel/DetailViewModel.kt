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

sealed interface StatusUIDetail {

    data class Success(
        val statusiswa: Siswa
    ) : StatusUIDetail

    data object Loading : StatusUIDetail

    data class Error(
        val message: String
    ) : StatusUIDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {

    private val siswaId: String = checkNotNull(
        savedStateHandle.get<String>(
            DestinasiDetail.itemIdArg
        )
    )

    var statusUIDetail: StatusUIDetail by mutableStateOf(
        StatusUIDetail.Loading
    )
        private set

    var isDeleting by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        getSatuSiswa()
    }

    fun getSatuSiswa() {

        viewModelScope.launch {

            statusUIDetail = StatusUIDetail.Loading

            try {

                val siswa = repositorySiswa.getSatuSiswa(
                    siswaId
                )

                statusUIDetail = StatusUIDetail.Success(siswa)

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                statusUIDetail = StatusUIDetail.Error(
                    e.localizedMessage
                        ?: "Gagal memuat data siswa"
                )
            }
        }
    }

    suspend fun hapusSatuSiswa(): Boolean {

        if (isDeleting) {
            return false
        }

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