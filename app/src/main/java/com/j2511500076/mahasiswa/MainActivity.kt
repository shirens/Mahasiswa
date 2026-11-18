package com.j2511500076.mahasiswa

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.j2511500076.mahasiswa.databinding.ActivityMainBinding
import com.j2511500076.mahasiswa.api.ApiConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.ConnectException
import java.net.UnknownHostException
import java.net.UnknownServiceException
import com.google.gson.JsonSyntaxException

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Cek koneksi jika tombol diklik
        binding.btnTestConnection.setOnClickListener {
            cekKoneksiApi()
        }
    }

    private fun cekKoneksiApi() {

        // Tampilkan loading dan status awal
        binding.progressBar.visibility = View.VISIBLE
        binding.btnTestConnection.isEnabled = false

        updateStatus(
            "Status: Menghubungkan ke server...",
            Color.DKGRAY
        )

        // Jalankan request menggunakan Coroutine
        lifecycleScope.launch {
            try {

                // Request Retrofit dijalankan di thread IO
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().getDaftarMahasiswa()
                }

                // Penanganan HTTP Response
                if (response.isSuccessful) {

                    val body = response.body()
                    val jumlahData = body?.data?.size ?: 0

                    updateStatus(
                        "Status: Terhubung (HTTP ${response.code()})\n" +
                                "Pesan: ${body?.message ?: "OK"} " +
                                "($jumlahData data ditemukan)",
                        Color.parseColor("#2E7D32")
                    )

                } else {

                    updateStatus(
                        "Status: Gagal merespons " +
                                "(HTTP ${response.code()} - ${response.message()})",
                        Color.parseColor("#C62828")
                    )
                }


            } catch (e: SocketTimeoutException) {

                updateStatus(
                    "Status: Timeout! Server terlalu lama merespons. Periksa koneksi dan port server.",
                    Color.parseColor("#C62828")
                )

            } catch (e: ConnectException) {

                updateStatus(
                    "Status: Koneksi ditolak! Periksa IP, port, dan pastikan Apache Laragon aktif.",
                    Color.parseColor("#C62828")
                )

            } catch (e: UnknownHostException) {

                updateStatus(
                    "Status: Alamat server tidak ditemukan. Periksa BASE_URL dan IP server.",
                    Color.parseColor("#C62828")
                )

            } catch (e: UnknownServiceException) {

                updateStatus(
                    "Status: HTTP tidak diizinkan. Periksa usesCleartextTraffic di Manifest.",
                    Color.parseColor("#C62828")
                )

            } catch (e: JsonSyntaxException) {

                updateStatus(
                    "Status: Format JSON tidak sesuai dengan model data Kotlin.",
                    Color.parseColor("#C62828")
                )

            } catch (e: HttpException) {

                updateStatus(
                    "Status: Kesalahan HTTP (${e.code()}). Periksa endpoint API.",
                    Color.parseColor("#C62828")
                )

            } catch (e: IOException) {

                updateStatus(
                    "Status: Gangguan jaringan. Periksa koneksi internet dan server.",
                    Color.parseColor("#C62828")
                )

            } catch (e: Exception) {

                updateStatus(
                    "Status: Kesalahan aplikasi (${e.localizedMessage ?: "Tidak diketahui"}).",
                    Color.parseColor("#C62828")
                )

            } finally {

                binding.progressBar.visibility = View.GONE
                binding.btnTestConnection.isEnabled = true
            }

        }
    }

    // Fungsi pembaruan status koneksi
    private fun updateStatus(pesan: String, warna: Int) {
        binding.tvConnectionStatus.text = pesan
        binding.tvConnectionStatus.setTextColor(warna)
    }
}
