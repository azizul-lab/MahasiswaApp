package com.example.mahasiswaapp.data

data class Mahasiswa(
    val id: Long = 0,
    val nim: String,
    val nama: String,
    val jurusan: String,
    val ipk: Double = 0.0
)
