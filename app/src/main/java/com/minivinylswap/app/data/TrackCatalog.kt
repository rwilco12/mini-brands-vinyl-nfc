package com.minivinylswap.app.data

import java.text.Normalizer
import java.util.Locale

enum class Rarity(val label: String) {
    COMMON("Common"),
    UNCOMMON("Uncommon"),
    RARE("Rare"),
    EXCLUSIVE("Exclusive"),
}

data class VinylTrack(
    val artist: String,
    val songName: String,
    val hexCode: String,
    val rarity: Rarity,
    val artworkSearchQuery: String? = null,
) {
    val codeByte: Byte = hexCode.toInt(16).toByte()

    val page07Hex: String = "000000${hexCode.uppercase(Locale.US)}"

    val localDrawableName: String = "art_${hexCode.lowercase(Locale.US)}"

    val effectiveSearchQuery: String =
        artworkSearchQuery?.trim()?.takeIf { it.isNotEmpty() }
            ?: "$songName $artist"

    /**
     * Composite key combining hex code and effective search query so that updated
     * track entries automatically invalidate previously cached URLs and disk images.
     */
    val artworkCacheKey: String =
        "${hexCode.uppercase(Locale.US)}:$effectiveSearchQuery"
}

object TrackCatalog {
    // Confirmed 45-song Series 1 Mini Brands Vinyl catalog (hex codes 01–2D).
    val tracks: List<VinylTrack> = listOf(
        VinylTrack(
            hexCode = "01",
            songName = "Squabble Up",
            artist = "Kendrick Lamar",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "02",
            songName = "Low Down",
            artist = "Lil Baby",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "03",
            songName = "Every Breath You Take",
            artist = "Sting",
            rarity = Rarity.RARE,
        ),
        VinylTrack(
            hexCode = "04",
            songName = "Message In A Bottle",
            artist = "Sting",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "05",
            songName = "Dance, Dance",
            artist = "Fall Out Boy",
            rarity = Rarity.UNCOMMON,
        ),
        VinylTrack(
            hexCode = "06",
            songName = "Thunder",
            artist = "Imagine Dragons",
            rarity = Rarity.UNCOMMON,
        ),
        VinylTrack(
            hexCode = "07",
            songName = "Young Blood",
            artist = "5 Seconds Of Summer",
            rarity = Rarity.COMMON,
            artworkSearchQuery = "Youngblood 5 Seconds of Summer",
        ),
        VinylTrack(
            hexCode = "08",
            songName = "Sugar, We're Goin Down",
            artist = "Fall Out Boy",
            rarity = Rarity.COMMON,
            artworkSearchQuery = "Sugar Were Goin Down Fall Out Boy",
        ),
        VinylTrack(
            hexCode = "09",
            songName = "Brick House",
            artist = "The Commodores",
            rarity = Rarity.UNCOMMON,
        ),
        VinylTrack(
            hexCode = "0A",
            songName = "Imagination",
            artist = "Shawn Mendes",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "0B",
            songName = "Sweet Caroline",
            artist = "Neil Diamond",
            rarity = Rarity.RARE,
        ),
        VinylTrack(
            hexCode = "0C",
            songName = "ABC",
            artist = "Jackson 5",
            rarity = Rarity.RARE,
        ),
        VinylTrack(
            hexCode = "0D",
            songName = "Sucker",
            artist = "Jonas Brothers",
            rarity = Rarity.UNCOMMON,
        ),
        VinylTrack(
            hexCode = "0E",
            songName = "Good Vibrations",
            artist = "The Beach Boys",
            rarity = Rarity.RARE,
        ),
        VinylTrack(
            hexCode = "0F",
            songName = "Roar",
            artist = "Katy Perry",
            rarity = Rarity.RARE,
        ),
        VinylTrack(
            hexCode = "10",
            songName = "Man! I Feel Like A Woman!",
            artist = "Shania Twain",
            rarity = Rarity.UNCOMMON,
        ),
        VinylTrack(
            hexCode = "11",
            songName = "Last Friday Night",
            artist = "Katy Perry",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "12",
            songName = "Not Like Us",
            artist = "Kendrick Lamar",
            rarity = Rarity.RARE,
        ),
        VinylTrack(
            hexCode = "13",
            songName = "Wild Thing",
            artist = "The Troggs",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "14",
            songName = "Woah",
            artist = "Lil Baby",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "15",
            songName = "Messy",
            artist = "Lola Young",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "16",
            songName = "Sweet Home Alabama",
            artist = "Lynyrd Skynyrd",
            rarity = Rarity.UNCOMMON,
        ),
        VinylTrack(
            hexCode = "17",
            songName = "Delicious",
            artist = "Nick Jonas",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "18",
            songName = "Walking On The Sun",
            artist = "Smash Mouth",
            rarity = Rarity.COMMON,
            artworkSearchQuery = "Walkin on the Sun Smash Mouth",
        ),
        VinylTrack(
            hexCode = "19",
            songName = "A Little Too Much",
            artist = "Shawn Mendes",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "1A",
            songName = "Can't Imagine",
            artist = "Shawn Mendes",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "1B",
            songName = "California Dreamin'",
            artist = "The Mamas & The Papas",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "1C",
            songName = "BIRDS OF A FEATHER",
            artist = "Billie Eilish",
            rarity = Rarity.RARE,
        ),
        VinylTrack(
            hexCode = "1D",
            songName = "Renegades",
            artist = "X Ambassadors",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "1E",
            songName = "Shake Your Groove Thing",
            artist = "Peaches & Herb",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "1F",
            songName = "All Star",
            artist = "Smash Mouth",
            rarity = Rarity.UNCOMMON,
        ),
        VinylTrack(
            hexCode = "20",
            songName = "Born to Be Wild",
            artist = "Steppenwolf",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "21",
            songName = "Beautiful Things",
            artist = "Benson Boone",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "22",
            songName = "Ordinary",
            artist = "Alex Warren",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "23",
            songName = "Here It Goes Again",
            artist = "OK Go",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "24",
            songName = "APT.",
            artist = "Rosé & Bruno Mars",
            rarity = Rarity.EXCLUSIVE,
            artworkSearchQuery = "APT Bruno Mars Rose",
        ),
        VinylTrack(
            hexCode = "25",
            songName = "Good Luck, Babe!",
            artist = "Chappell Roan",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "26",
            songName = "Pink Pony Club",
            artist = "Chappell Roan",
            rarity = Rarity.UNCOMMON,
        ),
        VinylTrack(
            hexCode = "27",
            songName = "Down",
            artist = "Marian Hill",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "28",
            songName = "Englishman In New York",
            artist = "Sting",
            rarity = Rarity.UNCOMMON,
        ),
        VinylTrack(
            hexCode = "29",
            songName = "If I Ever Lose My Faith In You",
            artist = "Sting",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "2A",
            songName = "Centuries",
            artist = "Fall Out Boy",
            rarity = Rarity.COMMON,
        ),
        VinylTrack(
            hexCode = "2B",
            songName = "My Songs Know What You Did In The Dark (Light Em Up)",
            artist = "Fall Out Boy",
            rarity = Rarity.UNCOMMON,
            artworkSearchQuery = "My Songs Know What You Did in the Dark Fall Out Boy",
        ),
        VinylTrack(
            hexCode = "2C",
            songName = "Rock And Roll All Nite",
            artist = "KISS",
            rarity = Rarity.UNCOMMON,
        ),
        VinylTrack(
            hexCode = "2D",
            songName = "Super Freak",
            artist = "Rick James",
            rarity = Rarity.UNCOMMON,
        ),
    )

