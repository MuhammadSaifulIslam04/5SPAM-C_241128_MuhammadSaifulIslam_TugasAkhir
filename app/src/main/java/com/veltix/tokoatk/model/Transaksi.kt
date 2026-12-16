package com.veltix.tokoatk.model

data class Transaksi(
    val id: Int = 0,
    val tanggal: String,
    val total: Double,
    val userId: Int,
    val namaUser: String? = null
)
