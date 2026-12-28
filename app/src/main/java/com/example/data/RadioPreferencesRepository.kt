package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.RadioStation
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.radioDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "minik_radyo_prefs"
)

data class RadioPreferences(
    val favoriteIds: Set<String> = emptySet(),
    val lastStationId: String? = null,
    val customStations: List<RadioStation> = emptyList(),
    val isDarkTheme: Boolean = true
)

class RadioPreferencesRepository(
    private val context: Context,
    private val moshi: Moshi
) {
    private val favoriteIdsKey = stringSetPreferencesKey("favorite_station_ids")
    private val lastStationIdKey = stringPreferencesKey("last_station_id")
    private val customStationsKey = stringPreferencesKey("custom_stations_json")
    private val darkThemeKey = booleanPreferencesKey("is_dark_theme")

    private val stationListType = Types.newParameterizedType(List::class.java, RadioStation::class.java)
    private val stationListAdapter = moshi.adapter<List<RadioStation>>(stationListType)

    val preferencesFlow: Flow<RadioPreferences> = context.radioDataStore.data.map { prefs ->
        val customJson = prefs[customStationsKey]
        val parsedCustom = if (customJson.isNullOrBlank()) {
            emptyList()
        } else {
            runCatching { stationListAdapter.fromJson(customJson).orEmpty() }.getOrDefault(emptyList())
        }
        RadioPreferences(
            favoriteIds = prefs[favoriteIdsKey].orEmpty(),
            lastStationId = prefs[lastStationIdKey],
            customStations = parsedCustom,
            isDarkTheme = prefs[darkThemeKey] ?: true
        )
    }

    suspend fun toggleFavorite(stationId: String) {
        context.radioDataStore.edit { prefs ->
            val current = prefs[favoriteIdsKey].orEmpty().toMutableSet()
            if (!current.add(stationId)) {
                current.remove(stationId)
            }
            prefs[favoriteIdsKey] = current
        }
    }

    suspend fun saveLastStationId(stationId: String) {
        context.radioDataStore.edit { prefs ->
            prefs[lastStationIdKey] = stationId
        }
    }

    suspend fun addCustomStation(station: RadioStation) {
        context.radioDataStore.edit { prefs ->
            val current = prefs[customStationsKey]?.let { json ->
                runCatching { stationListAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
            }.orEmpty().toMutableList()
            current.add(0, station)
            prefs[customStationsKey] = stationListAdapter.toJson(current)
        }
    }

    suspend fun deleteCustomStation(stationId: String) {
        context.radioDataStore.edit { prefs ->
            val current = prefs[customStationsKey]?.let { json ->
                runCatching { stationListAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
            }.orEmpty().filterNot { it.id == stationId }
            prefs[customStationsKey] = stationListAdapter.toJson(current)

            val favs = prefs[favoriteIdsKey].orEmpty().toMutableSet()
            if (favs.remove(stationId)) {
                prefs[favoriteIdsKey] = favs
            }
        }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.radioDataStore.edit { prefs ->
            prefs[darkThemeKey] = isDark
        }
    }
}
