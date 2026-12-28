package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CuratedStations
import com.example.data.RadioPreferences
import com.example.data.RadioPreferencesRepository
import com.example.data.RadioRepository
import com.example.model.PlaybackStatus
import com.example.model.RadioStation
import com.example.model.StationCategory
import com.example.player.RadioPlayerController
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.abs

data class RadioUiState(
    val selectedStation: RadioStation? = CuratedStations.defaults.firstOrNull(),
    val visibleStations: List<RadioStation> = CuratedStations.defaults,
    val totalStationsCount: Int = CuratedStations.defaults.size,
    val playbackStatus: PlaybackStatus = PlaybackStatus.IDLE,
    val nowPlayingTitle: String? = null,
    val isMuted: Boolean = false,
    val favoriteIds: Set<String> = emptySet(),
    val selectedCategory: StationCategory = StationCategory.ALL,
    val searchQuery: String = "",
    val isRefreshingDirectory: Boolean = false,
    val isSearchingRemote: Boolean = false,
    val sleepTimerRemainingSeconds: Int? = null,
    val isDarkTheme: Boolean = true
)

private data class LocalFiltersState(
    val selectedCategory: StationCategory = StationCategory.ALL,
    val searchQuery: String = "",
    val selectedStationId: String? = null,
    val remoteDirectory: List<RadioStation> = emptyList(),
    val remoteSearchResults: List<RadioStation> = emptyList(),
    val isRefreshingDirectory: Boolean = false,
    val isSearchingRemote: Boolean = false,
    val sleepTimerRemainingSeconds: Int? = null
)

class RadioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RadioRepository()
    private val preferencesRepo = RadioPreferencesRepository(application, repository.moshi)
    private val playerController = RadioPlayerController(application)

    private val localState = MutableStateFlow(LocalFiltersState())
    private var remoteSearchJob: Job? = null
    private var sleepTimerJob: Job? = null

    val uiState: StateFlow<RadioUiState> = combine(
        preferencesRepo.preferencesFlow,
        playerController.playerState,
        localState
    ) { prefs: RadioPreferences, player, local ->
        val mergedCatalog = buildCatalog(
            customStations = prefs.customStations,
            remoteDirectory = local.remoteDirectory,
            remoteSearchResults = if (local.searchQuery.trim().length >= 2) {
                local.remoteSearchResults
            } else {
                emptyList()
            }
        )

        val resolvedSelectedId = player.activeStationId
            ?: local.selectedStationId
            ?: prefs.lastStationId
            ?: mergedCatalog.firstOrNull()?.id

        val selectedStation = mergedCatalog.firstOrNull { it.id == resolvedSelectedId }
            ?: mergedCatalog.firstOrNull()

        val filtered = filterStations(
            stations = mergedCatalog,
            category = local.selectedCategory,
            query = local.searchQuery,
            favoriteIds = prefs.favoriteIds
        )

        val statusForSelected = if (player.activeStationId == selectedStation?.id) {
            player.status
        } else {
            PlaybackStatus.IDLE
        }

        val nowPlayingForSelected = if (player.activeStationId == selectedStation?.id) {
            player.nowPlayingTitle
        } else {
            null
        }

        RadioUiState(
            selectedStation = selectedStation,
            visibleStations = filtered,
            totalStationsCount = mergedCatalog.size,
            playbackStatus = statusForSelected,
            nowPlayingTitle = nowPlayingForSelected,
            isMuted = player.isMuted,
            favoriteIds = prefs.favoriteIds,
            selectedCategory = local.selectedCategory,
            searchQuery = local.searchQuery,
            isRefreshingDirectory = local.isRefreshingDirectory,
            isSearchingRemote = local.isSearchingRemote,
            sleepTimerRemainingSeconds = local.sleepTimerRemainingSeconds,
            isDarkTheme = prefs.isDarkTheme
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RadioUiState()
    )

    init {
        playerController.connect()
        refreshDirectory()
    }

    fun refreshDirectory() {
        viewModelScope.launch {
            localState.update { it.copy(isRefreshingDirectory = true) }
            val fetched = repository.fetchLiveDirectory()
            localState.update {
                it.copy(
                    remoteDirectory = if (fetched.isNotEmpty()) fetched else it.remoteDirectory,
                    isRefreshingDirectory = false
                )
            }
        }
    }

    fun selectAndPlayStation(station: RadioStation) {
        localState.update { it.copy(selectedStationId = station.id) }
        viewModelScope.launch {
            preferencesRepo.saveLastStationId(station.id)
        }
        playerController.playStation(station)
    }

    fun togglePlayPause() {
        val station = uiState.value.selectedStation ?: return
        localState.update { it.copy(selectedStationId = station.id) }
        viewModelScope.launch {
            preferencesRepo.saveLastStationId(station.id)
        }
        playerController.togglePlayPause(station)
    }

    fun retryCurrentStation() {
        val station = uiState.value.selectedStation ?: return
        playerController.playStation(station)
    }

    fun playNextStation() {
        val currentState = uiState.value
        val list = currentState.visibleStations.ifEmpty { CuratedStations.defaults }
        if (list.isEmpty()) return
        val currentIndex = list.indexOfFirst { it.id == currentState.selectedStation?.id }
        val nextIndex = if (currentIndex == -1) 0 else (currentIndex + 1) % list.size
        selectAndPlayStation(list[nextIndex])
    }

    fun playPreviousStation() {
        val currentState = uiState.value
        val list = currentState.visibleStations.ifEmpty { CuratedStations.defaults }
        if (list.isEmpty()) return
        val currentIndex = list.indexOfFirst { it.id == currentState.selectedStation?.id }
        val prevIndex = when {
            currentIndex == -1 -> 0
            currentIndex == 0 -> list.lastIndex
            else -> currentIndex - 1
        }
        selectAndPlayStation(list[prevIndex])
    }

    fun toggleFavorite(stationId: String) {
        viewModelScope.launch {
            preferencesRepo.toggleFavorite(stationId)
        }
    }

    fun toggleMute() {
        playerController.toggleMute()
    }

    fun toggleDarkTheme() {
        val next = !uiState.value.isDarkTheme
        viewModelScope.launch {
            preferencesRepo.setDarkTheme(next)
        }
    }

    fun selectCategory(category: StationCategory) {
        localState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        localState.update { it.copy(searchQuery = query) }
        remoteSearchJob?.cancel()

        val trimmed = query.trim()
        if (trimmed.length < 2) {
            localState.update {
                it.copy(remoteSearchResults = emptyList(), isSearchingRemote = false)
            }
            return
        }

        remoteSearchJob = viewModelScope.launch {
            delay(400)
            localState.update { it.copy(isSearchingRemote = true) }
            val results = repository.searchRemoteStations(trimmed)
            localState.update {
                it.copy(remoteSearchResults = results, isSearchingRemote = false)
            }
        }
    }

    fun setSleepTimerMinutes(minutes: Int?) {
        sleepTimerJob?.cancel()
        if (minutes == null || minutes <= 0) {
            localState.update { it.copy(sleepTimerRemainingSeconds = null) }
            return
        }

        val totalSeconds = minutes * 60
        localState.update { it.copy(sleepTimerRemainingSeconds = totalSeconds) }
        sleepTimerJob = viewModelScope.launch {
            var remaining = totalSeconds
            while (remaining > 0) {
                delay(1_000)
                remaining -= 1
                localState.update { it.copy(sleepTimerRemainingSeconds = remaining) }
            }
            playerController.pause()
            localState.update { it.copy(sleepTimerRemainingSeconds = null) }
        }
    }

    fun addCustomStation(name: String, streamUrl: String, genre: String) {
        val cleanName = name.trim()
        val cleanUrl = streamUrl.trim()
        val cleanGenre = genre.trim().ifBlank { "Özel Yayın" }
        val hash = abs(cleanName.hashCode())
        val freq = 87.5f + ((hash % 205) * 0.1f)

        val newStation = RadioStation(
            id = "custom_${UUID.randomUUID()}",
            name = cleanName,
            streamUrl = cleanUrl,
            genre = cleanGenre,
            countryCode = "TR",
            bitrate = 128,
            frequencyMHz = freq,
            isCustom = true,
            tags = "custom,${cleanGenre.lowercase()}"
        )

        viewModelScope.launch {
            preferencesRepo.addCustomStation(newStation)
            selectAndPlayStation(newStation)
        }
    }

    fun deleteCustomStation(stationId: String) {
        viewModelScope.launch {
            if (uiState.value.selectedStation?.id == stationId) {
                playerController.pause()
            }
            preferencesRepo.deleteCustomStation(stationId)
        }
    }

    private fun buildCatalog(
        customStations: List<RadioStation>,
        remoteDirectory: List<RadioStation>,
        remoteSearchResults: List<RadioStation>
    ): List<RadioStation> {
        val seenNames = HashSet<String>()
        val seenUrls = HashSet<String>()
        val result = ArrayList<RadioStation>()

        fun appendAll(source: List<RadioStation>) {
            for (station in source) {
                val nameKey = station.name.lowercase().trim()
                val urlKey = station.streamUrl.lowercase().trim()
                if (seenNames.add(nameKey) && seenUrls.add(urlKey)) {
                    result.add(station)
                }
            }
        }

        appendAll(customStations)
        appendAll(CuratedStations.defaults)
        appendAll(remoteDirectory)
        appendAll(remoteSearchResults)
        return result
    }

    private fun filterStations(
        stations: List<RadioStation>,
        category: StationCategory,
        query: String,
        favoriteIds: Set<String>
    ): List<RadioStation> {
        val normalizedQuery = query.trim().lowercase()
        return stations.filter { station ->
            val matchesCategory = when (category) {
                StationCategory.ALL -> true
                StationCategory.FAVORITES -> station.id in favoriteIds
                StationCategory.TURKISH -> station.countryCode.equals("TR", ignoreCase = true) ||
                    station.tags.contains("turk") ||
                    station.tags.contains("türk")
                StationCategory.POP -> matchesAny(station, "pop", "hit", "top 40", "dance")
                StationCategory.JAZZ_LOFI -> matchesAny(
                    station,
                    "jazz", "caz", "lofi", "lo-fi", "chill", "ambient", "soul", "lounge", "akustik"
                )
                StationCategory.ROCK -> matchesAny(station, "rock", "indie", "metal", "alt", "80")
                StationCategory.CLASSIC -> matchesAny(
                    station,
                    "classic", "klasik", "sanat", "symphony", "piano", "orchestra"
                )
                StationCategory.NEWS -> matchesAny(station, "haber", "news", "talk", "spor", "info")
            }

            val matchesQuery = normalizedQuery.isEmpty() ||
                station.name.lowercase().contains(normalizedQuery) ||
                station.genre.lowercase().contains(normalizedQuery) ||
                station.tags.lowercase().contains(normalizedQuery) ||
                station.countryCode.lowercase().contains(normalizedQuery)

            matchesCategory && matchesQuery
        }
    }

    private fun matchesAny(station: RadioStation, vararg keywords: String): Boolean {
        val haystack = "${station.name} ${station.genre} ${station.tags}".lowercase()
        return keywords.any { haystack.contains(it) }
    }

    override fun onCleared() {
        remoteSearchJob?.cancel()
        sleepTimerJob?.cancel()
        playerController.release()
        super.onCleared()
    }
}
