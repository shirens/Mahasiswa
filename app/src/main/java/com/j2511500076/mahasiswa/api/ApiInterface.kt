package com.j2511500076.mahasiswa.api

import com.j2511500076.mahasiswa.model.MahasiswaDetailResponse
import com.j2511500076.mahasiswa.model.MahasiswaPostResponse
import com.j2511500076.mahasiswa.model.MahasiswaResponse
import com.j2511500076.mahasiswa.model.JurusanResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.DELETE
import retrofit2.http.PUT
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

    @POST("mahasiswa.php")
    suspend fun addMahasiswa(
        @Body body: Map<String, String>
    ): Response<MahasiswaPostResponse>

    // Mengambil daftar jurusan
    @GET("jurusan.php")
    suspend fun getDaftarJurusan(): Response<JurusanResponse>

    @PUT("mahasiswa.php")
    suspend fun updateMahasiswa(
        @Query("id") id: String,
        @Body body: Map<String, String>
    ): Response<MahasiswaPostResponse>

    @DELETE("mahasiswa.php")
    suspend fun deleteMahasiswa(
        @Query("id") id: String
    ): Response<MahasiswaPostResponse>
}