package com.example.pertemuan11.uicontroller.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pertemuan11.modeldata.DataSiswa
import com.example.pertemuan11.repositori.BASE_URL
import com.example.pertemuan11.repositori.RepositoryDataSiswa
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import retrofit2.HttpException

sealed interface StatusUiSiswa {
    data class Success(val siswa: List<DataSiswa> = listOf()) : StatusUiSiswa
    data class Error(val message: String = "Gagal memuat data") : StatusUiSiswa
    object Loading : StatusUiSiswa
}

class HomeViewModel(private val repositoryDataSiswa: RepositoryDataSiswa) : ViewModel() {
    var listSiswa: StatusUiSiswa by mutableStateOf(StatusUiSiswa.Loading)
        private set

    // Data dimuat dari HomeScreen lewat LaunchedEffect agar tidak double request
    // dan data segar saat kembali dari halaman detail/edit.
    fun loadSiswa() {
        viewModelScope.launch {
            listSiswa = StatusUiSiswa.Loading
            listSiswa = try {
                StatusUiSiswa.Success(repositoryDataSiswa.getDataSiswa())
            } catch (e: Exception) {
                val pesan = mapError(e)
                Log.e("HomeViewModel", "Gagal memuat data siswa ($BASE_URL): $pesan", e)
                StatusUiSiswa.Error(pesan)
            }
        }
    }

    private fun mapError(e: Throwable): String = when (e) {
        is UnknownHostException -> "Server tidak ditemukan. Periksa base URL / IP di konstanta BASE_URL."
        is ConnectException -> "Tidak dapat terhubung ke server. Pastikan server PHP aktif dan IP/port benar."
        is SocketTimeoutException -> "Waktu koneksi habis (timeout). Periksa jaringan atau coba lagi."
        is IOException -> "Gagal jaringan. Periksa koneksi internet / Wi-Fi."
        is HttpException -> "Server merespon error (HTTP ${e.code()})."
        is SerializationException -> "Format data dari server tidak valid (JSON). Periksa respons bacaTeman.php."
        else -> "Gagal memuat data: ${e.message ?: e::class.java.simpleName}"
    }
}
