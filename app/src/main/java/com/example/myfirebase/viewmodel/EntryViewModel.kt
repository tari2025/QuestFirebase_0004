package com.example.myfirebase.viewmodel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirebase.modeldata.DetailSiswa
import com.example.myfirebase.modeldata.UIStateSiswa
import com.example.myfirebase.modeldata.isValid
import com.example.myfirebase.modeldata.toDataSiswa
import com.example.myfirebase.modeldata.toDetailSiswa
import com.example.myfirebase.repositori.RepositorySiswa
import com.example.myfirebase.view.route.DestinasiEdit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {

    private val siswaId: String =
        checkNotNull(
            savedStateHandle[DestinasiEdit.itemIdArg]
        )

    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    var isLoading by mutableStateOf(true)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var isDataLoaded by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadSiswa()
    }

    fun loadSiswa() {
        viewModelScope.launch {

            isLoading = true
            isDataLoaded = false
            errorMessage = null

            try {
                val siswa = repositorySiswa
                    .getSatuSiswa(siswaId)

                updateUiState(siswa.toDetailSiswa())
                isDataLoaded = true

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = e.localizedMessage
                    ?: "Gagal mengambil data siswa"
            } finally {
                isLoading = false
            }
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        uiStateSiswa = UIStateSiswa(
            detailSiswa = detailSiswa,
            isEntryValid = detailSiswa.isValid()
        )

        errorMessage = null
    }

    suspend fun updateSiswa(): Boolean {

        if (!isDataLoaded ||
            !uiStateSiswa.isEntryValid ||
            isSaving
        ) {
            return false
        }

        isSaving = true
        errorMessage = null

        return try {
            repositorySiswa.editDataSiswa(
                siswaId,
                uiStateSiswa.detailSiswa.toDataSiswa()
            )
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            errorMessage = e.localizedMessage
                ?: "Gagal mengubah data siswa"
            false
        } finally {
            isSaving = false
        }
    }
}