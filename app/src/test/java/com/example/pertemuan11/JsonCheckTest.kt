package com.example.pertemuan11

import com.example.pertemuan11.modeldata.DataSiswa
import kotlinx.serialization.json.Json
import org.junit.Test

class JsonCheckTest {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        isLenient = true
    }

    @Test
    fun parseList() {
        val body = """[{"id":"2","nama":"zein ","alamat":"tdx5d","telpon":"28280"}]"""
        try {
            println("RESULT: " + json.decodeFromString<List<DataSiswa>>(body))
        } catch (t: Throwable) {
            println("PARSE ERROR: ${t::class.java.name}: ${t.message}")
            t.printStackTrace()
        }
    }
}
