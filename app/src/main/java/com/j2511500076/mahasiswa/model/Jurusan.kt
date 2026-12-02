package com.j2511500076.mahasiswa.model

data class JurusanResponse(
    val status: Boolean,
    val message: String,
    val data: List<Jurusan>?
)

data class Jurusan(
    val id: Int,
    val kode_jurusan: String,
    val nama_jurusan: String,
    val fakultas: String
)