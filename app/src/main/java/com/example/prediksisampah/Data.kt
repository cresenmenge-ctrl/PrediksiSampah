package com.example.prediksisampah

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken

data class Data(
    val id: Int = 0,

    @SerializedName("Hari_Tanggal")
    val hariTanggal: String? = null,

    @SerializedName("Jenis Sampah")
    val jenisSampah: Int = 0,

    @SerializedName("Tempat")
    val tempat: Int = 0,

    @SerializedName("Jumlah_Sampah (ton)")
    val jumlahSampah: Double = 0.0,

    @SerializedName("Sudah Diangkut?")
    val sudahDiangkut: Int = 0,

    @SerializedName("Prediksi_Sampah (ton)")
    val prediksiSampah: Double = 0.0,

    // Fallback fields for legacy/compatibility
    val MonsoonIntensity: Int = 0,
    val TopographyDrainage: Int = 0,
    val RiverManagement: Int = 0,
    val Deforestation: Int = 0,
    val Urbanization: Int = 0,
    val ClimateChange: Int = 0,
    val DamsQuality: Int = 0,
    val Siltation: Int = 0,
    val AgriculturalPractices: Int = 0,
    val Encroachments: Int = 0,
    val IneffectiveDisasterPreparedness: Int = 0,
    val DrainageSystems: Int = 0,
    val CoastalVulnerability: Int = 0,
    val Landslides: Int = 0,
    val Watersheds: Int = 0,
    val DeterioratingInfrastructure: Int = 0,
    val PopulationScore: Int = 0,
    val WetlandLoss: Int = 0,
    val InadequatePlanning: Int = 0
) {
    fun getJenisSampahLabel(): String {
        return when (jenisSampah) {
            1 -> "Organik (Jenis 1)"
            2 -> "Anorganik (Jenis 2)"
            3 -> "B3 / Khusus (Jenis 3)"
            else -> "Jenis #$jenisSampah"
        }
    }

    fun getTempatLabel(): String {
        return "TPS #$tempat"
    }

    fun isDiangkut(): Boolean = sudahDiangkut == 1

    fun getStatusLabel(): String {
        return if (isDiangkut()) "Sudah Diangkut" else "Belum Diangkut"
    }
}

fun parseData(element: JsonElement): List<Data> {
    val gson = Gson()
    val listType = object : TypeToken<List<Data>>() {}.type

    return when {
        element.isJsonArray -> {
            val list = gson.fromJson<List<Data>>(element, listType) ?: emptyList()
            list.mapIndexed { index, item ->
                if (item.id == 0) item.copy(id = index + 1) else item
            }
        }
        element.isJsonObject -> {
            val obj = element.asJsonObject
            val candidateKeys = listOf("data", "result", "items", "list", "rows", "results", "content")
            for (key in candidateKeys) {
                if (obj.has(key) && obj.get(key).isJsonArray) {
                    val parsed = gson.fromJson<List<Data>>(obj.get(key), listType)
                    if (!parsed.isNullOrEmpty()) {
                        return parsed.mapIndexed { index, item ->
                            if (item.id == 0) item.copy(id = index + 1) else item
                        }
                    }
                }
            }
            emptyList()
        }
        else -> emptyList()
    }
}