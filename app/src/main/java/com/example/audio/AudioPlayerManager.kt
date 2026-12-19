package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val surahNumber: Int = 0,
    val surahName: String = "",
    val surahArabicName: String = "",
    val reciterId: String = "ar.alafasy",
    val reciterName: String = "Mishary Alafasy",
    val isOfflineFile: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val playbackSpeed: Float = 1.0f,
    val errorMessage: String? = null
) {
    val hasActiveTrack: Boolean get() = surahNumber > 0
}

class AudioPlayerManager(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var isPrepared: Boolean = false
    private var isInErrorState: Boolean = false
    private var progressJob: Job? = null
    private var activeLoadJob: Job? = null
    private val playToken = AtomicLong(0L)

    private val httpClient = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .build()

    private val _playbackState = MutableStateFlow(AudioPlaybackState())
    val playbackState: StateFlow<AudioPlaybackState> = _playbackState.asStateFlow()

    val recitationsDir: File
        get() = File(context.filesDir, "recitations").apply {
            if (!exists()) mkdirs()
        }

    private val streamCacheDir: File
        get() = File(context.cacheDir, "audio_cache").apply {
            if (!exists()) mkdirs()
        }

    fun getAudioCandidateUrls(reciterId: String, surahNumber: Int): List<String> {
        val padded = String.format(Locale.US, "%03d", surahNumber)
        val mirrorUrl = when (reciterId) {
            "ar.alafasy" -> "https://server8.mp3quran.net/afs/$padded.mp3"
            "ar.husary" -> "https://server13.mp3quran.net/husr/$padded.mp3"
            "ar.abdurrahmaansudais" -> "https://server11.mp3quran.net/sds/$padded.mp3"
            "ar.minshawi" -> "https://server10.mp3quran.net/minsh/$padded.mp3"
            else -> "https://server8.mp3quran.net/afs/$padded.mp3"
        }
        return listOf(
            "https://cdn.islamic.network/quran/audio-surah/128/$reciterId/$surahNumber.mp3",
            mirrorUrl
        )
    }

    fun getLocalFile(reciterId: String, surahNumber: Int): File =
        File(recitationsDir, "${reciterId}_$surahNumber.mp3")

    private fun getCachedFile(reciterId: String, surahNumber: Int): File =
        File(streamCacheDir, "${reciterId}_$surahNumber.mp3")

    fun playOrToggle(
        surahNumber: Int,
        surahName: String,
        surahArabicName: String,
        reciterId: String,
        reciterName: String
    ) {
        val current = _playbackState.value
        if (
            current.surahNumber == surahNumber &&
            current.reciterId == reciterId &&
            mediaPlayer != null &&
            isPrepared &&
            !isInErrorState
        ) {
            togglePlayPause()
            return
        }

        val token = playToken.incrementAndGet()
        activeLoadJob?.cancel()
        releasePlayer()

        val offlineFile = getLocalFile(reciterId, surahNumber)
        val cachedFile = getCachedFile(reciterId, surahNumber)
        val useOffline = isValidAudioFile(offlineFile)
        val existingPlayable = when {
            useOffline -> offlineFile
            isValidAudioFile(cachedFile) -> cachedFile
            else -> null
        }

        _playbackState.update {
            it.copy(
                isPlaying = false,
                isBuffering = true,
                surahNumber = surahNumber,
                surahName = surahName,
                surahArabicName = surahArabicName,
                reciterId = reciterId,
                reciterName = reciterName,
                isOfflineFile = useOffline,
                positionMs = 0,
                durationMs = 0,
                errorMessage = null
            )
        }

        if (existingPlayable != null) {
            startLocalFilePlayback(
                file = existingPlayable,
                isOfflineSaved = useOffline,
                token = token
            )
            return
        }

        // Fetch via OkHttp into local cache before handing to MediaPlayer so TLS/HTTP2/redirects
        // and missing MediaPlayer headers never trigger error (1, -2147483648).
        activeLoadJob = scope.launch {
            val fetchResult = downloadWithFallback(
                reciterId = reciterId,
                surahNumber = surahNumber,
                targetFile = cachedFile,
                onProgress = {}
            )
            if (token != playToken.get()) return@launch

            fetchResult.fold(
                onSuccess = { downloadedFile ->
                    startLocalFilePlayback(
                        file = downloadedFile,
                        isOfflineSaved = false,
                        token = token
                    )
                },
                onFailure = {
                    _playbackState.update { state ->
                        state.copy(
                            isBuffering = false,
                            isPlaying = false,
                            errorMessage = "Audio unavailable. Check connection and try again."
                        )
                    }
                }
            )
        }
    }

    private fun startLocalFilePlayback(
        file: File,
        isOfflineSaved: Boolean,
        token: Long
    ) {
        if (token != playToken.get()) return
        releasePlayer()

        try {
            val mp = MediaPlayer()
            mediaPlayer = mp
            isPrepared = false
            isInErrorState = false

            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            mp.setDataSource(file.absolutePath)

            mp.setOnPreparedListener { player ->
                if (token != playToken.get() || player !== mediaPlayer) return@setOnPreparedListener
                isPrepared = true
                isInErrorState = false
                try {
                    player.start()
                    val speed = _playbackState.value.playbackSpeed
                    if (speed != 1.0f) {
                        applySpeedInternal(player, speed)
                    }
                    _playbackState.update { state ->
                        state.copy(
                            isBuffering = false,
                            isPlaying = true,
                            durationMs = player.duration.coerceAtLeast(0),
                            errorMessage = null
                        )
                    }
                    startProgressUpdates()
                } catch (_: IllegalStateException) {
                    handlePlaybackFailure(file, isOfflineSaved, token)
                }
            }

            mp.setOnCompletionListener { player ->
                if (token != playToken.get() || player !== mediaPlayer) return@setOnCompletionListener
                progressJob?.cancel()
                _playbackState.update { state ->
                    state.copy(isPlaying = false, positionMs = state.durationMs)
                }
            }

            mp.setOnErrorListener { player, _, _ ->
                if (token != playToken.get() || player !== mediaPlayer) return@setOnErrorListener true
                isInErrorState = true
                isPrepared = false
                handlePlaybackFailure(file, isOfflineSaved, token)
                true
            }

            mp.prepareAsync()
        } catch (_: Exception) {
            handlePlaybackFailure(file, isOfflineSaved, token)
        }
    }

    private fun handlePlaybackFailure(
        file: File,
        isOfflineSaved: Boolean,
        token: Long
    ) {
        if (token != playToken.get()) return
        if (!isOfflineSaved && file.exists()) {
            file.delete()
        }
        releasePlayer()
        _playbackState.update { state ->
            state.copy(
                isBuffering = false,
                isPlaying = false,
                errorMessage = if (isOfflineSaved) {
                    "Offline file couldn't play. Try deleting and re-downloading."
                } else {
                    "Couldn't play recitation. Please try again."
                }
            )
        }
    }

    fun togglePlayPause() {
        val state = _playbackState.value
        val mp = mediaPlayer
        if (mp == null || !isPrepared || isInErrorState) {
            if (state.hasActiveTrack && !state.isBuffering) {
                playOrToggle(
                    surahNumber = state.surahNumber,
                    surahName = state.surahName,
                    surahArabicName = state.surahArabicName,
                    reciterId = state.reciterId,
                    reciterName = state.reciterName
                )
            }
            return
        }
        try {
            if (mp.isPlaying) {
                mp.pause()
                progressJob?.cancel()
                _playbackState.update { it.copy(isPlaying = false) }
            } else {
                mp.start()
                _playbackState.update { it.copy(isPlaying = true, errorMessage = null) }
                startProgressUpdates()
            }
        } catch (_: IllegalStateException) {
            isInErrorState = true
            isPrepared = false
            _playbackState.update { it.copy(isPlaying = false) }
        }
    }

    fun seekTo(positionMs: Int) {
        val mp = mediaPlayer ?: return
        if (!isPrepared || isInErrorState) return
        try {
            val safe = positionMs.coerceIn(0, _playbackState.value.durationMs.coerceAtLeast(0))
            mp.seekTo(safe)
            _playbackState.update { it.copy(positionMs = safe) }
        } catch (_: IllegalStateException) {
        }
    }

    fun setSpeed(speed: Float) {
        _playbackState.update { it.copy(playbackSpeed = speed) }
        val mp = mediaPlayer ?: return
        if (isPrepared && !isInErrorState) {
            applySpeedInternal(mp, speed)
        }
    }

    fun stopAndClear() {
        playToken.incrementAndGet()
        activeLoadJob?.cancel()
        releasePlayer()
        _playbackState.value = AudioPlaybackState(
            reciterId = _playbackState.value.reciterId,
            reciterName = _playbackState.value.reciterName
        )
    }

    fun clearError() {
        _playbackState.update { it.copy(errorMessage = null) }
    }

    private fun applySpeedInternal(mp: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && isPrepared && !isInErrorState) {
            try {
                val wasPlaying = mp.isPlaying
                val params = PlaybackParams().setSpeed(speed)
                mp.playbackParams = params
                if (!wasPlaying && mp.isPlaying) {
                    mp.pause()
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun startProgressUpdates() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                val mp = mediaPlayer
                if (mp != null && isPrepared && !isInErrorState && _playbackState.value.isPlaying) {
                    try {
                        val pos = mp.currentPosition.coerceAtLeast(0)
                        val dur = mp.duration.coerceAtLeast(_playbackState.value.durationMs)
                        _playbackState.update { it.copy(positionMs = pos, durationMs = dur) }
                    } catch (_: IllegalStateException) {
                    }
                }
                delay(400)
            }
        }
    }

    private fun releasePlayer() {
        progressJob?.cancel()
        progressJob = null
        val mp = mediaPlayer
        val wasPrepared = isPrepared
        val hadError = isInErrorState
        mediaPlayer = null
        isPrepared = false
        isInErrorState = false

        if (mp != null) {
            try {
                mp.setOnPreparedListener(null)
                mp.setOnCompletionListener(null)
                mp.setOnErrorListener(null)
                if (wasPrepared && !hadError) {
                    mp.stop()
                }
            } catch (_: IllegalStateException) {
            }
            try {
                mp.reset()
            } catch (_: IllegalStateException) {
            }
            try {
                mp.release()
            } catch (_: Exception) {
            }
        }
    }

    suspend fun downloadRecitation(
        reciterId: String,
        surahNumber: Int,
        onProgress: (Int) -> Unit
    ): Result<File> {
        val targetFile = getLocalFile(reciterId, surahNumber)
        return downloadWithFallback(reciterId, surahNumber, targetFile, onProgress)
    }

    private suspend fun downloadWithFallback(
        reciterId: String,
        surahNumber: Int,
        targetFile: File,
        onProgress: (Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val candidates = getAudioCandidateUrls(reciterId, surahNumber)
        var lastError: Exception = Exception("Unable to download recitation")

        for (url in candidates) {
            val tempFile = File(targetFile.parentFile ?: recitationsDir, "${targetFile.name}.tmp")
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android) Sakeena/1.0")
                    .header("Accept", "audio/mpeg, audio/*;q=0.9, */*;q=0.5")
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw Exception("HTTP ${response.code}")
                    }
                    val contentType = response.header("Content-Type").orEmpty().lowercase(Locale.US)
                    if (contentType.contains("text/html") || contentType.contains("application/json")) {
                        throw Exception("Unexpected content type: $contentType")
                    }
                    val body = response.body ?: throw Exception("Empty response body")
                    val totalLength = body.contentLength()
                    var downloaded = 0L
                    var lastReported = -1
                    body.byteStream().use { input ->
                        FileOutputStream(tempFile).use { output ->
                            val buffer = ByteArray(16 * 1024)
                            var bytesRead: Int
                            while (input.read(buffer).also { bytesRead = it } != -1) {
                                output.write(buffer, 0, bytesRead)
                                downloaded += bytesRead
                                if (totalLength > 0) {
                                    val pct = ((downloaded * 100L) / totalLength).toInt().coerceIn(0, 100)
                                    if (pct != lastReported && (pct % 5 == 0 || pct == 100)) {
                                        lastReported = pct
                                        onProgress(pct)
                                    }
                                }
                            }
                            output.flush()
                        }
                    }
                }

                if (!isValidAudioFile(tempFile)) {
                    throw Exception("Downloaded file is not valid audio")
                }

                if (targetFile.exists()) targetFile.delete()
                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }
                return@withContext Result.success(targetFile)
            } catch (e: Exception) {
                lastError = e
                if (tempFile.exists()) tempFile.delete()
            }
        }
        Result.failure(lastError)
    }

    private fun isValidAudioFile(file: File): Boolean {
        if (!file.exists() || file.length() < 4_000L) return false
        return try {
            val head = ByteArray(16)
            file.inputStream().use { it.read(head) }
            val prefix = String(head, Charsets.US_ASCII).trimStart().lowercase(Locale.US)
            !(prefix.startsWith("<") || prefix.startsWith("{"))
        } catch (_: Exception) {
            false
        }
    }

    fun deleteLocalRecitation(reciterId: String, surahNumber: Int): Boolean {
        val file = getLocalFile(reciterId, surahNumber)
        return if (file.exists()) file.delete() else true
    }

    fun totalOfflineStorageBytes(): Long {
        return recitationsDir.listFiles()
            ?.filter { it.isFile && it.extension == "mp3" }
            ?.sumOf { it.length() } ?: 0L
    }
}
