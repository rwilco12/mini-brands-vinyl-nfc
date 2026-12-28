package com.minivinylswap.app.data

import android.content.Context
import android.content.SharedPreferences
import java.util.Locale

/**
 * Local offline persistence for favorited songs and recently scanned/written songs.
 * Stores track hex codes in [SharedPreferences] so kid-selected favorites and recents
 * survive app restarts without requiring an account or network connection.
 */
class TrackPreferencesRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadFavoriteHexCodes(): Set<String> {
        val stored = prefs.getStringSet(KEY_FAVORITES, emptySet()).orEmpty()
        return stored
            .map { it.trim().uppercase(Locale.US) }
            .filter { TrackCatalog.findByHexCode(it) != null }
            .toSet()
    }

    fun toggleFavorite(hexCode: String): Set<String> {
        val normalized = hexCode.trim().uppercase(Locale.US)
        val current = loadFavoriteHexCodes().toMutableSet()
        if (!current.add(normalized)) {
            current.remove(normalized)
        }
        prefs.edit().putStringSet(KEY_FAVORITES, HashSet(current)).apply()
        return current
    }

    fun loadRecentHexCodes(): List<String> {
        val raw = prefs.getString(KEY_RECENTS, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split(",")
            .map { it.trim().uppercase(Locale.US) }
            .filter { it.isNotEmpty() && TrackCatalog.findByHexCode(it) != null }
            .distinct()
            .take(MAX_RECENTS)
    }

    fun recordRecent(hexCode: String): List<String> {
        val normalized = hexCode.trim().uppercase(Locale.US)
        if (TrackCatalog.findByHexCode(normalized) == null) {
            return loadRecentHexCodes()
        }
        val updated = buildList {
            add(normalized)
            loadRecentHexCodes().forEach { existing ->
                if (existing != normalized && size < MAX_RECENTS) {
                    add(existing)
                }
            }
        }
        prefs.edit().putString(KEY_RECENTS, updated.joinToString(",")).apply()
        return updated
    }

    companion object {
        private const val PREFS_NAME = "vinyl_track_preferences"
        private const val KEY_FAVORITES = "favorite_hex_codes"
        private const val KEY_RECENTS = "recent_hex_codes"
        const val MAX_RECENTS = 6
    }
}