    val sortedBySong: List<VinylTrack> = tracks.sortedWith(
        compareBy(String.CASE_INSENSITIVE_ORDER) { it: VinylTrack -> it.songName }
            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.artist },
    )

    val sortedByArtist: List<VinylTrack> = tracks.sortedWith(
        compareBy(String.CASE_INSENSITIVE_ORDER) { it: VinylTrack -> it.artist }
            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.songName },
    )

    private val byByte: Map<Byte, VinylTrack> = tracks.associateBy { it.codeByte }
    private val byHex: Map<String, VinylTrack> = tracks.associateBy { it.hexCode.uppercase(Locale.US) }

    fun findByByte(codeByte: Byte): VinylTrack? = byByte[codeByte]

    fun findByHexCode(hexCode: String): VinylTrack? =
        byHex[hexCode.trim().uppercase(Locale.US)]

    fun filter(
        query: String,
        sortOrder: TrackSortOrder = TrackSortOrder.BY_SONG,
        rarityFilter: Rarity? = null,
        favoritesOnly: Boolean = false,
        favoriteHexCodes: Set<String> = emptySet(),
    ): List<VinylTrack> {
        val baseList = when (sortOrder) {
            TrackSortOrder.BY_SONG -> sortedBySong
            TrackSortOrder.BY_ARTIST -> sortedByArtist
        }
        val favoritesFiltered = if (favoritesOnly) {
            baseList.filter { it.hexCode.uppercase(Locale.US) in favoriteHexCodes }
        } else {
            baseList
        }
        val rarityFiltered = if (rarityFilter == null) {
            favoritesFiltered
        } else {
            favoritesFiltered.filter { it.rarity == rarityFilter }
        }
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return rarityFiltered
        val normalizedQuery = stripAscii(trimmed)
        return rarityFiltered.filter { track ->
            track.songName.contains(trimmed, ignoreCase = true) ||
                track.artist.contains(trimmed, ignoreCase = true) ||
                track.hexCode.contains(trimmed, ignoreCase = true) ||
                track.page07Hex.contains(trimmed, ignoreCase = true) ||
                track.rarity.label.contains(trimmed, ignoreCase = true) ||
                (normalizedQuery.isNotEmpty() &&
                    (stripAscii(track.songName).contains(normalizedQuery, ignoreCase = true) ||
                        stripAscii(track.artist).contains(normalizedQuery, ignoreCase = true)))
        }
    }

    internal fun stripAscii(input: String): String {
        val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
        return decomposed
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace(Regex("[^A-Za-z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}

enum class TrackSortOrder {
    BY_SONG,
    BY_ARTIST,
}
