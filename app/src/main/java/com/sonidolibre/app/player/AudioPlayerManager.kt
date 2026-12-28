package com.sonidolibre.app.player

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.sonidolibre.app.model.LocalTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlaybackState(
    val currentTrack: LocalTrack? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L
)

class AudioPlayerManager(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    fun playTrack(track: LocalTrack) {
        if (_state.value.currentTrack?.id == track.id && mediaPlayer != null) {
            togglePlayPause()
            return
        }

        releasePlayerOnly()

        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setDataSource(context, track.contentUri)
            setOnPreparedListener { mp ->
                mp.start()
                _state.value = PlaybackState(
                    currentTrack = track,
                    isPlaying = true,
                    positionMs = 0L,
                    durationMs = mp.duration.toLong().coerceAtLeast(1L)
                )
                startProgressUpdates()
            }
            setOnCompletionListener {
                _state.value = _state.value.copy(isPlaying = false, positionMs = 0L)
                stopProgressUpdates()
            }
            prepareAsync()
        }
        mediaPlayer = player
    }

    fun togglePlayPause() {
        val player = mediaPlayer ?: return
        if (player.isPlaying) {
            player.pause()
            _state.value = _state.value.copy(isPlaying = false)
            stopProgressUpdates()
        } else {
            player.start()
            _state.value = _state.value.copy(isPlaying = true)
            startProgressUpdates()
        }
    }

    fun seekTo(positionMs: Long) {
        val player = mediaPlayer ?: return
        val clamped = positionMs.coerceIn(0L, _state.value.durationMs)
        player.seekTo(clamped.toInt())
        _state.value = _state.value.copy(positionMs = clamped)
    }

    private fun startProgressUpdates() {
        stopProgressUpdates()
        progressJob = scope.launch(Dispatchers.Main) {
            while (isActive) {
                val player = mediaPlayer
                if (player != null && player.isPlaying) {
                    _state.value = _state.value.copy(
                        positionMs = player.currentPosition.toLong()
                    )
                }
                delay(500L)
            }
        }
    }

    private fun stopProgressUpdates() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun releasePlayerOnly() {
        stopProgressUpdates()
        mediaPlayer?.run {
            try {
                if (isPlaying) stop()
            } catch (_: IllegalStateException) {
            }
            release()
        }
        mediaPlayer = null
    }

    fun release() {
        releasePlayerOnly()
        _state.value = PlaybackState()
    }
}
