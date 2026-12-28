package com.minivinylswap.app.nfc

import android.nfc.Tag
import android.nfc.TagLostException
import android.nfc.tech.MifareUltralight
import android.nfc.tech.NfcA
import com.minivinylswap.app.data.VinylTrack
import com.minivinylswap.app.nfc.VinylTagProtocol.toColonHexString
import com.minivinylswap.app.nfc.VinylTagProtocol.toHexString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

enum class NfcErrorReason {
    NOT_MIFARE_ULTRALIGHT,
    NOT_PREFORMATTED,
    TAG_LOST,
    IO_ERROR,
    VERIFICATION_FAILED,
    UNEXPECTED,
}

sealed interface VinylReadResult {
    data class Success(
        val tagUid: String,
        val isPreformattedHeader: Boolean,
        val headerPagesHex: List<String>,
        val page07Hex: String,
        val matchedTrack: VinylTrack?,
    ) : VinylReadResult

    data class Failure(
        val reason: NfcErrorReason,
        val detail: String? = null,
    ) : VinylReadResult
}

sealed interface VinylWriteResult {
    data class Success(
        val tagUid: String,
        val track: VinylTrack,
        val verifiedPage07Hex: String,
        val initializedFullTag: Boolean,
    ) : VinylWriteResult

    data class Failure(
        val reason: NfcErrorReason,
        val detail: String? = null,
    ) : VinylWriteResult
}

/**
 * Unified 4-byte page transport supporting both Android's [MifareUltralight]
 * tech (genuine NXP Ultralight/NTAG chips) and raw [NfcA] NFC Forum Type 2
 * READ (0x30) / WRITE (0xA2) commands for compatible Ultralight/NTAG21x tags
 * whose UID manufacturer byte is non-NXP.
 */
private interface Type2PageTransport {
    fun connect()
    fun readPages(pageOffset: Int): ByteArray
    fun writePage(pageOffset: Int, data: ByteArray)
    fun close()
}

private class MifareUltralightTransport(
    private val tech: MifareUltralight,
) : Type2PageTransport {
    override fun connect() {
        tech.connect()
        tech.timeout = 1500
    }

    override fun readPages(pageOffset: Int): ByteArray = tech.readPages(pageOffset)

    override fun writePage(pageOffset: Int, data: ByteArray) = tech.writePage(pageOffset, data)

    override fun close() = tech.close()
}

private class NfcAType2Transport(
    private val tech: NfcA,
) : Type2PageTransport {
    override fun connect() {
        tech.connect()
        tech.timeout = 1500
    }

    override fun readPages(pageOffset: Int): ByteArray {
        val response = tech.transceive(byteArrayOf(CMD_READ, pageOffset.toByte()))
        if (response.size < 16) {
            throw IOException("Incomplete Type 2 READ (${response.size} bytes) at page $pageOffset")
        }
        return response
    }

    override fun writePage(pageOffset: Int, data: ByteArray) {
        require(data.size == VinylTagProtocol.PAGE_SIZE_BYTES) {
            "Page payload must be exactly 4 bytes"
        }
        val cmd = byteArrayOf(
            CMD_WRITE,
            pageOffset.toByte(),
            data[0],
            data[1],
            data[2],
            data[3],
        )
        val response = tech.transceive(cmd)
        // NFC Forum Type 2 WRITE returns 4-bit ACK (0x0A); Android's NfcA transceive
        // may return an empty array or 0x0A on ACK and throws or returns NAK otherwise.
        if (response.isNotEmpty() && (response[0].toInt() and 0x0F) != ACK_NIBBLE) {
            throw IOException("Type 2 WRITE NAK (${response.toHexString()}) at page $pageOffset")
        }
    }

    override fun close() = tech.close()

    companion object {
        private const val CMD_READ: Byte = 0x30
        private const val CMD_WRITE: Byte = 0xA2.toByte()
        private const val ACK_NIBBLE: Int = 0x0A
    }
}

