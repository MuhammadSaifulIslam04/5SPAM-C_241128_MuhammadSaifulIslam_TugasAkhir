package com.veltix.tokoatk.model

data class Barang(
    val id: Int = 0,
    val nama: String,
    val harga: Double,
    val stok: Int,
    val kategoriId: Int,
    val namaKategori: String? = null
)
