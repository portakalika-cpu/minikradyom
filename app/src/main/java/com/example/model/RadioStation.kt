package com.example.model

import androidx.annotation.StringRes
import com.example.R
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class RadioStation(
    val id: String,
    val name: String,
    val streamUrl: String,
    val genre: String,
    val countryCode: String = "TR",
    val bitrate: Int = 128,
    val faviconUrl: String = "",
    val frequencyMHz: Float = 98.4f,
    val isCustom: Boolean = false,
    val tags: String = ""
) {
    val frequencyFormatted: String
        get() = String.format(java.util.Locale.US, "%.1f FM", frequencyMHz)
}

enum class StationCategory(@StringRes val labelRes: Int) {
    ALL(R.string.category_all),
    FAVORITES(R.string.category_favorites),
    TURKISH(R.string.category_turkish),
    POP(R.string.category_pop),
    JAZZ_LOFI(R.string.category_jazz),
    ROCK(R.string.category_rock),
    CLASSIC(R.string.category_classic),
    NEWS(R.string.category_news)
}

enum class PlaybackStatus {
    IDLE,
    CONNECTING,
    PLAYING,
    PAUSED,
    ERROR
}
