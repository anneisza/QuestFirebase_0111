package com.example.prak.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prak.modeldata.Siswa
import com.example.prak.repositori.RepositorySiswa
import com.example.prak.view.route.DestinasiDetail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

sealed interface StatusUIDetail {
    data class Success(val statusiswa: Siswa) : StatusUIDetail
    data object Loading : StatusUIDetail
    data class Error(val message: String) : StatusUIDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {

    private val siswaId: Long = checkNotNull(
        savedStateHandle.get<Int>(DestinasiDetail.itemIdArg)
    ).toLong()

    var statusUIDetail: StatusUIDetail by mutableStateOf(StatusUIDetail.Loading)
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
                val siswa = repositorySiswa.getSatuSiswa(siswaId)
                if (siswa != null) {
                    statusUIDetail = StatusUIDetail.Success(siswa)
                } else {
                    statusUIDetail = StatusUIDetail.Error("Data siswa tidak ditemukan")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                statusUIDetail = StatusUIDetail.Error(
                    e.localizedMessage ?: "Gagal memuat data siswa"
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
            repositorySiswa.hapusSatuSiswa(siswaId)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            errorMessage = e.localizedMessage ?: "Gagal menghapus data siswa"
            false
        } finally {
            isDeleting = false
        }
    }
}
