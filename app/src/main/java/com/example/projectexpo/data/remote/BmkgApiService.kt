package com.example.projectexpo.data.remote

import com.example.projectexpo.data.model.BmkgAutoGempaResponse
import com.example.projectexpo.data.model.BmkgQuake
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

interface BmkgApiService {
    @GET("DataMKG/TEWS/autogempa.json")
    suspend fun getAutoGempa(): BmkgAutoGempaResponse
}

object BmkgRemoteDataSource {
    private const val BASE_URL = "https://data.bmkg.go.id/"

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build()
    }

    private val apiService: BmkgApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BmkgApiService::class.java)
    }

    suspend fun fetchLatestQuakeSafe(fallback: BmkgQuake = BmkgQuake.FALLBACK): BmkgQuake {
        return try {
            val dto = apiService.getAutoGempa().infoGempa?.gempa
            if (dto == null || dto.magnitude.isNullOrBlank()) {
                fallback
            } else {
                val rawRegion = dto.wilayah.orEmpty().trim()
                val shortRegion = extractShortRegion(rawRegion)
                val latRaw = dto.lintang.orEmpty().trim()
                val lonRaw = dto.bujur.orEmpty().trim()
                val parsedLat = BmkgCoordParser.parseLat(latRaw, fallback.latitude)
                val parsedLng = BmkgCoordParser.parseLng(lonRaw, fallback.longitude)
                BmkgQuake(
                    magnitude = dto.magnitude.trim(),
                    shortRegion = shortRegion,
                    fullRegion = rawRegion.ifBlank { fallback.fullRegion },
                    date = dto.tanggal.orEmpty().ifBlank { fallback.date },
                    time = dto.jam.orEmpty().ifBlank { fallback.time },
                    depth = dto.kedalaman.orEmpty().ifBlank { fallback.depth },
                    potential = dto.potensi.orEmpty().ifBlank { fallback.potential },
                    felt = dto.dirasakan.orEmpty().ifBlank { "Belum ada laporan skala MMI" },
                    coordinates = if (latRaw.isNotBlank() && lonRaw.isNotBlank()) {
                        "$latRaw, $lonRaw"
                    } else {
                        fallback.coordinates
                    },
                    latitude = parsedLat,
                    longitude = parsedLng,
                    isLive = true
                )
            }
        } catch (_: Exception) {
            fallback
        }
    }

    private fun extractShortRegion(rawRegion: String): String {
        if (rawRegion.isBlank()) return BmkgQuake.FALLBACK.shortRegion
        val parts = rawRegion.split(" ")
        val tail = parts.lastOrNull().orEmpty()
        val cleaned = tail.substringBefore("-").lowercase().replaceFirstChar { it.uppercase() }
        return cleaned.ifBlank { rawRegion.take(24) }
    }
}
