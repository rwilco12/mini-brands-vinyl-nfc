package com.minivinylswap.app

import com.minivinylswap.app.data.AlbumArtRepository
import com.minivinylswap.app.data.Rarity
import com.minivinylswap.app.data.TrackCatalog
import com.minivinylswap.app.data.TrackSortOrder
import com.minivinylswap.app.nfc.VinylTagProtocol
import com.minivinylswap.app.nfc.VinylTagProtocol.toHexString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VinylTagProtocolTest {

    @Test
    fun trackCatalog_hasExact45Series1TracksWithRarities() {
        assertEquals(45, TrackCatalog.tracks.size)
        assertEquals(45, TrackCatalog.tracks.map { it.hexCode }.toSet().size)

        val first = TrackCatalog.findByHexCode("01")
        assertNotNull(first)
        assertEquals("Kendrick Lamar", first?.artist)
        assertEquals("Squabble Up", first?.songName)
        assertEquals("00000001", first?.page07Hex)
        assertEquals(Rarity.COMMON, first?.rarity)

        val code04 = TrackCatalog.findByHexCode("04")
        assertNotNull(code04)
        assertEquals("Sting", code04?.artist)
        assertEquals("Message In A Bottle", code04?.songName)
        assertEquals(Rarity.COMMON, code04?.rarity)

        val code08 = TrackCatalog.findByHexCode("08")
        assertNotNull(code08)
        assertEquals("Fall Out Boy", code08?.artist)
        assertEquals("Sugar, We're Goin Down", code08?.songName)
        assertEquals(Rarity.COMMON, code08?.rarity)

        val code0F = TrackCatalog.findByHexCode("0F")
        assertNotNull(code0F)
        assertEquals("Katy Perry", code0F?.artist)
        assertEquals("Roar", code0F?.songName)
        assertEquals(Rarity.RARE, code0F?.rarity)

        val code24 = TrackCatalog.findByHexCode("24")
        assertNotNull(code24)
        assertEquals("Rosé & Bruno Mars", code24?.artist)
        assertEquals("APT.", code24?.songName)
        assertEquals(Rarity.EXCLUSIVE, code24?.rarity)

        val last = TrackCatalog.findByHexCode("2D")
        assertNotNull(last)
        assertEquals("Rick James", last?.artist)
        assertEquals("Super Freak", last?.songName)
        assertEquals("0000002D", last?.page07Hex)
        assertEquals(Rarity.UNCOMMON, last?.rarity)

        assertNull(TrackCatalog.findByHexCode("2E"))
        assertNull(TrackCatalog.findByByte(0x2E))
    }

    @Test
    fun trackCatalog_filtersBySongArtistHexAndRarity() {
        val byHex = TrackCatalog.filter("24")
        assertEquals(1, byHex.size)
        assertEquals("APT.", byHex.first().songName)

        val byAsciiArtist = TrackCatalog.filter("Rose")
        assertEquals(1, byAsciiArtist.size)
        assertEquals("24", byAsciiArtist.first().hexCode)

        val byArtist = TrackCatalog.filter("Chappell Roan")
        assertEquals(2, byArtist.size)

        val bySong = TrackCatalog.filter("Young Blood")
        assertEquals(1, bySong.size)
        assertEquals("07", bySong.first().hexCode)

        val exclusives = TrackCatalog.filter(query = "", rarityFilter = Rarity.EXCLUSIVE)
        assertEquals(listOf("24"), exclusives.map { it.hexCode })

        val rares = TrackCatalog.filter(query = "", rarityFilter = Rarity.RARE)
        assertEquals(7, rares.size)
        assertTrue(rares.all { it.rarity == Rarity.RARE })

        val rareSting = TrackCatalog.filter(
            query = "Sting",
            sortOrder = TrackSortOrder.BY_ARTIST,
            rarityFilter = Rarity.RARE,
        )
        assertEquals(listOf("03"), rareSting.map { it.hexCode })
    }

    @Test
    fun protocol_validatesPreformattedHeaderAndPage07() {
        val validHeader = byteArrayOf(
            0xE1.toByte(), 0x10, 0x12, 0x00,
            0x01, 0x03, 0x06, 0xCF.toByte(),
            0x34, 0x03, 0x00, 0xFE.toByte(),
            0x00, 0x00, 0x00, 0x00,
        )
        assertTrue(VinylTagProtocol.isHeaderValid(validHeader))
        assertTrue(VinylTagProtocol.isPage03Expected(validHeader.copyOfRange(0, 4)))
        assertTrue(VinylTagProtocol.isPages04To06Valid(validHeader.copyOfRange(4, 16)))

        val alteredHeader = validHeader.copyOf().apply { this[7] = 0xAA.toByte() }
        assertFalse(VinylTagProtocol.isHeaderValid(alteredHeader))
        assertFalse(VinylTagProtocol.isPages04To06Valid(alteredHeader.copyOfRange(4, 16)))

        val page07 = VinylTagProtocol.buildPage07Payload(0x07)
        assertEquals("00000007", page07.toHexString())
        assertTrue(VinylTagProtocol.isPage07Matching(page07, 0x07))
        assertEquals("Young Blood", VinylTagProtocol.matchTrackFromPage07(page07)?.songName)

        val page07Code04 = VinylTagProtocol.buildPage07Payload(0x04)
        assertEquals("Message In A Bottle", VinylTagProtocol.matchTrackFromPage07(page07Code04)?.songName)

        val unknownPage07 = VinylTagProtocol.buildPage07Payload(0x2E)
        assertNull(VinylTagProtocol.matchTrackFromPage07(unknownPage07))
    }

    @Test
    fun albumArt_upgradesResolutionEncodesUtf8AndUsesCompositeCacheKeys() {
        val upgraded = AlbumArtRepository.upgradeArtworkResolution(
            "https://is1-ssl.mzstatic.com/image/thumb/Music/v4/aa/bb/source/100x100bb.jpg",
        )
        assertEquals(
            "https://is1-ssl.mzstatic.com/image/thumb/Music/v4/aa/bb/source/300x300bb.jpg",
            upgraded,
        )

        val url = AlbumArtRepository.buildItunesSearchUrl("APT. Rosé & Bruno Mars")
        assertTrue(url.startsWith("https://itunes.apple.com/search?term="))
        assertTrue(url.contains("Ros%C3%A9"))
        assertTrue(url.contains("%26"))
        assertTrue(url.endsWith("&entity=song&limit=1"))

        assertEquals(
            "APT Rose Bruno Mars",
            TrackCatalog.stripAscii("APT. Rosé & Bruno Mars"),
        )

        val apt = TrackCatalog.findByHexCode("24")!!
        assertEquals("24:APT Bruno Mars Rose", apt.artworkCacheKey)

        val roar = TrackCatalog.findByHexCode("0F")!!
        assertEquals("0F:Roar Katy Perry", roar.artworkCacheKey)
    }

    @Test
    fun trackCatalog_sortsByArtistThenSongName() {
        val sorted = TrackCatalog.sortedByArtist
        assertEquals(45, sorted.size)
        assertEquals("5 Seconds Of Summer", sorted.first().artist)
        assertEquals("X Ambassadors", sorted.last().artist)

        val fallOutBoySongs = sorted.filter { it.artist == "Fall Out Boy" }.map { it.songName }
        assertEquals(
            listOf(
                "Centuries",
                "Dance, Dance",
                "My Songs Know What You Did In The Dark (Light Em Up)",
                "Sugar, We're Goin Down",
            ),
            fallOutBoySongs,
        )
    }

    @Test
    fun trackCatalog_sortsBySongThenArtist() {
        val sorted = TrackCatalog.sortedBySong
        assertEquals(45, sorted.size)
        assertEquals("A Little Too Much", sorted.first().songName)
        assertEquals("Young Blood", sorted.last().songName)
    }
}
