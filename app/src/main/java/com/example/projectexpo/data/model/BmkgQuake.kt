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
    val isLive: Boolean
) {
    val bannerText: String
        get() = "Peringatan Dini BMKG • Gempa M $magnitude - $shortRegion"

    companion object {
        val FALLBACK = BmkgQuake(
            magnitude = "5.2",
            shortRegion = "Bantul",
            fullRegion = "25 km BaratDaya BANTUL-DIY",
            date = "Pembaruan Cadangan",
            time = "Terakhir tersinkron",
            depth = "10 km",
            potential = "Tidak berpotensi tsunami",
            felt = "III-IV Bantul, III Yogyakarta, II-III Sleman",
            coordinates = "8.05 LS - 110.28 BT",
            isLive = false
        )
    }
}
