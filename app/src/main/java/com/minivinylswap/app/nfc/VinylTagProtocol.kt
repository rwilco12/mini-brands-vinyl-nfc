package com.minivinylswap.app.nfc

import com.minivinylswap.app.data.TrackCatalog
import com.minivinylswap.app.data.VinylTrack
import java.util.Locale

/**
 * Pure byte-level protocol definitions and validators for Mini Brands Vinyl
 * MIFARE Ultralight NFC tags.
 *
 * Memory layout:
 * - Page 03: E1 10 12 00
 * - Page 04: 01 03 06 CF
 * - Page 05: 34 03 00 FE
 * - Page 06: 00 00 00 00
 * - Page 07: 00 00 00 XX (1-byte hex song code)
 * - Pages 08..24: 00 00 00 00
 */
object VinylTagProtocol {
    const val PAGE_HEADER_START = 3
    const val PAGE_HEADER_WRITABLE_START = 4
    const val PAGE_SONG_CODE = 7
    const val PAGE_CLEAR_START = 8
    const val PAGE_CLEAR_END = 24
    const val PAGE_SIZE_BYTES = 4

    val PAGE_03_EXPECTED: ByteArray = byteArrayOf(0xE1.toByte(), 0x10, 0x12, 0x00)
    val PAGE_04_EXPECTED: ByteArray = byteArrayOf(0x01, 0x03, 0x06, 0xCF.toByte())
    val PAGE_05_EXPECTED: ByteArray = byteArrayOf(0x34, 0x03, 0x00, 0xFE.toByte())
    val PAGE_06_EXPECTED: ByteArray = byteArrayOf(0x00, 0x00, 0x00, 0x00)
    val ZERO_PAGE: ByteArray = byteArrayOf(0x00, 0x00, 0x00, 0x00)

    val EXPECTED_HEADER_03_TO_06: ByteArray =
        PAGE_03_EXPECTED + PAGE_04_EXPECTED + PAGE_05_EXPECTED + PAGE_06_EXPECTED

    val EXPECTED_HEADER_04_TO_06: ByteArray =
        PAGE_04_EXPECTED + PAGE_05_EXPECTED + PAGE_06_EXPECTED

    fun buildPage07Payload(codeByte: Byte): ByteArray =
        byteArrayOf(0x00, 0x00, 0x00, codeByte)

    fun isPage03Expected(page03: ByteArray): Boolean =
        page03.size >= PAGE_SIZE_BYTES &&
            page03.copyOfRange(0, PAGE_SIZE_BYTES).contentEquals(PAGE_03_EXPECTED)

    fun isHeaderValid(pages03To06: ByteArray): Boolean =
        pages03To06.size >= 16 &&
            pages03To06.copyOfRange(0, 16).contentEquals(EXPECTED_HEADER_03_TO_06)

    fun isPages04To06Valid(pages04To06: ByteArray): Boolean =
        pages04To06.size >= 12 &&
            pages04To06.copyOfRange(0, 12).contentEquals(EXPECTED_HEADER_04_TO_06)

    fun isPage07Matching(page07: ByteArray, expectedCodeByte: Byte): Boolean =
        page07.size >= PAGE_SIZE_BYTES &&
            page07.copyOfRange(0, PAGE_SIZE_BYTES).contentEquals(buildPage07Payload(expectedCodeByte))

    /**
     * Resolves a [VinylTrack] from Page 07 bytes only if the first 3 bytes are 00 00 00
     * and the 4th byte maps to an entry in [TrackCatalog].
     */
    fun matchTrackFromPage07(page07: ByteArray): VinylTrack? {
        if (page07.size < PAGE_SIZE_BYTES) return null
        if (page07[0] != 0x00.toByte() ||
            page07[1] != 0x00.toByte() ||
            page07[2] != 0x00.toByte()
        ) {
            return null
        }
        return TrackCatalog.findByByte(page07[3])
    }

    fun splitHeaderPagesHex(pages03To06: ByteArray): List<String> {
        if (pages03To06.size < 16) return emptyList()
        return (0 until 4).map { index ->
            val start = index * PAGE_SIZE_BYTES
            pages03To06.copyOfRange(start, start + PAGE_SIZE_BYTES).toHexString()
        }
    }

    fun ByteArray.toHexString(): String =
        joinToString(separator = "") { byte ->
            String.format(Locale.US, "%02X", byte.toInt() and 0xFF)
        }

    fun ByteArray.toColonHexString(): String =
        joinToString(separator = ":") { byte ->
            String.format(Locale.US, "%02X", byte.toInt() and 0xFF)
        }
}
