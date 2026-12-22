package com.example.data

import android.media.AudioAttributes
import android.media.MediaPlayer
import java.io.File

/**
 * Lifecycle-aware looping audio player for Background Music Mode (supports both MP3 and MP4 audio tracks).
 */
class BackgroundMusicPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private var loadedPath: String? = null
    private var isPrepared: Boolean = false
    private var isForeground: Boolean = false
    private var currentConfig: MusicConfig = MusicConfig()

    fun update(config: MusicConfig, foreground: Boolean) {
        val oldPath = loadedPath
        currentConfig = config
        isForeground = foreground

        val fileReady = config.enabled &&
            !config.path.isNullOrBlank() &&
            File(config.path).exists()

        if (!fileReady) {
            release()
            return
        }

        if (config.path != oldPath) {
            loadAndMaybePlay(config.path!!, config.volume)
        } else {
            runCatching { mediaPlayer?.setVolume(config.volume, config.volume) }
            if (isPrepared) {
                if (isForeground) {
                    runCatching { if (mediaPlayer?.isPlaying == false) mediaPlayer?.start() }
                } else {
                    runCatching { if (mediaPlayer?.isPlaying == true) mediaPlayer?.pause() }
                }
            }
        }
    }

    private fun loadAndMaybePlay(path: String, volume: Float) {
        release()
        loadedPath = path
        isPrepared = false
        runCatching {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                setDataSource(path)
                isLooping = true
                setVolume(volume, volume)
                setOnPreparedListener { mp ->
                    isPrepared = true
                    if (isForeground && currentConfig.enabled) {
                        runCatching { mp.start() }
                    }
                }
                setOnErrorListener { _, _, _ ->
                    isPrepared = false
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        }.onFailure {
            loadedPath = null
            isPrepared = false
        }
    }

    fun pause() {
        isForeground = false
        runCatching {
            if (isPrepared && mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        }
    }

    fun release() {
        isPrepared = false
        loadedPath = null
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }
}
