package com.example.pertemuan11.uicontroller.route

import com.example.pertemuan11.uicontroller.route.DestinasiNavigasi
import com.example.pertemuan11.R

object DestinasiDetail: DestinasiNavigasi {
    override val route = "detail_siswa"
    override val titleRes = R.string.detail_siswa
    const val itemIdArg = "idSiswa"
    val routeWithArgs = "$route/{$itemIdArg}"
}