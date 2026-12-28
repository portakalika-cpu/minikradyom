package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.RadioScreen
import com.example.ui.theme.MinikRadyoTheme
import com.example.viewmodel.RadioViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val viewModel: RadioViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.isDarkTheme) {
                val style = if (uiState.isDarkTheme) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    )
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            MinikRadyoTheme(darkTheme = uiState.isDarkTheme) {
                RadioScreen(
                    uiState = uiState,
                    onSelectStation = viewModel::selectAndPlayStation,
                    onTogglePlayPause = viewModel::togglePlayPause,
                    onPreviousStation = viewModel::playPreviousStation,
                    onNextStation = viewModel::playNextStation,
                    onRetryStation = viewModel::retryCurrentStation,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onToggleMute = viewModel::toggleMute,
                    onSelectCategory = viewModel::selectCategory,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onRefreshDirectory = viewModel::refreshDirectory,
                    onSetSleepTimer = viewModel::setSleepTimerMinutes,
                    onAddCustomStation = viewModel::addCustomStation,
                    onDeleteCustomStation = viewModel::deleteCustomStation,
                    onToggleTheme = viewModel::toggleDarkTheme
                )
            }
        }
    }
}
