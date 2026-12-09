package com.example.prediksisampah

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale

class ResultActivity : AppCompatActivity() {
    private lateinit var predictorSystem: PredictorSystem
    private lateinit var resultText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_result)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        resultText = findViewById(R.id.resultText)
        predictorSystem = PredictorSystem(this)

        val id = intent.getIntExtra("id", 0)
        val hariTanggal = intent.getStringExtra("hariTanggal")
        val jenisSampah = intent.getIntExtra("jenisSampah", 0)
        val tempat = intent.getIntExtra("tempat", 0)
        val jumlahSampah = intent.getDoubleExtra("jumlahSampah", 0.0)
        val sudahDiangkut = intent.getIntExtra("sudahDiangkut", 0)
        val prediksiSampah = intent.getDoubleExtra("prediksiSampah", 0.0)

        val tvTanggalDetail = findViewById<TextView>(R.id.tvTanggalDetail)
        val tvStatusDetail = findViewById<TextView>(R.id.tvStatusDetail)
        val tvJenisDetail = findViewById<TextView>(R.id.tvJenisDetail)
        val tvTempatDetail = findViewById<TextView>(R.id.tvTempatDetail)
        val tvJumlahDetail = findViewById<TextView>(R.id.tvJumlahDetail)
        val tvPrediksiDetail = findViewById<TextView>(R.id.tvPrediksiDetail)

        tvTanggalDetail.text = hariTanggal ?: "Data Sampah #$id"

        tvJenisDetail.text = when (jenisSampah) {
            1 -> "Organik (Jenis 1)"
            2 -> "Anorganik (Jenis 2)"
            3 -> "B3 / Khusus (Jenis 3)"
            else -> "Jenis #$jenisSampah"
        }
        tvTempatDetail.text = "TPS #$tempat"
        tvJumlahDetail.text = String.format(Locale.getDefault(), "%.2f ton", jumlahSampah)
        tvPrediksiDetail.text = String.format(Locale.getDefault(), "%.2f ton", prediksiSampah)

        if (sudahDiangkut == 1) {
            tvStatusDetail.text = "Sudah Diangkut"
            tvStatusDetail.setTextColor(ContextCompat.getColor(this, R.color.status_green_text))
            tvStatusDetail.background = GradientDrawable().apply {
                setColor(ContextCompat.getColor(this@ResultActivity, R.color.status_green_bg))
                cornerRadius = 20f
            }
        } else {
            tvStatusDetail.text = "Belum Diangkut"
            tvStatusDetail.setTextColor(ContextCompat.getColor(this, R.color.status_orange_text))
            tvStatusDetail.background = GradientDrawable().apply {
                setColor(ContextCompat.getColor(this@ResultActivity, R.color.status_orange_bg))
                cornerRadius = 20f
            }
        }

        val features: Array<Any> = arrayOf(
            jenisSampah,
            tempat,
            jumlahSampah,
            sudahDiangkut,
            prediksiSampah,
            intent.getIntExtra("MonsoonIntensity", 0),
            intent.getIntExtra("TopographyDrainage", 0),
            intent.getIntExtra("RiverManagement", 0),
            intent.getIntExtra("Deforestation", 0),
            intent.getIntExtra("Urbanization", 0),
            intent.getIntExtra("ClimateChange", 0),
            intent.getIntExtra("DamsQuality", 0),
            intent.getIntExtra("Siltation", 0),
            intent.getIntExtra("AgriculturalPractices", 0),
            intent.getIntExtra("Encroachments", 0),
            intent.getIntExtra("IneffectiveDisasterPreparedness", 0),
            intent.getIntExtra("DrainageSystems", 0),
            intent.getIntExtra("CoastalVulnerability", 0),
            intent.getIntExtra("Landslides", 0)
        )

        // Dapatkan hasil prediksi dari TFLite
        val resultPrediction = predictorSystem.getPrediction(features)

        val diff = prediksiSampah - jumlahSampah
        val diffStatus = if (diff >= 0) {
            String.format(Locale.getDefault(), "Perkiraan peningkatan volume: +%.2f ton", diff)
        } else {
            String.format(Locale.getDefault(), "Perkiraan penurunan volume: %.2f ton", diff)
        }

        if (resultPrediction.isNotEmpty()) {
            val probability = resultPrediction[0]
            val statusPenanganan = if (probability > 0.5f) {
                "⚠️ Potensi Penumpukan Tinggi / Banjir Sampah"
            } else {
                "✅ Kondisi Normal / Penanganan Cukup"
            }

            resultText.text = """
                • Evaluasi Model TFLite: $statusPenanganan
                • Probabilitas Indeks Risiko: ${String.format(Locale.getDefault(), "%.2f", probability * 100)}%
                • Selisih Estimasi: $diffStatus
                • Rekomendasi Armada: ${if (sudahDiangkut == 0) "Segera kirim armada ke TPS #$tempat" else "Sampah di TPS #$tempat telah diangkut"}
            """.trimIndent()
        } else {
            resultText.text = """
                • Estimasi Selisih: $diffStatus
                • Status Pengangkutan: ${if (sudahDiangkut == 1) "Sudah Diangkut" else "Belum Diangkut (Perlu Perhatian)"}
                • TFLite Inference: Model siap digunakan untuk klasifikasi lanjutan.
            """.trimIndent()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        predictorSystem.close()
    }
}