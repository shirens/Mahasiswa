package com.j2511500076.mahasiswa.api

import com.j2511500076.mahasiswa.model.MahasiswaDetailResponse
import com.j2511500076.mahasiswa.model.MahasiswaResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiInterface {

    @GET("mahasiswa.php")
    suspend fun getDaftarMahasiswa(): Response<MahasiswaResponse>

    @GET("mahasiswa.php")
    suspend fun searchMahasiswa(
        @Query("search") keyword: String
    ): Response<MahasiswaResponse>

    @GET("mahasiswa.php")
    suspend fun getDetailMahasiswa(
        @Query("id") id: String
    ): Response<MahasiswaDetailResponse>
}
