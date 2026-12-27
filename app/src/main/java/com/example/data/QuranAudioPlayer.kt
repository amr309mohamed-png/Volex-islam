package com.example.data

import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Lifecycle-aware audio recitation streamer backed by Android MediaPlayer.
 */
class QuranAudioPlayer(private val scope: CoroutineScope) {

    private var mediaPlayer: MediaPlayer? = null
    private var preparedUrl: String? = null
    private var progressJob: Job? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun syncTrack(surahNumber: Int, reciterId: String, preservePlayback: Boolean) {
        val url = IslamicContent.reciterById(reciterId).audioUrl(surahNumber)
        val wasPlaying = preservePlayback && _state.value.isPlaying
        if (url == preparedUrl && mediaPlayer != null) {
            _state.update { it.copy(surahNumber = surahNumber, reciterId = reciterId) }
            return
        }
        stopInternal()
        _state.value = AudioPlaybackState(
            surahNumber = surahNumber,
            reciterId = reciterId,
            isLoading = wasPlaying,
            isPlaying = false,
            currentPositionMs = 0,
            durationMs = 0,
            hasError = false,
        )
        if (wasPlaying) {
            prepareAndPlay(surahNumber, reciterId, url)
        }
    }

    fun togglePlayPause(surahNumber: Int, reciterId: String) {
        val url = IslamicContent.reciterById(reciterId).audioUrl(surahNumber)
        val mp = mediaPlayer
        if (mp != null && preparedUrl == url && !_state.value.isLoading && !_state.value.hasError) {
            if (mp.isPlaying) {
                mp.pause()
                progressJob?.cancel()
                _state.update { it.copy(isPlaying = false, currentPositionMs = safePos(mp)) }
            } else {
                mp.start()
                startProgressTicker()
                _state.update { it.copy(isPlaying = true) }
            }
        } else {
            prepareAndPlay(surahNumber, reciterId, url)
        }
    }

    fun seekTo(positionMs: Int) {
        val mp = mediaPlayer ?: return
        if (_state.value.isLoading || _state.value.hasError) return
        runCatching {
            mp.seekTo(positionMs.coerceIn(0, _state.value.durationMs.coerceAtLeast(0)))
            _state.update { it.copy(currentPositionMs = positionMs) }
        }
    }

    private fun prepareAndPlay(surahNumber: Int, reciterId: String, url: String) {
        stopInternal()
        preparedUrl = url
        _state.value = AudioPlaybackState(
            surahNumber = surahNumber,
            reciterId = reciterId,
            isLoading = true,
            isPlaying = false,
            currentPositionMs = 0,
            durationMs = 0,
            hasError = false,
        )
        val mp = MediaPlayer()
        mediaPlayer = mp
        runCatching {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build(),
            )
            mp.setDataSource(url)
            mp.setOnPreparedListener { player ->
                if (preparedUrl != url) return@setOnPreparedListener
                player.start()
                _state.update {
                    it.copy(
                        isLoading = false,
                        isPlaying = true,
                        durationMs = player.duration.coerceAtLeast(0),
                        currentPositionMs = 0,
                        hasError = false,
                    )
                }
                startProgressTicker()
            }
            mp.setOnCompletionListener {
                progressJob?.cancel()
                _state.update { it.copy(isPlaying = false, currentPositionMs = 0) }
            }
            mp.setOnErrorListener { _, _, _ ->
                if (preparedUrl == url) {
                    progressJob?.cancel()
                    _state.update { it.copy(isLoading = false, isPlaying = false, hasError = true) }
                }
                true
            }
            mp.prepareAsync()
        }.onFailure {
            stopInternal()
            _state.update { it.copy(isLoading = false, isPlaying = false, hasError = true) }
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null && _state.value.isPlaying) {
                    _state.update {
                        it.copy(
                            currentPositionMs = safePos(mp),
                            durationMs = safeDur(mp).coerceAtLeast(it.durationMs),
                        )
                    }
                }
                delay(500L)
            }
        }
    }

    private fun safePos(mp: MediaPlayer): Int = runCatching { mp.currentPosition }.getOrDefault(0)
    private fun safeDur(mp: MediaPlayer): Int = runCatching { mp.duration }.getOrDefault(0)

    private fun stopInternal() {
        progressJob?.cancel()
        progressJob = null
        preparedUrl = null
        mediaPlayer?.let { mp ->
            runCatching {
                if (mp.isPlaying) mp.stop()
                mp.reset()
                mp.release()
            }
        }
        mediaPlayer = null
    }

    fun release() {
        stopInternal()
    }
}
