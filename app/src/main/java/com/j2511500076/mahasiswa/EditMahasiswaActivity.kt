package com.j2511500076.mahasiswa

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.j2511500076.mahasiswa.api.ApiConfig
import com.j2511500076.mahasiswa.databinding.ActivityEditMahasiswaBinding
import com.j2511500076.mahasiswa.model.Jurusan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

class EditMahasiswaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "EXTRA_ID"
        const val EXTRA_NAMA = "EXTRA_NAMA"
        const val EXTRA_NIM = "EXTRA_NIM"
        const val EXTRA_JURUSAN_ID = "EXTRA_JURUSAN_ID"
    }

    private lateinit var binding: ActivityEditMahasiswaBinding

    private var mahasiswaId = ""
    private var jurusanIdLama = 0

    private var daftarJurusan: List<Jurusan> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEditMahasiswaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Edit Mahasiswa"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        mahasiswaId = intent.getStringExtra(EXTRA_ID).orEmpty()
        jurusanIdLama = intent.getIntExtra(EXTRA_JURUSAN_ID, 0)

        binding.tvIdInfo.text = "ID: $mahasiswaId"

        binding.etNama.setText(
            intent.getStringExtra(EXTRA_NAMA).orEmpty()
        )

        binding.etNim.setText(
            intent.getStringExtra(EXTRA_NIM).orEmpty()
        )

        if (mahasiswaId.isEmpty()) {
            Toast.makeText(
                this,
                "ID tidak valid",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        binding.btnSimpan.isEnabled = false

        loadJurusan()

        binding.btnSimpan.setOnClickListener {
            update()
        }
    }

    private fun loadJurusan() {

        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {

                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().getDaftarJurusan()
                }

                if (response.isSuccessful &&
                    response.body()?.status == true
                ) {

                    daftarJurusan = response.body()?.data.orEmpty()

                    if (daftarJurusan.isEmpty()) {
                        Toast.makeText(
                            this@EditMahasiswaActivity,
                            "Data jurusan kosong",
                            Toast.LENGTH_LONG
                        ).show()

                        return@launch
                    }

                    val namaJurusan = daftarJurusan.map {
                        it.nama_jurusan
                    }

                    val adapter = ArrayAdapter(
                        this@EditMahasiswaActivity,
                        android.R.layout.simple_spinner_item,
                        namaJurusan
                    )

                    adapter.setDropDownViewResource(
                        android.R.layout.simple_spinner_dropdown_item
                    )

                    binding.spJurusan.adapter = adapter

                    // Memilih jurusan lama secara otomatis
                    val posisi = daftarJurusan.indexOfFirst {
                        it.id == jurusanIdLama
                    }

                    if (posisi >= 0) {
                        binding.spJurusan.setSelection(posisi)
                    }

                    binding.btnSimpan.isEnabled = true

                } else {

                    Toast.makeText(
                        this@EditMahasiswaActivity,
                        "Gagal mengambil jurusan (${response.code()})",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {

                Toast.makeText(
                    this@EditMahasiswaActivity,
                    "Gagal memuat jurusan: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()

            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun update() {

        val nama = binding.etNama.text.toString().trim()
        val nim = binding.etNim.text.toString().trim()

        if (nama.isEmpty() || nim.isEmpty()) {
            Toast.makeText(
                this,
                "Lengkapi nama dan NIM",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (nim.length < 8) {
            binding.etNim.error = "NIM minimal 8 karakter"
            return
        }

        if (daftarJurusan.isEmpty() ||
            binding.spJurusan.selectedItemPosition !in daftarJurusan.indices
        ) {
            Toast.makeText(
                this,
                "Pilih jurusan terlebih dahulu",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Mengambil ID jurusan dari Spinner
        val jurusanId = daftarJurusan[
            binding.spJurusan.selectedItemPosition
        ].id

        binding.btnSimpan.isEnabled = false
        binding.btnSimpan.text = "Mengupdate..."
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {

                val body = mapOf(
                    "nama" to nama,
                    "nim" to nim,
                    "jurusan_id" to jurusanId.toString()
                )

                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService()
                        .updateMahasiswa(mahasiswaId, body)
                }

                if (response.isSuccessful &&
                    response.body()?.status == true
                ) {

                    Toast.makeText(
                        this@EditMahasiswaActivity,
                        "Data berhasil diupdate",
                        Toast.LENGTH_SHORT
                    ).show()

                    setResult(RESULT_OK)
                    finish()

                } else {

                    val msg = response.body()?.message
                        ?: parseErrorMessage(response)

                    Toast.makeText(
                        this@EditMahasiswaActivity,
                        "Gagal (${response.code()}): $msg",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: IOException) {

                Toast.makeText(
                    this@EditMahasiswaActivity,
                    "Gagal terhubung: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: Exception) {

                Toast.makeText(
                    this@EditMahasiswaActivity,
                    "Terjadi kesalahan: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()

            } finally {

                binding.btnSimpan.isEnabled = true
                binding.btnSimpan.text = "UPDATE"
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun parseErrorMessage(response: Response<*>): String {
        return try {
            val raw = response.errorBody()?.string()

            if (raw.isNullOrEmpty()) {
                response.message()
            } else {
                JSONObject(raw).optString(
                    "message",
                    response.message()
                )
            }

        } catch (e: Exception) {
            response.message()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}