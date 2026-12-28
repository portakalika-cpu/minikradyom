package com.example.data

import com.example.model.RadioStation
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import kotlin.math.abs

class RadioRepository {
    val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", "MinikRadyoAndroid/1.0")
                .build()
            chain.proceed(request)
        }
        .build()

    private val mirrorBaseUrls = listOf(
        "https://de1.api.radio-browser.info/",
        "https://fi1.api.radio-browser.info/",
        "https://at1.api.radio-browser.info/"
    )

    private val apis: List<RadioBrowserApi> = mirrorBaseUrls.map { baseUrl ->
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(RadioBrowserApi::class.java)
    }

    suspend fun fetchLiveDirectory(): List<RadioStation> = withContext(Dispatchers.IO) {
        for (api in apis) {
            val result = runCatching {
                api.getTurkishStations(limit = 40)
            }.getOrNull()

            if (!result.isNullOrEmpty()) {
                return@withContext result.mapNotNull { it.toDomainOrNull() }
                    .distinctBy { it.name.lowercase().trim() }
            }
        }
        emptyList()
    }

    suspend fun searchRemoteStations(query: String): List<RadioStation> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()
        for (api in apis) {
            val result = runCatching {
                api.searchStations(name = trimmed, limit = 25)
            }.getOrNull()

            if (!result.isNullOrEmpty()) {
                return@withContext result.mapNotNull { it.toDomainOrNull() }
                    .distinctBy { it.name.lowercase().trim() }
            }
        }
        emptyList()
    }

    private fun RadioBrowserStationDto.toDomainOrNull(): RadioStation? {
        val stream = (urlResolved.ifBlank { url }).trim()
        val cleanName = name.trim().replace(Regex("\\s+"), " ")
        if (cleanName.isBlank() || stream.isBlank()) return null
        if (!stream.startsWith("http://") && !stream.startsWith("https://")) return null
        if (lastCheckOk == 0) return null

        val primaryGenre = tags.split(",")
            .map { it.trim() }
            .firstOrNull { it.isNotBlank() && it.length <= 24 }
            ?.replaceFirstChar { it.uppercase() }
            ?: if (countryCode.equals("TR", ignoreCase = true)) "Türkçe Radyo" else "Canlı Radyo"

        // Deterministic pleasant FM dial position between 87.5 and 108.0 MHz
        val hash = abs((stationUuid.ifBlank { cleanName }).hashCode())
        val steps = hash % 205
        val freq = 87.5f + (steps * 0.1f)

        return RadioStation(
            id = "rb_${stationUuid.ifBlank { cleanName.hashCode().toString() }}",
            name = cleanName,
            streamUrl = stream,
            genre = primaryGenre,
            countryCode = countryCode.ifBlank { "TR" }.uppercase(),
            bitrate = if (bitrate > 0) bitrate else 128,
            faviconUrl = favicon.trim().takeIf { it.startsWith("https://") }.orEmpty(),
            frequencyMHz = freq,
            isCustom = false,
            tags = tags.lowercase()
        )
    }
}
