package com.veltix.tokoatk.model

data class User(
    val id: Int = 0,
    val username: String,
    val passwordHash: String,
    val nama: String
)