/**
 * Handles all MIFARE Ultralight / NFC Forum Type 2 tag I/O on [Dispatchers.IO]
 * with strict connection cleanup in `finally` blocks and post-write readback verification.
 */
class VinylNfcManager {

    private fun openTransport(tag: Tag): Type2PageTransport? {
        MifareUltralight.get(tag)?.let { return MifareUltralightTransport(it) }
        NfcA.get(tag)?.let { return NfcAType2Transport(it) }
        return null
    }

    suspend fun readTag(tag: Tag): VinylReadResult = withContext(Dispatchers.IO) {
        val transport = openTransport(tag)
            ?: return@withContext VinylReadResult.Failure(
                reason = NfcErrorReason.NOT_MIFARE_ULTRALIGHT,
                detail = "techList=${tag.techList.joinToString()}",
            )

        val uid = tag.id?.toColonHexString().orEmpty()
        try {
            transport.connect()
            val pages03To06 = transport.readPages(VinylTagProtocol.PAGE_HEADER_START)
            val pages07To10 = transport.readPages(VinylTagProtocol.PAGE_SONG_CODE)

            if (pages03To06.size < 16 || pages07To10.size < VinylTagProtocol.PAGE_SIZE_BYTES) {
                return@withContext VinylReadResult.Failure(
                    reason = NfcErrorReason.IO_ERROR,
                    detail = "Incomplete page read from tag.",
                )
            }

            val page07 = pages07To10.copyOfRange(0, VinylTagProtocol.PAGE_SIZE_BYTES)
            val isPreformatted = VinylTagProtocol.isHeaderValid(pages03To06)
            val headerPagesHex = VinylTagProtocol.splitHeaderPagesHex(pages03To06)
            val page07Hex = page07.toHexString()
            val matchedTrack = VinylTagProtocol.matchTrackFromPage07(page07)

            VinylReadResult.Success(
                tagUid = uid,
                isPreformattedHeader = isPreformatted,
                headerPagesHex = headerPagesHex,
                page07Hex = page07Hex,
                matchedTrack = matchedTrack,
            )
        } catch (e: TagLostException) {
            VinylReadResult.Failure(NfcErrorReason.TAG_LOST, e.message)
        } catch (e: IOException) {
            VinylReadResult.Failure(NfcErrorReason.IO_ERROR, e.message)
        } catch (e: SecurityException) {
            VinylReadResult.Failure(NfcErrorReason.UNEXPECTED, e.message)
        } catch (e: Exception) {
            VinylReadResult.Failure(NfcErrorReason.UNEXPECTED, e.message)
        } finally {
            runCatching { transport.close() }
        }
    }

