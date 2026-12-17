package com.example.prak.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.prak.modeldata.UIStateSiswa
import com.example.prak.repositori.RepositorySiswa
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.prak.modeldata.DetailSiswa
import com.example.prak.modeldata.toDataSiswa

class EntryViewModel (private  val repositorySiswa: RepositorySiswa): ViewModel(){
    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    //Fungsi untuk memvalidasi input
    private  fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa): Boolean
    {
        return with(uiState){
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa){
        uiStateSiswa=
            UIStateSiswa(detailSiswa= detailSiswa, isEntryValid = validasiInput(detailSiswa))
    }

    //Fungsi utnuk menyimpan data yang di-entry
    suspend fun addSiswa(){
        if (validasiInput()){
            repositorySiswa.postDataSiswa(uiStateSiswa.detailSiswa.toDataSiswa())
        }
    }

}