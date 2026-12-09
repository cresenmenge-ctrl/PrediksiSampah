package com.example.prediksisampah

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: DataAdapter
    private lateinit var tvStatus: TextView
    private lateinit var btnMuat: Button

    private val semuaData = mutableListOf<Data>()
    private var halaman = 1
    private val ukuranHalaman = 10
    private var sedangMuat = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvStatus = findViewById(R.id.tvStatus)
        btnMuat = findViewById(R.id.btnMuat)

        adapter = DataAdapter { data ->
            Toast.makeText(this, "Dipilih: ${data.hariTanggal ?: "ID ${data.id}"}", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, ResultActivity::class.java).apply {
                putExtra("id", data.id)
                putExtra("hariTanggal", data.hariTanggal)
                putExtra("jenisSampah", data.jenisSampah)
                putExtra("tempat", data.tempat)
                putExtra("jumlahSampah", data.jumlahSampah)
                putExtra("sudahDiangkut", data.sudahDiangkut)
                putExtra("prediksiSampah", data.prediksiSampah)

                // Legacy extras for backward compatibility
                putExtra("MonsoonIntensity", data.MonsoonIntensity)
                putExtra("TopographyDrainage", data.TopographyDrainage)
                putExtra("RiverManagement", data.RiverManagement)
                putExtra("Deforestation", data.Deforestation)
                putExtra("Urbanization", data.Urbanization)
                putExtra("ClimateChange", data.ClimateChange)
                putExtra("DamsQuality", data.DamsQuality)
                putExtra("Siltation", data.Siltation)
                putExtra("AgriculturalPractices", data.AgriculturalPractices)
                putExtra("Encroachments", data.Encroachments)
                putExtra("IneffectiveDisasterPreparedness", data.IneffectiveDisasterPreparedness)
                putExtra("DrainageSystems", data.DrainageSystems)
                putExtra("CoastalVulnerability", data.CoastalVulnerability)
                putExtra("Landslides", data.Landslides)
                putExtra("Watersheds", data.Watersheds)
                putExtra("DeterioratingInfrastructure", data.DeterioratingInfrastructure)
                putExtra("PopulationScore", data.PopulationScore)
                putExtra("WetlandLoss", data.WetlandLoss)
                putExtra("InadequatePlanning", data.InadequatePlanning)
            }
            startActivity(intent)
        }

        findViewById<RecyclerView>(R.id.recyclerView).adapter = adapter
        btnMuat.setOnClickListener { muatHalamanBerikutnya() }

        muatDataAwal()
    }

    private fun muatDataAwal() {
        if (sedangMuat) return
        sedangMuat = true
        tvStatus.text = "Memuat data dari server..."

        lifecycleScope.launch {
            try {
                val element = RetrofitClient.api.ambilData(1, 10)
                val newItems = parseData(element)

                if (newItems.isNotEmpty()) {
                    semuaData.clear()
                    semuaData.addAll(newItems)
                    halaman = 1
                    tampilkanHalaman(halaman)
                } else {
                    tvStatus.text = "Tidak ada data ditemukan."
                }
            } catch (_: IOException) {
                tvStatus.text = "Gagal memuat: Tidak ada koneksi internet"
            } catch (e: HttpException) {
                tvStatus.text = "Gagal memuat: Server error (${e.code()})"
            } catch (e: Exception) {
                tvStatus.text = "Terjadi kesalahan: ${e.message}"
            } finally {
                sedangMuat = false
            }
        }
    }

    private fun muatHalamanBerikutnya() {
        if (semuaData.isEmpty()) {
            muatDataAwal()
            return
        }

        val totalHalaman = (semuaData.size + ukuranHalaman - 1) / ukuranHalaman
        if (halaman < totalHalaman) {
            halaman++
            tampilkanHalaman(halaman)
        } else {
            halaman = 1
            tampilkanHalaman(halaman)
            Toast.makeText(this, "Kembali ke halaman 1", Toast.LENGTH_SHORT).show()
        }
    }

    private fun tampilkanHalaman(page: Int) {
        val totalItems = semuaData.size
        val totalHalaman = if (totalItems > 0) (totalItems + ukuranHalaman - 1) / ukuranHalaman else 1

        val startIndex = (page - 1) * ukuranHalaman
        val endIndex = minOf(startIndex + ukuranHalaman, totalItems)

        if (startIndex < totalItems) {
            val pageItems = semuaData.subList(startIndex, endIndex)
            adapter.setData(pageItems)
            findViewById<RecyclerView>(R.id.recyclerView).scrollToPosition(0)

            tvStatus.text = String.format(
                Locale.getDefault(),
                "Halaman %d/%d (Data %d - %d dari %d)",
                page, totalHalaman, startIndex + 1, endIndex, totalItems
            )
            btnMuat.text = if (page < totalHalaman) "Muat Halaman Berikutnya ($page/$totalHalaman)" else "Kembali ke Halaman Pertama"
        } else {
            tvStatus.text = "Tidak ada data pada halaman ini."
        }
    }
}