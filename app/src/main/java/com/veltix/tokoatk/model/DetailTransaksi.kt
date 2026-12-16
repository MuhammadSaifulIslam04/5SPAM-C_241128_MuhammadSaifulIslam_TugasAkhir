package com.veltix.tokoatk.model

data class DetailTransaksi(
    val id: Int = 0,
    val transaksiId: Int,
    val barangId: Int,
    val jumlah: Int,
    val subtotal: Double,
    val namaBarang: String? = null,
    val hargaBarang: Double = 0.0
)
