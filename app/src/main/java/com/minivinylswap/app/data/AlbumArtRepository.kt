package com.minivinylswap.app.data

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.DrawableRes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

sealed interface ArtworkSource {
    data class LocalDrawable(@DrawableRes val resId: Int) : ArtworkSource
    data class RemoteUrl(
        val url: String,
        val cacheKey: String,
    ) : ArtworkSource
}

/**
 * Resolves and caches album cover artwork for Mini Brands Vinyl tracks:
 * 1. Optional local `res/drawable/art_XX` overrides take immediate priority.
 * 2. Previously resolved iTunes URLs are persisted in [SharedPreferences] keyed by
 *    `"${track.hexCode}:${track.effectiveSearchQuery}"` so updated track definitions
 *    automatically invalidate stale covers.
 * 3. Missing entries are fetched lazily via a throttled single-worker queue against
 *    the keyless iTunes Search API with UTF-8 encoding and an ASCII-stripped fallback.
 * 4. If Coil's disk cache is cleared or a cached URL fails to load, the repository
 *    supports automatic re-fetching once online.
 */
class AlbumArtRepository(
    context: Context,
    private val httpClient: OkHttpClient = defaultHttpClient(),
) {
    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val requestQueue = Channel<VinylTrack>(capacity = Channel.UNLIMITED)
    private val inFlightKeys = ConcurrentHashMap.newKeySet<String>()
    private val lastFailedAtMs = ConcurrentHashMap<String, Long>()
    private val retriedOnImageError = ConcurrentHashMap.newKeySet<String>()

    private val _artworkByHex = MutableStateFlow<Map<String, ArtworkSource>>(emptyMap())
    val artworkByHex: StateFlow<Map<String, ArtworkSource>> = _artworkByHex.asStateFlow()

    init {
        preloadLocalOverridesAndCache()
        startThrottledWorker()
    }

    @SuppressLint("DiscouragedApi")
    private fun preloadLocalOverridesAndCache() {
        val validCacheKeys = TrackCatalog.tracks.mapTo(mutableSetOf()) { it.artworkCacheKey }

        // Remove stale entries from earlier catalog versions (e.g., bare hex keys or old titles).
        val staleKeys = prefs.all.keys.filter { it !in validCacheKeys }
        if (staleKeys.isNotEmpty()) {
            prefs.edit().apply {
                staleKeys.forEach { remove(it) }
            }.apply()
        }

        val initial = mutableMapOf<String, ArtworkSource>()
        for (track in TrackCatalog.tracks) {
            val hexKey = track.hexCode.uppercase(Locale.US)
            val localResId = appContext.resources.getIdentifier(
                track.localDrawableName,
                "drawable",
                appContext.packageName,
            )
            if (localResId != 0) {
                initial[hexKey] = ArtworkSource.LocalDrawable(localResId)
            } else {
                val cachedUrl = prefs.getString(track.artworkCacheKey, null)
                if (!cachedUrl.isNullOrBlank()) {
                    initial[hexKey] = ArtworkSource.RemoteUrl(
                        url = cachedUrl,
                        cacheKey = track.artworkCacheKey,
                    )
                }
            }
        }
        _artworkByHex.value = initial
    }

    /**
     * Enqueues a lazy background lookup for [track] if it does not already have
     * a local override or persisted URL. Failed lookups (e.g., while offline) can
     * automatically retry after a brief cooldown when the track is viewed again.
     */
    fun requestArtwork(track: VinylTrack) {
        val hexKey = track.hexCode.uppercase(Locale.US)
        if (_artworkByHex.value.containsKey(hexKey)) return

        val cacheKey = track.artworkCacheKey
        val now = System.currentTimeMillis()
        val lastFailure = lastFailedAtMs[cacheKey]
        if (lastFailure != null && now - lastFailure < RETRY_COOLDOWN_MS) return

        if (inFlightKeys.add(cacheKey)) {
            requestQueue.trySend(track)
        }
    }

    /**
     * Called if Coil fails to load a cached URL (e.g., cache cleared + stale URL).
     * Invalidates the persisted URL and triggers one fresh lookup for this session.
     */
    fun onArtworkLoadError(track: VinylTrack) {
        val hexKey = track.hexCode.uppercase(Locale.US)
        val current = _artworkByHex.value[hexKey]
        if (current !is ArtworkSource.RemoteUrl) return

        val cacheKey = track.artworkCacheKey
        if (!retriedOnImageError.add(cacheKey)) return

        prefs.edit().remove(cacheKey).apply()
        _artworkByHex.update { map -> map - hexKey }
        lastFailedAtMs.remove(cacheKey)

        if (inFlightKeys.add(cacheKey)) {
            requestQueue.trySend(track)
        }
    }

    private fun startThrottledWorker() {
        scope.launch {
            for (track in requestQueue) {
                val hexKey = track.hexCode.uppercase(Locale.US)
                val cacheKey = track.artworkCacheKey
                try {
                    if (_artworkByHex.value.containsKey(hexKey)) continue

                    val resolvedUrl = fetchArtworkUrl(track)
                    if (!resolvedUrl.isNullOrBlank()) {
                        lastFailedAtMs.remove(cacheKey)
                        prefs.edit().putString(cacheKey, resolvedUrl).apply()
                        _artworkByHex.update { current ->
                            current + (
                                hexKey to ArtworkSource.RemoteUrl(
                                    url = resolvedUrl,
                                    cacheKey = cacheKey,
                                )
                            )
                        }
                    } else {
                        lastFailedAtMs[cacheKey] = System.currentTimeMillis()
                    }
                } finally {
                    inFlightKeys.remove(cacheKey)
                }

                // Throttle iTunes Search API calls to avoid HTTP 429 rate limits.
                delay(THROTTLE_DELAY_MS)
            }
        }
    }

    private fun fetchArtworkUrl(track: VinylTrack): String? {
        val primaryQuery = track.effectiveSearchQuery
        val primaryResult = queryItunes(primaryQuery)
        if (primaryResult != null) return primaryResult

        // Fallback: stripped ASCII query (songName + artist with diacritics & punctuation removed).
        val asciiFallback = TrackCatalog.stripAscii("${track.songName} ${track.artist}")
        if (asciiFallback.isNotEmpty() && !asciiFallback.equals(primaryQuery, ignoreCase = true)) {
            return queryItunes(asciiFallback)
        }
        return null
    }

    private fun queryItunes(term: String): String? {
        val url = buildItunesSearchUrl(term)
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .build()

        return try {
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val body = response.body?.string() ?: return null
                parseArtworkUrlFromItunesJson(body)
            }
        } catch (_: IOException) {
            null
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private const val PREFS_NAME = "vinyl_album_art_cache"
        private const val ITUNES_SEARCH_URL = "https://itunes.apple.com/search"
        private const val THROTTLE_DELAY_MS = 220L
        private const val RETRY_COOLDOWN_MS = 10_000L

        internal fun buildItunesSearchUrl(term: String): String {
            val encodedTerm = URLEncoder.encode(term.trim(), StandardCharsets.UTF_8.name())
            return "$ITUNES_SEARCH_URL?term=$encodedTerm&entity=song&limit=1"
        }

        internal fun parseArtworkUrlFromItunesJson(jsonString: String): String? {
            return try {
                val root = JSONObject(jsonString)
                val results = root.optJSONArray("results") ?: return null
                if (results.length() == 0) return null
                val first = results.optJSONObject(0) ?: return null
                val rawUrl = first.optString("artworkUrl100").takeIf { it.isNotBlank() }
                    ?: return null
                upgradeArtworkResolution(rawUrl)
            } catch (_: Exception) {
                null
            }
        }

        internal fun upgradeArtworkResolution(rawUrl: String): String {
            return rawUrl
                .replace("100x100bb", "300x300bb")
                .replace("100x100", "300x300")
        }

        private fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()
    }
}
