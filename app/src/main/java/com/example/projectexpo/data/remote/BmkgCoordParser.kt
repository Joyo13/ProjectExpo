package com.example.projectexpo.data.remote

object BmkgCoordParser {
    // Mengubah "7.98 LS" -> -7.98 dan "110.27 BT" -> 110.27 dengan fallback aman
    fun parseLat(raw: String?, fallback: Double = -7.98): Double = runCatching {
        val clean = raw?.trim()?.uppercase() ?: return fallback
        val num = clean.replace(Regex("[^0-9.]"), "").toDouble()
        if (clean.contains("LS") || clean.contains("S")) -num else num
    }.getOrDefault(fallback)

    fun parseLng(raw: String?, fallback: Double = 110.27): Double = runCatching {
        val clean = raw?.trim()?.uppercase() ?: return fallback
        val num = clean.replace(Regex("[^0-9.]"), "").toDouble()
        if (clean.contains("BB") || clean.contains("W")) -num else num
    }.getOrDefault(fallback)
}
