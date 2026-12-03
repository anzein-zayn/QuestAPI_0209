package com.example.pertemuan11.repositori

import android.app.Application
import com.example.pertemuan11.apiservice.ServiceApiSiswa
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

interface ContainerApp {
    val repositoryDataSiswa: RepositoryDataSiswa
}

/**
 * Alamat server yang dipakai seluruh aplikasi (perangkat fisik / HP).
 * - IP Wi-Fi laptop : 192.168.1.11
 * - Port Apache     : 1913  (lihat d:\xampp\apache\conf\httpd.conf: Listen 1913)
 * Pastikan HP dan laptop berada di jaringan Wi-Fi yang sama.
 *
 * Untuk emulator Android, ganti menjadi: http://10.0.2.2:1913/umyTI/
 * CATATAN: 127.0.0.1 pada Android merujuk ke perangkat itu sendiri, bukan laptop.
 */
const val BASE_URL = "http://192.168.1.11:1913/umyTI/"

private val json = Json {
    ignoreUnknownKeys = true
    prettyPrint = true
    isLenient = true
}

class DefaultContainerApp : ContainerApp {
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(
            json.asConverterFactory("application/json".toMediaType())
        )
        .build()

    private val retrofitService: ServiceApiSiswa by lazy {
        retrofit.create(ServiceApiSiswa::class.java)
    }

    override val repositoryDataSiswa: RepositoryDataSiswa by lazy {
        JaringanRepositoryDataSiswa(retrofitService)
    }
}

class AplikasiDataSiswa : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        this.container = DefaultContainerApp()
    }
}