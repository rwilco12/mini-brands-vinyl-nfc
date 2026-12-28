package com.minivinylswap.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.minivinylswap.app.data.Rarity
import com.minivinylswap.app.data.TrackCatalog
import com.minivinylswap.app.data.TrackPreferencesRepository
import com.minivinylswap.app.data.TrackSortOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TrackPreferencesTest {

    @Test
    fun toggleFavoritePersistsAndRemovesCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = TrackPreferencesRepository(context)

        assertTrue(repo.loadFavoriteHexCodes().isEmpty())

        val added = repo.toggleFavorite("24")
        assertTrue("24" in added)

        val reloaded = TrackPreferencesRepository(context).loadFavoriteHexCodes()
        assertEquals(setOf("24"), reloaded)

        val removed = repo.toggleFavorite("24")
        assertFalse("24" in removed)
        assertTrue(TrackPreferencesRepository(context).loadFavoriteHexCodes().isEmpty())
    }

    @Test
    fun recordRecentOrdersMostRecentFirstDeduplicatesAndCaps() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = TrackPreferencesRepository(context)

        listOf("01", "02", "03", "04", "05", "06", "07").forEach { repo.recordRecent(it) }
        val capped = repo.loadRecentHexCodes()
        assertEquals(listOf("07", "06", "05", "04", "03", "02"), capped)

        // Recording an existing track moves it to the front without duplicating
        val promoted = repo.recordRecent("03")
        assertEquals(listOf("03", "07", "06", "05", "04", "02"), promoted)

        // Unknown hex codes are ignored
        val unchanged = repo.recordRecent("FF")
        assertEquals(promoted, unchanged)
    }

    @Test
    fun filterCombinesFavoritesRarityAndSearchQuery() {
        val favorites = setOf("24", "0C", "19") // APT. (Exclusive), ABC (Rare), A Little Too Much (Common)

        val favOnly = TrackCatalog.filter(
            query = "",
            sortOrder = TrackSortOrder.BY_SONG,
            rarityFilter = null,
            favoritesOnly = true,
            favoriteHexCodes = favorites,
        )
        assertEquals(listOf("19", "0C", "24"), favOnly.map { it.hexCode })

        val favRare = TrackCatalog.filter(
            query = "",
            sortOrder = TrackSortOrder.BY_SONG,
            rarityFilter = Rarity.RARE,
            favoritesOnly = true,
            favoriteHexCodes = favorites,
        )
        assertEquals(listOf("0C"), favRare.map { it.hexCode })

        val favSearch = TrackCatalog.filter(
            query = "Bruno",
            sortOrder = TrackSortOrder.BY_SONG,
            rarityFilter = null,
            favoritesOnly = true,
            favoriteHexCodes = favorites,
        )
        assertEquals(listOf("24"), favSearch.map { it.hexCode })
    }
}
