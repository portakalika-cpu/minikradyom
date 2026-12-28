package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class RadioBrowserStationDto(
    @Json(name = "stationuuid") val stationUuid: String = "",
    @Json(name = "name") val name: String = "",
    @Json(name = "url_resolved") val urlResolved: String = "",
    @Json(name = "url") val url: String = "",
    @Json(name = "favicon") val favicon: String = "",
    @Json(name = "tags") val tags: String = "",
    @Json(name = "countrycode") val countryCode: String = "",
    @Json(name = "bitrate") val bitrate: Int = 0,
    @Json(name = "lastcheckok") val lastCheckOk: Int = 0,
    @Json(name = "hls") val hls: Int = 0
)

interface RadioBrowserApi {
    @GET("json/stations/search")
    suspend fun getTurkishStations(
        @Query("countrycode") countryCode: String = "TR",
        @Query("order") order: String = "clickcount",
        @Query("reverse") reverse: Boolean = true,
        @Query("hidebroken") hideBroken: Boolean = true,
        @Query("limit") limit: Int = 40
    ): List<RadioBrowserStationDto>

    @GET("json/stations/search")
    suspend fun searchStations(
        @Query("name") name: String,
        @Query("order") order: String = "clickcount",
        @Query("reverse") reverse: Boolean = true,
        @Query("hidebroken") hideBroken: Boolean = true,
        @Query("limit") limit: Int = 25
    ): List<RadioBrowserStationDto>
}
