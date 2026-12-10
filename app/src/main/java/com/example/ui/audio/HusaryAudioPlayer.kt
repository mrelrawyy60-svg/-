package com.example.ui.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.domain.QuranSurah
import java.util.Locale

@Stable
class HusaryAudioPlayer(
    private val context: Context,
    private val onStatusMessage: (String) -> Unit
) {
    private var mediaPlayer: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady: Boolean = false
    private var playbackGeneration: Int = 0
    private var activeSurah: QuranSurah? = null

    var isLoading by mutableStateOf(false)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var currentSurahId by mutableStateOf<String?>(null)
        private set
    var currentAyahIndex by mutableIntStateOf(-1)
        private set
    var repeatTarget by mutableIntStateOf(3)
        private set
    var currentRepeat by mutableIntStateOf(1)
        private set
    var playFullSurahMode by mutableStateOf(false)
        private set
    var usingFallbackVoice by mutableStateOf(false)
        private set

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = tts?.setLanguage(Locale.forLanguageTag("ar"))
                ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
            }
        }
    }

    fun updateRepeatTarget(count: Int) {
        repeatTarget = count.coerceIn(1, 5)
    }

    fun playAyah(surah: QuranSurah, ayahIndex: Int) {
        if (ayahIndex !in surah.ayahs.indices) return
        activeSurah = surah
        playFullSurahMode = false
        currentSurahId = surah.id
        currentAyahIndex = ayahIndex
        currentRepeat = 1
        usingFallbackVoice = false
        startStreaming(surah, ayahIndex, useBackupCdn = false)
    }

    fun playFullSurah(surah: QuranSurah, startAyahIndex: Int = 0) {
        if (surah.ayahs.isEmpty()) return
        val safeStart = startAyahIndex.coerceIn(0, surah.ayahs.lastIndex)
        activeSurah = surah
        playFullSurahMode = true
        currentSurahId = surah.id
        currentAyahIndex = safeStart
        currentRepeat = 1
        usingFallbackVoice = false
        startStreaming(surah, safeStart, useBackupCdn = false)
    }

    fun toggleAyah(surah: QuranSurah, ayahIndex: Int) {
        if ((isPlaying || isLoading) && !playFullSurahMode &&
            currentSurahId == surah.id && currentAyahIndex == ayahIndex
        ) {
            stop()
        } else {
            playAyah(surah, ayahIndex)
        }
    }

    fun toggleFullSurah(surah: QuranSurah) {
        if ((isPlaying || isLoading) && playFullSurahMode && currentSurahId == surah.id) {
            stop()
        } else {
            playFullSurah(surah, startAyahIndex = 0)
        }
    }

    fun stop() {
        playbackGeneration++
        releaseMediaPlayerOnly()
        tts?.stop()
        isLoading = false
        isPlaying = false
        playFullSurahMode = false
        currentAyahIndex = -1
        currentRepeat = 1
    }

    fun release() {
        stop()
        tts?.shutdown()
        tts = null
    }

    private fun startStreaming(surah: QuranSurah, ayahIndex: Int, useBackupCdn: Boolean) {
        playbackGeneration++
        val gen = playbackGeneration
        releaseMediaPlayerOnly()
        tts?.stop()

        isLoading = true
        isPlaying = false
        val url = if (useBackupCdn) {
            surah.getHusaryBackupUrl(ayahIndex)
        } else {
            surah.getHusaryMuallimUrl(ayahIndex)
        }

        val player = MediaPlayer()
        mediaPlayer = player
        try {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            player.setDataSource(url)
            player.setOnPreparedListener { mp ->
                if (gen != playbackGeneration) {
                    runCatching { mp.release() }
                    return@setOnPreparedListener
                }
                isLoading = false
                isPlaying = true
                usingFallbackVoice = false
                mp.start()
            }
            player.setOnCompletionListener {
                if (gen != playbackGeneration) return@setOnCompletionListener
                handleAyahFinished(surah, ayahIndex)
            }
            player.setOnErrorListener { _, _, _ ->
                if (gen != playbackGeneration) return@setOnErrorListener true
                if (!useBackupCdn) {
                    startStreaming(surah, ayahIndex, useBackupCdn = true)
                } else {
                    playOfflineTtsFallback(surah, ayahIndex)
                }
                true
            }
            player.prepareAsync()
        } catch (_: Exception) {
            if (!useBackupCdn) {
                startStreaming(surah, ayahIndex, useBackupCdn = true)
            } else {
                playOfflineTtsFallback(surah, ayahIndex)
            }
        }
    }

    private fun handleAyahFinished(surah: QuranSurah, ayahIndex: Int) {
        if (currentRepeat < repeatTarget) {
            currentRepeat++
            startStreaming(surah, ayahIndex, useBackupCdn = false)
            return
        }
        if (playFullSurahMode && ayahIndex + 1 < surah.ayahs.size) {
            val nextIndex = ayahIndex + 1
            currentAyahIndex = nextIndex
            currentRepeat = 1
            startStreaming(surah, nextIndex, useBackupCdn = false)
            return
        }
        stop()
    }

    private fun playOfflineTtsFallback(surah: QuranSurah, ayahIndex: Int) {
        releaseMediaPlayerOnly()
        isLoading = false
        usingFallbackVoice = true
        if (ttsReady) {
            val text = if (playFullSurahMode) {
                surah.ayahs.drop(ayahIndex).joinToString(" ")
            } else {
                surah.ayahs[ayahIndex]
            }
            isPlaying = false
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "husary_fallback")
            onStatusMessage("تعذّر الاتصال بصوت الشيخ الحصري حالياً؛ تم تشغيل القراءة الصوتية المحلية.")
        } else {
            stop()
            onStatusMessage("للاستماع بصوت الشيخ الحصري (المعلم) يرجى التأكد من اتصال الإنترنت.")
        }
    }

    private fun releaseMediaPlayerOnly() {
        val current = mediaPlayer
        mediaPlayer = null
        if (current != null) {
            runCatching {
                if (current.isPlaying) {
                    current.stop()
                }
            }
            runCatching { current.reset() }
            runCatching { current.release() }
        }
    }
}

@Composable
fun rememberHusaryAudioPlayer(
    context: Context,
    onStatusMessage: (String) -> Unit
): HusaryAudioPlayer {
    val player = remember(context) {
        HusaryAudioPlayer(context = context, onStatusMessage = onStatusMessage)
    }
    DisposableEffect(player) {
        onDispose {
            player.release()
        }
    }
    return player
}
