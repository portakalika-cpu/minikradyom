package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PlaybackStatus
import com.example.model.RadioStation
import com.example.model.StationCategory
import com.example.ui.components.AddCustomStationSheet
import com.example.ui.components.SleepTimerSheet
import com.example.ui.components.StationListItem
import com.example.ui.components.TunerDeckCard
import com.example.viewmodel.RadioUiState

@Composable
fun RadioScreen(
    uiState: RadioUiState,
    onSelectStation: (RadioStation) -> Unit,
    onTogglePlayPause: () -> Unit,
    onPreviousStation: () -> Unit,
    onNextStation: () -> Unit,
    onRetryStation: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleMute: () -> Unit,
    onSelectCategory: (StationCategory) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onRefreshDirectory: () -> Unit,
    onSetSleepTimer: (Int?) -> Unit,
    onAddCustomStation: (name: String, url: String, genre: String) -> Unit,
    onDeleteCustomStation: (String) -> Unit,
    onToggleTheme: () -> Unit
) {
    var showSleepTimerSheet by rememberSaveable { mutableStateOf(false) }
    var showAddStationSheet by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isExpanded = maxWidth >= 720.dp

            if (isExpanded) {
                // Canonical Two-Pane Adaptive Layout for tablets & landscape foldables
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.46f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        RadioTopBar(
                            isDarkTheme = uiState.isDarkTheme,
                            isRefreshing = uiState.isRefreshingDirectory,
                            onRefresh = onRefreshDirectory,
                            onToggleTheme = onToggleTheme,
                            onAddStation = { showAddStationSheet = true }
                        )
                        TunerDeckCard(
                            station = uiState.selectedStation,
                            playbackStatus = uiState.playbackStatus,
                            nowPlayingTitle = uiState.nowPlayingTitle,
                            isFavorite = uiState.selectedStation?.id in uiState.favoriteIds,
                            isMuted = uiState.isMuted,
                            sleepTimerRemainingSeconds = uiState.sleepTimerRemainingSeconds,
                            onTogglePlayPause = onTogglePlayPause,
                            onPrevious = onPreviousStation,
                            onNext = onNextStation,
                            onToggleFavorite = {
                                uiState.selectedStation?.id?.let(onToggleFavorite)
                            },
                            onToggleMute = onToggleMute,
                            onOpenSleepTimer = { showSleepTimerSheet = true },
                            onRetry = onRetryStation
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.54f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StationBrowserSection(
                            uiState = uiState,
                            onSearchQueryChange = onSearchQueryChange,
                            onSelectCategory = onSelectCategory,
                            onSelectStation = onSelectStation,
                            onToggleFavorite = onToggleFavorite,
                            onDeleteCustomStation = onDeleteCustomStation,
                            onAddStationClick = { showAddStationSheet = true },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            } else {
                // Compact Handheld Layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp)
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RadioTopBar(
                        isDarkTheme = uiState.isDarkTheme,
                        isRefreshing = uiState.isRefreshingDirectory,
                        onRefresh = onRefreshDirectory,
                        onToggleTheme = onToggleTheme,
                        onAddStation = { showAddStationSheet = true },
                        modifier = Modifier.padding(top = 6.dp)
                    )

                    TunerDeckCard(
                        station = uiState.selectedStation,
                        playbackStatus = uiState.playbackStatus,
                        nowPlayingTitle = uiState.nowPlayingTitle,
                        isFavorite = uiState.selectedStation?.id in uiState.favoriteIds,
                        isMuted = uiState.isMuted,
                        sleepTimerRemainingSeconds = uiState.sleepTimerRemainingSeconds,
                        onTogglePlayPause = onTogglePlayPause,
                        onPrevious = onPreviousStation,
                        onNext = onNextStation,
                        onToggleFavorite = {
                            uiState.selectedStation?.id?.let(onToggleFavorite)
                        },
                        onToggleMute = onToggleMute,
                        onOpenSleepTimer = { showSleepTimerSheet = true },
                        onRetry = onRetryStation
                    )

                    StationBrowserSection(
                        uiState = uiState,
                        onSearchQueryChange = onSearchQueryChange,
                        onSelectCategory = onSelectCategory,
                        onSelectStation = onSelectStation,
                        onToggleFavorite = onToggleFavorite,
                        onDeleteCustomStation = onDeleteCustomStation,
                        onAddStationClick = { showAddStationSheet = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showSleepTimerSheet) {
        SleepTimerSheet(
            remainingSeconds = uiState.sleepTimerRemainingSeconds,
            onSelectMinutes = onSetSleepTimer,
            onDismiss = { showSleepTimerSheet = false }
        )
    }

    if (showAddStationSheet) {
        AddCustomStationSheet(
            onSave = onAddCustomStation,
            onDismiss = { showAddStationSheet = false }
        )
    }
}

@Composable
private fun RadioTopBar(
    isDarkTheme: Boolean,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onToggleTheme: () -> Unit,
    onAddStation: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Radio,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("refresh_stations_button")
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.refresh_stations),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.testTag("theme_toggle_button")
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = stringResource(R.string.theme_toggle),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(21.dp)
                )
            }

            IconButton(
                onClick = onAddStation,
                modifier = Modifier.testTag("add_station_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.add_station),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StationBrowserSection(
    uiState: RadioUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (StationCategory) -> Unit,
    onSelectStation: (RadioStation) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDeleteCustomStation: (String) -> Unit,
    onAddStationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Search Input
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
                Text(
                    text = stringResource(R.string.search_placeholder),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                when {
                    uiState.isSearchingRemote -> {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    uiState.searchQuery.isNotEmpty() -> {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.testTag("clear_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.clear_search),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("station_search_input")
        )

        // Category Filter Row + Station Counter
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            items(StationCategory.entries) { category ->
                val isSelected = uiState.selectedCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectCategory(category) },
                    label = {
                        Text(
                            text = stringResource(category.labelRes),
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                        selectedBorderColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("category_chip_${category.name.lowercase()}")
                )
            }
        }

        // Station List or Friendly Empty State
        if (uiState.visibleStations.isEmpty()) {
            EmptyStationsView(
                isFavoritesFilter = uiState.selectedCategory == StationCategory.FAVORITES &&
                    uiState.searchQuery.isBlank(),
                onAddStationClick = onAddStationClick,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("station_list"),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "count_header") {
                    Text(
                        text = stringResource(R.string.stations_count_format, uiState.visibleStations.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                    )
                }

                items(
                    items = uiState.visibleStations,
                    key = { it.id }
                ) { station ->
                    val isSelected = uiState.selectedStation?.id == station.id
                    val isPlaying = isSelected && uiState.playbackStatus == PlaybackStatus.PLAYING
                    StationListItem(
                        station = station,
                        isSelected = isSelected,
                        isPlaying = isPlaying,
                        isFavorite = station.id in uiState.favoriteIds,
                        onSelect = { onSelectStation(station) },
                        onToggleFavorite = { onToggleFavorite(station.id) },
                        onDeleteCustom = if (station.isCustom) {
                            { onDeleteCustomStation(station.id) }
                        } else {
                            null
                        }
                    )
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.navigationBarsPadding())
                }
            }
        }
    }
}

@Composable
private fun EmptyStationsView(
    isFavoritesFilter: Boolean,
    onAddStationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Icon(
                imageVector = if (isFavoritesFilter) Icons.Rounded.FavoriteBorder else Icons.Rounded.SearchOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(
                if (isFavoritesFilter) R.string.empty_favorites_title else R.string.empty_search_title
            ),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(
                if (isFavoritesFilter) R.string.empty_favorites_desc else R.string.empty_search_desc
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (!isFavoritesFilter) {
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onAddStationClick,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("empty_add_station_button")
            ) {
                Text(stringResource(R.string.add_station))
            }
        }
    }
}
