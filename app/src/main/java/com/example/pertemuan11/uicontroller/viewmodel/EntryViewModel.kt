package com.example.pertemuan11.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.pertemuan11.modeldata.DetailSiswa
import com.example.pertemuan11.modeldata.UIStateSiswa
import com.example.pertemuan11.modeldata.toDataSiswa
import com.example.pertemuan11.repositori.RepositoryDataSiswa

class EntryViewModel(private val repositoryDataSiswa: RepositoryDataSiswa) : ViewModel() {
    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    // Fungsi untuk memvalidasi input
    private fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa): Boolean {
        return with(uiState) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }

    // Fungsi untuk menangani saat ada perubahan pada text input
    fun updateUiState(detailSiswa: DetailSiswa) {
        uiStateSiswa =
            UIStateSiswa(detailSiswa = detailSiswa, isEntryValid = validasiInput(detailSiswa))
    }

    /* Fungsi untuk menyimpan data yang di-entry.
       Mengembalikan true hanya jika data benar-benar berhasil disimpan. */
    suspend fun addSiswa(): Boolean {
        if (!validasiInput()) return false

        return try {
            val response = repositoryDataSiswa.postDataSiswa(uiStateSiswa.detailSiswa.toDataSiswa())
            if (response.isSuccessful) {
                println("Sukses Tambah Data : ${response.message()}")
                true
            } else {
                println("Gagal tambah data : ${response.errorBody()?.string()}")
                false
            }
        } catch (e: Exception) {
            println("Gagal tambah data : ${e.message}")
            false
        }
    }
}
