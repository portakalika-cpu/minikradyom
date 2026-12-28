package com.example.player

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.model.PlaybackStatus
import com.example.model.RadioStation
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PlayerState(
    val status: PlaybackStatus = PlaybackStatus.IDLE,
    val activeStationId: String? = null,
    val nowPlayingTitle: String? = null,
    val isMuted: Boolean = false,
    val errorStationId: String? = null
)

class RadioPlayerController(private val appContext: Context) {

    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var pendingStation: RadioStation? = null

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            syncPlaybackState()
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            syncPlaybackState()
        }

        override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
            syncPlaybackState()
        }

        override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
            val streamTitle = mediaMetadata.title?.toString()?.trim()
            val artist = mediaMetadata.artist?.toString()?.trim()
            val composed = when {
                !artist.isNullOrBlank() && !streamTitle.isNullOrBlank() -> "$artist — $streamTitle"
                !streamTitle.isNullOrBlank() -> streamTitle
                else -> null
            }
            _playerState.update { state ->
                state.copy(nowPlayingTitle = composed)
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            _playerState.update { state ->
                state.copy(
                    status = PlaybackStatus.ERROR,
                    errorStationId = state.activeStationId
                )
            }
        }
    }

    fun connect() {
        if (controllerFuture != null) return
        val sessionToken = SessionToken(
            appContext,
            ComponentName(appContext, RadioPlaybackService::class.java)
        )
        val future = MediaController.Builder(appContext, sessionToken).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                runCatching { future.get() }.onSuccess { controller ->
                    mediaController = controller
                    controller.addListener(playerListener)
                    val currentId = controller.currentMediaItem?.mediaId
                    if (currentId != null) {
                        _playerState.update {
                            it.copy(
                                activeStationId = currentId,
                                isMuted = controller.volume == 0f
                            )
                        }
                        syncPlaybackState()
                    }
                    pendingStation?.let { station ->
                        pendingStation = null
                        playStation(station)
                    }
                }
            },
            ContextCompat.getMainExecutor(appContext)
        )
    }

    fun playStation(station: RadioStation) {
        val controller = mediaController
        if (controller == null) {
            pendingStation = station
            _playerState.update {
                it.copy(
                    activeStationId = station.id,
                    status = PlaybackStatus.CONNECTING,
                    nowPlayingTitle = null,
                    errorStationId = null
                )
            }
            connect()
            return
        }

        val metadataBuilder = MediaMetadata.Builder()
            .setTitle(station.name)
            .setArtist(station.genre)
            .setStation(station.name)

        if (station.faviconUrl.isNotBlank()) {
            metadataBuilder.setArtworkUri(Uri.parse(station.faviconUrl))
        }

        val mediaItem = MediaItem.Builder()
            .setMediaId(station.id)
            .setUri(station.streamUrl)
            .setMediaMetadata(metadataBuilder.build())
            .build()

        _playerState.update {
            it.copy(
                activeStationId = station.id,
                status = PlaybackStatus.CONNECTING,
                nowPlayingTitle = null,
                errorStationId = null
            )
        }

        controller.setMediaItem(mediaItem)
        controller.prepare()
        controller.play()
    }

    fun togglePlayPause(selectedStation: RadioStation?) {
        val controller = mediaController
        val currentState = _playerState.value

        if (selectedStation == null) return

        val sameStation = currentState.activeStationId == selectedStation.id
        if (controller == null || !sameStation || currentState.status == PlaybackStatus.ERROR || currentState.status == PlaybackStatus.IDLE) {
            playStation(selectedStation)
            return
        }

        if (controller.isPlaying || controller.playWhenReady) {
            controller.pause()
        } else {
            // Re-prepare live stream so we jump right back to the live edge
            controller.prepare()
            controller.play()
        }
    }

    fun pause() {
        mediaController?.pause()
    }

    fun toggleMute() {
        val controller = mediaController ?: return
        val currentlyMuted = controller.volume == 0f
        controller.volume = if (currentlyMuted) 1f else 0f
        _playerState.update { it.copy(isMuted = !currentlyMuted) }
    }

    private fun syncPlaybackState() {
        val controller = mediaController ?: return
        val status = when {
            controller.playerError != null -> PlaybackStatus.ERROR
            controller.playbackState == Player.STATE_BUFFERING && controller.playWhenReady -> PlaybackStatus.CONNECTING
            controller.isPlaying -> PlaybackStatus.PLAYING
            controller.playbackState == Player.STATE_READY && !controller.playWhenReady -> PlaybackStatus.PAUSED
            controller.playbackState == Player.STATE_ENDED -> PlaybackStatus.PAUSED
            controller.playbackState == Player.STATE_IDLE && _playerState.value.activeStationId != null -> PlaybackStatus.PAUSED
            else -> PlaybackStatus.IDLE
        }
        _playerState.update { state ->
            state.copy(
                status = status,
                isMuted = controller.volume == 0f,
                errorStationId = if (status == PlaybackStatus.ERROR) state.activeStationId else null
            )
        }
    }

    fun release() {
        mediaController?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        mediaController = null
    }
}