    suspend fun writeTag(
        tag: Tag,
        track: VinylTrack,
        onlyPreformatted: Boolean,
    ): VinylWriteResult = withContext(Dispatchers.IO) {
        val transport = openTransport(tag)
            ?: return@withContext VinylWriteResult.Failure(
                reason = NfcErrorReason.NOT_MIFARE_ULTRALIGHT,
                detail = "techList=${tag.techList.joinToString()}",
            )

        val uid = tag.id?.toColonHexString().orEmpty()
        try {
            transport.connect()
            val page07Payload = VinylTagProtocol.buildPage07Payload(track.codeByte)

            if (onlyPreformatted) {
                // Safe mode: verify Pages 03-06 exactly match Mini Brands Vinyl header.
                val pages03To06 = transport.readPages(VinylTagProtocol.PAGE_HEADER_START)
                if (!VinylTagProtocol.isHeaderValid(pages03To06)) {
                    return@withContext VinylWriteResult.Failure(
                        reason = NfcErrorReason.NOT_PREFORMATTED,
                        detail = "Header=${VinylTagProtocol.splitHeaderPagesHex(pages03To06).joinToString(" ")}",
                    )
                }

                // Write ONLY Page 07.
                transport.writePage(VinylTagProtocol.PAGE_SONG_CODE, page07Payload)

                // Verify Page 07 via readPages(7) (first 4 bytes).
                val readback07 = transport.readPages(VinylTagProtocol.PAGE_SONG_CODE)
                if (!VinylTagProtocol.isPage07Matching(readback07, track.codeByte)) {
                    val actualHex = readback07.take(4).toByteArray().toHexString()
                    return@withContext VinylWriteResult.Failure(
                        reason = NfcErrorReason.VERIFICATION_FAILED,
                        detail = "Page 07 readback $actualHex != ${track.page07Hex}",
                    )
                }

                VinylWriteResult.Success(
                    tagUid = uid,
                    track = track,
                    verifiedPage07Hex = track.page07Hex,
                    initializedFullTag = false,
                )
            } else {
                // Overwrite / Initialize mode:
                // 1. Read Page 03 first; write Page 03 only if it does not already equal E1101200.
                val existingPages03To06 = transport.readPages(VinylTagProtocol.PAGE_HEADER_START)
                if (!VinylTagProtocol.isPage03Expected(existingPages03To06)) {
                    transport.writePage(
                        VinylTagProtocol.PAGE_HEADER_START,
                        VinylTagProtocol.PAGE_03_EXPECTED,
                    )
                }

                // 2. Write Pages 04, 05, 06 header bytes.
                transport.writePage(4, VinylTagProtocol.PAGE_04_EXPECTED)
                transport.writePage(5, VinylTagProtocol.PAGE_05_EXPECTED)
                transport.writePage(6, VinylTagProtocol.PAGE_06_EXPECTED)

                // 3. Write Page 07 song code payload.
                transport.writePage(VinylTagProtocol.PAGE_SONG_CODE, page07Payload)

                // 4. Write 00000000 to Pages 08 through 24.
                for (page in VinylTagProtocol.PAGE_CLEAR_START..VinylTagProtocol.PAGE_CLEAR_END) {
                    transport.writePage(page, VinylTagProtocol.ZERO_PAGE)
                }

                // 5. Verify Page 07 via readPages(7) (first 4 bytes).
                val readback07 = transport.readPages(VinylTagProtocol.PAGE_SONG_CODE)
                if (!VinylTagProtocol.isPage07Matching(readback07, track.codeByte)) {
                    val actualHex = readback07.take(4).toByteArray().toHexString()
                    return@withContext VinylWriteResult.Failure(
                        reason = NfcErrorReason.VERIFICATION_FAILED,
                        detail = "Page 07 readback $actualHex != ${track.page07Hex}",
                    )
                }

                // 6. Verify Pages 04-06 match expected header bytes.
                val readback04To07 = transport.readPages(VinylTagProtocol.PAGE_HEADER_WRITABLE_START)
                if (!VinylTagProtocol.isPages04To06Valid(readback04To07)) {
                    return@withContext VinylWriteResult.Failure(
                        reason = NfcErrorReason.VERIFICATION_FAILED,
                        detail = "Pages 04–06 header verification failed",
                    )
                }

                VinylWriteResult.Success(
                    tagUid = uid,
                    track = track,
                    verifiedPage07Hex = track.page07Hex,
                    initializedFullTag = true,
                )
            }
        } catch (e: TagLostException) {
            VinylWriteResult.Failure(NfcErrorReason.TAG_LOST, e.message)
        } catch (e: IOException) {
            VinylWriteResult.Failure(NfcErrorReason.IO_ERROR, e.message)
        } catch (e: SecurityException) {
            VinylWriteResult.Failure(NfcErrorReason.UNEXPECTED, e.message)
        } catch (e: Exception) {
            VinylWriteResult.Failure(NfcErrorReason.UNEXPECTED, e.message)
        } finally {
            runCatching { transport.close() }
        }
    }
}
