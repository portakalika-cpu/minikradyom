package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.PlaybackStatus
import com.example.model.RadioStation
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.CreamInk
import com.example.ui.theme.CreamInkMuted
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkOutline
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.OnAmberDark
import com.example.ui.theme.SignalMint
import com.example.ui.theme.WarmCoral
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun TunerDeckCard(
    station: RadioStation?,
    playbackStatus: PlaybackStatus,
    nowPlayingTitle: String?,
    isFavorite: Boolean,
    isMuted: Boolean,
    sleepTimerRemainingSeconds: Int?,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_radio_deck_backdrop_1798391401290)
    } else {
        null
    }

    val pulseTransition = rememberInfiniteTransition(label = "signal_led")
    val ledPulse by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "led_alpha"
    )

    val ledColor = when (playbackStatus) {
        PlaybackStatus.PLAYING -> SignalMint
        PlaybackStatus.CONNECTING -> AmberGlow
        PlaybackStatus.ERROR -> WarmCoral
        else -> CreamInkMuted.copy(alpha = 0.45f)
    }

    val statusText = when (playbackStatus) {
        PlaybackStatus.PLAYING -> stringResource(R.string.status_live)
        PlaybackStatus.CONNECTING -> stringResource(R.string.status_connecting)
        PlaybackStatus.PAUSED -> stringResource(R.string.status_paused)
        PlaybackStatus.ERROR -> stringResource(R.string.status_error)
        PlaybackStatus.IDLE -> stringResource(R.string.status_ready)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("tuner_deck_card"),
        shape = RoundedCornerShape(26.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, DarkOutline.copy(alpha = 0.55f)),
        tonalElevation = 6.dp,
        shadowElevation = 10.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle warm studio walnut backdrop layered behind the tuner deck
            AsyncImage(
                model = R.drawable.img_radio_deck_backdrop_1798391401290,
                contentDescription = stringResource(R.string.radio_deck_backdrop_desc),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                alpha = 0.34f,
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(26.dp))
            )

            // Readability scrim gradient
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                DarkBackground.copy(alpha = 0.72f),
                                DarkSurface.copy(alpha = 0.86f),
                                DarkBackground.copy(alpha = 0.96f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top telemetry strip: Live Signal LED + FM frequency readout + sleep countdown
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(DarkBackground.copy(alpha = 0.65f))
                            .border(
                                width = 1.dp,
                                color = ledColor.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(50)
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    ledColor.copy(
                                        alpha = if (playbackStatus == PlaybackStatus.PLAYING ||
                                            playbackStatus == PlaybackStatus.CONNECTING
                                        ) ledPulse else 0.7f
                                    )
                                )
                        )
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (playbackStatus == PlaybackStatus.PLAYING) {
                                SignalMint
                            } else if (playbackStatus == PlaybackStatus.ERROR) {
                                WarmCoral
                            } else {
                                CreamInk
                            }
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (sleepTimerRemainingSeconds != null) {
                            val mins = sleepTimerRemainingSeconds / 60
                            val secs = sleepTimerRemainingSeconds % 60
                            Surface(
                                onClick = onOpenSleepTimer,
                                shape = RoundedCornerShape(50),
                                color = AmberGlow.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, AmberGlow.copy(alpha = 0.45f)),
                                modifier = Modifier.testTag("sleep_timer_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bedtime,
                                        contentDescription = null,
                                        tint = AmberBright,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.sleep_remaining_format, mins, secs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberBright
                                    )
                                }
                            }
                        }

                        if (station != null) {
                            Text(
                                text = "${station.frequencyFormatted} · ${station.bitrate}k",
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberBright.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                // Active Station Identity Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StationAvatarBadge(
                        station = station,
                        sizeDp = 50,
                        isPlaying = playbackStatus == PlaybackStatus.PLAYING
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = station?.name ?: stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                            color = CreamInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("active_station_name")
                        )
                        val subtitle = nowPlayingTitle?.takeIf {
                            it.isNotBlank() && !it.equals(station?.name, ignoreCase = true)
                        } ?: station?.let { "${it.genre} · ${it.countryCode}" }
                            ?: stringResource(R.string.live_broadcast_fallback)
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (!nowPlayingTitle.isNullOrBlank()) AmberBright else CreamInkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("active_station_subtitle")
                        )
                    }

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("deck_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) {
                                Icons.Rounded.Favorite
                            } else {
                                Icons.Rounded.FavoriteBorder
                            },
                            contentDescription = stringResource(R.string.toggle_favorite),
                            tint = if (isFavorite) WarmCoral else CreamInkMuted,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Signature Analog FM Frequency Dial + Live Animated Signal Equalizer
                AnalogDialAndEqualizer(
                    frequencyMHz = station?.frequencyMHz ?: 98.4f,
                    playbackStatus = playbackStatus,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                )

                // Inline stream error notice with one-tap retry
                AnimatedVisibility(visible = playbackStatus == PlaybackStatus.ERROR) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(WarmCoral.copy(alpha = 0.14f))
                            .border(1.dp, WarmCoral.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.error_stream_failed),
                            style = MaterialTheme.typography.bodySmall,
                            color = CreamInk,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = onRetry,
                            modifier = Modifier.testTag("retry_stream_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = AmberBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.retry),
                                color = AmberBright,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                // Tactile Transport Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onOpenSleepTimer,
                        modifier = Modifier.testTag("sleep_timer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bedtime,
                            contentDescription = stringResource(R.string.sleep_timer),
                            tint = if (sleepTimerRemainingSeconds != null) AmberGlow else CreamInkMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    IconButton(
                        onClick = onPrevious,
                        modifier = Modifier.testTag("previous_station_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = stringResource(R.string.previous_station),
                            tint = CreamInk,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    // Hero Tactile Play / Pause Knob
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(64.dp)
                    ) {
                        if (playbackStatus == PlaybackStatus.CONNECTING) {
                            CircularProgressIndicator(
                                color = AmberBright,
                                trackColor = DarkSurfaceElevated,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(64.dp)
                            )
                        }
                        Surface(
                            onClick = onTogglePlayPause,
                            shape = CircleShape,
                            color = AmberGlow,
                            contentColor = OnAmberDark,
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .size(54.dp)
                                .testTag("play_pause_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                val isRunning = playbackStatus == PlaybackStatus.PLAYING ||
                                    playbackStatus == PlaybackStatus.CONNECTING
                                Icon(
                                    imageVector = if (isRunning) {
                                        Icons.Rounded.Pause
                                    } else {
                                        Icons.Rounded.PlayArrow
                                    },
                                    contentDescription = if (isRunning) {
                                        stringResource(R.string.pause)
                                    } else {
                                        stringResource(R.string.play)
                                    },
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onNext,
                        modifier = Modifier.testTag("next_station_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = stringResource(R.string.next_station),
                            tint = CreamInk,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier.testTag("mute_button")
                    ) {
                        Icon(
                            imageVector = if (isMuted) {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            },
                            contentDescription = if (isMuted) {
                                stringResource(R.string.unmute_audio)
                            } else {
                                stringResource(R.string.mute_audio)
                            },
                            tint = if (isMuted) WarmCoral else CreamInkMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalogDialAndEqualizer(
    frequencyMHz: Float,
    playbackStatus: PlaybackStatus,
    modifier: Modifier = Modifier
) {
    val normalizedTarget = ((frequencyMHz - 87.5f) / (108.0f - 87.5f)).coerceIn(0.04f, 0.96f)
    val animatedNeedle by animateFloatAsState(
        targetValue = normalizedTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "fm_needle"
    )

    val waveTransition = rememberInfiniteTransition(label = "eq_wave")
    val phase by waveTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "eq_phase"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(DarkBackground.copy(alpha = 0.72f))
            .border(1.dp, DarkOutline.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Top analog FM scale ruler ticks
            val tickCount = 32
            val topY = 2f
            for (i in 0..tickCount) {
                val x = (w / tickCount) * i
                val isMajor = i % 4 == 0
                val tickHeight = if (isMajor) 12f else 6f
                drawLine(
                    color = CreamInkMuted.copy(alpha = if (isMajor) 0.55f else 0.25f),
                    start = Offset(x, topY),
                    end = Offset(x, topY + tickHeight),
                    strokeWidth = if (isMajor) 2f else 1.2f,
                    cap = StrokeCap.Round
                )
            }

            // Live equalizer bars along the lower half
            val barCount = 22
            val gap = 6f
            val totalGap = gap * (barCount - 1)
            val barWidth = ((w - totalGap) / barCount).coerceAtLeast(3f)
            val maxBarHeight = h * 0.55f
            val baselineY = h - 2f

            for (i in 0 until barCount) {
                val ratio = when (playbackStatus) {
                    PlaybackStatus.PLAYING -> {
                        val s1 = sin(phase + i * 0.65f)
                        val s2 = sin(phase * 1.7f - i * 0.42f)
                        val combined = ((s1 * 0.55f + s2 * 0.45f) + 1f) * 0.5f
                        (0.18f + combined * 0.82f)
                    }
                    PlaybackStatus.CONNECTING -> {
                        val wave = (sin(phase * 1.5f - i * 0.35f) + 1f) * 0.5f
                        0.15f + wave * 0.38f
                    }
                    else -> {
                        0.14f
                    }
                }

                val barHeight = (maxBarHeight * ratio).coerceAtLeast(4f)
                val x = i * (barWidth + gap)
                val barColor = when (playbackStatus) {
                    PlaybackStatus.PLAYING -> {
                        val distFromNeedle = kotlin.math.abs((x / w) - animatedNeedle)
                        if (distFromNeedle < 0.16f) AmberBright else AmberGlow.copy(alpha = 0.62f)
                    }
                    PlaybackStatus.CONNECTING -> SignalMint.copy(alpha = 0.55f)
                    else -> CreamInkMuted.copy(alpha = 0.22f)
                }

                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(x, baselineY - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                )
            }

            // Glowing FM Tuning Needle sweeping across the dial
            val needleX = w * animatedNeedle
            drawLine(
                color = WarmCoral.copy(alpha = 0.3f),
                start = Offset(needleX, 0f),
                end = Offset(needleX, h),
                strokeWidth = 8f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = WarmCoral,
                start = Offset(needleX, 0f),
                end = Offset(needleX, h),
                strokeWidth = 2.6f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun StationAvatarBadge(
    station: RadioStation?,
    sizeDp: Int,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val initials = station?.name
        ?.split(" ")
        ?.filter { it.isNotBlank() }
        ?.take(2)
        ?.joinToString("") { it.first().uppercase() }
        ?.take(2)
        ?: "MR"

    val shape = RoundedCornerShape(14.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(sizeDp.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        AmberGlow.copy(alpha = 0.32f),
                        DarkSurfaceElevated
                    )
                )
            )
            .border(
                width = 1.dp,
                color = if (isPlaying) AmberGlow.copy(alpha = 0.75f) else DarkOutline.copy(alpha = 0.5f),
                shape = shape
            )
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = AmberBright
        )

        if (!station?.faviconUrl.isNullOrBlank()) {
            AsyncImage(
                model = station?.faviconUrl,
                contentDescription = stringResource(R.string.station_logo_desc, station?.name.orEmpty()),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
            )
        }
    }
}
