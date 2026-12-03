package com.example.pertemuan11.uicontroller.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pertemuan11.modeldata.DetailSiswa
import com.example.pertemuan11.modeldata.UIStateSiswa
import com.example.pertemuan11.modeldata.toDataSiswa
import com.example.pertemuan11.modeldata.toUiStateSiswa
import com.example.pertemuan11.repositori.RepositoryDataSiswa
import com.example.pertemuan11.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataSiswa: RepositoryDataSiswa
) : ViewModel() {
    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    private val idSiswa: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    init {
        viewModelScope.launch {
            uiStateSiswa = try {
                repositoryDataSiswa.getSatuSiswa(idSiswa).toUiStateSiswa(true)
            } catch (e: Exception) {
                Log.e("EditViewModel", "Gagal memuat data untuk edit id=$idSiswa", e)
                UIStateSiswa()
            }
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        uiStateSiswa =
            UIStateSiswa(detailSiswa = detailSiswa, isEntryValid = validasiInput(detailSiswa))
    }

    private fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa): Boolean {
        return with(uiState) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }

    suspend fun editSatuSiswa(): Boolean {
        if (!validasiInput(uiStateSiswa.detailSiswa)) return false

        return try {
            val response = repositoryDataSiswa.editSatuSiswa(
                idSiswa,
                uiStateSiswa.detailSiswa.toDataSiswa()
            )
            if (response.isSuccessful) {
                println("Update Sukses : ${response.message()}")
                true
            } else {
                println("Update Error : ${response.errorBody()?.string()}")
                false
            }
        } catch (e: Exception) {
            println("Update Error : ${e.message}")
            false
        }
    }
}
