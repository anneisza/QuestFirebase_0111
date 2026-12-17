package com.example.prak.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prak.modeldata.DetailSiswa
import com.example.prak.modeldata.UIStateSiswa
import com.example.prak.modeldata.toDataSiswa
import com.example.prak.modeldata.toDetailSiswa
import com.example.prak.repositori.RepositorySiswa
import com.example.prak.view.route.DestinasiEdit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {

    private val siswaId: Long = checkNotNull(
        savedStateHandle.get<Int>(DestinasiEdit.itemIdArg)
    ).toLong()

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
                val siswa = repositorySiswa.getSatuSiswa(siswaId)
                if (siswa != null) {
                    updateUiState(siswa.toDetailSiswa())
                    isDataLoaded = true
                } else {
                    errorMessage = "Data siswa tidak ditemukan"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Gagal mengambil data siswa"
            } finally {
                isLoading = false
            }
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        uiStateSiswa = UIStateSiswa(
            detailSiswa = detailSiswa,
            isEntryValid = validasiInput(detailSiswa)
        )
        errorMessage = null
    }

    private fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa): Boolean {
        return with(uiState) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }

    suspend fun updateSiswa(): Boolean {
        if (!isDataLoaded || !uiStateSiswa.isEntryValid || isSaving) {
            return false
        }

        isSaving = true
        errorMessage = null

        return try {
            repositorySiswa.editSatuSiswa(
                siswaId,
                uiStateSiswa.detailSiswa.toDataSiswa()
            )
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            errorMessage = e.localizedMessage ?: "Gagal mengubah data siswa"
            false
        } finally {
            isSaving = false
        }
    }
}
