package com.example.projectexpo.data.model

import com.google.gson.annotations.SerializedName

data class BmkgAutoGempaResponse(
    @SerializedName("Infogempa")
    val infoGempa: BmkgInfoGempa? = null
)

data class BmkgInfoGempa(
    @SerializedName("gempa")
    val gempa: BmkgGempaDto? = null
)

data class BmkgGempaDto(
    @SerializedName("Tanggal")
    val tanggal: String? = null,
    @SerializedName("Jam")
    val jam: String? = null,
    @SerializedName("Magnitude")
    val magnitude: String? = null,
    @SerializedName("Kedalaman")
    val kedalaman: String? = null,
    @SerializedName("Wilayah")
    val wilayah: String? = null,
    @SerializedName("Potensi")
    val potensi: String? = null,
    @SerializedName("Dirasakan")
    val dirasakan: String? = null,
    @SerializedName("Lintang")
    val lintang: String? = null,
    @SerializedName("Bujur")
    val bujur: String? = null
)

data class BmkgQuake(
    val magnitude: String,
    val shortRegion: String,
    val fullRegion: String,
    val date: String,
    val time: String,
    val depth: String,
    val potential: String,
    val felt: String,
    val coordinates: String,
    val latitude: Double = -7.98,
    val longitude: Double = 110.27,
    val isLive: Boolean
) {
    val bannerText: String
        get() = "Peringatan Dini BMKG • Gempa M $magnitude - $shortRegion"

    val isTsunamiPotential: Boolean
        get() {
            val lower = potential.lowercase()
            return lower.contains("berpotensi tsunami") && !lower.contains("tidak berpotensi")
        }

    companion object {
        val FALLBACK = BmkgQuake(
            magnitude = "5.2",
            shortRegion = "Bantul",
            fullRegion = "14 km Barat Daya Bantul",
            date = "18 Des 2026",
            time = "14:05 WIB",
            depth = "10 km",
            potential = "Tidak berpotensi tsunami",
            felt = "III-IV Bantul, III Yogyakarta, II-III Sleman",
            coordinates = "7.98° LS, 110.27° BT",
            latitude = -7.98,
            longitude = 110.27,
            isLive = false
        )
    }
}
