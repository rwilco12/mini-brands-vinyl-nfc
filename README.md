<p align="center">
  <img src="docs/images/app-icon.png" alt="Mini Vinyl Swap App Icon" width="110" />
</p>

<h1 align="center">Mini Vinyl Swap</h1>

<p align="center">
  A kid-friendly Android NFC app for reading and reprogramming song codes on <a href="https://link.amazon/B0bwjXqxt"><strong>Mini Brands Vinyl</strong></a> MIFARE Ultralight records.
</p>

## Why This Exists

This project started on Christmas when my daughter opened a 4-pack of Mini Brands Vinyl records and **3 of the 4 records played the exact same song**. Rather than let duplicate pulls ruin her Christmas, we looked at how the MIFARE Ultralight NFC tags inside the mini records store their song IDs, figured out how to reprogram them, and built an app simple enough for a 9-year-old to use on her own.

## How the Record Player Works

The Mini Brands Vinyl record player stores all of the music locally on the player itself as short clips, about **20 to 30 seconds** each. The mini vinyl records do not hold any audio files—each record simply holds a key in its NFC tag to trigger playback of that song's clip on the player.

> **No Custom Audio:** Because the song clips are stored locally on the record player, **Mini Vinyl Swap** only switches a record between the songs already built into the player. It cannot upload or add custom songs to the player.

## Screenshots

| Home Screen | Pick a New Song | Scanned Record |
| :---: | :---: | :---: |
| <img src="docs/images/home.png" alt="Home Screen" width="220" /> | <img src="docs/images/song-picker-v1.1.png" alt="Pick a New Song" width="220" /> | <img src="docs/images/scanned-record.png" alt="Scanned Record" width="220" /> |

## Features

* **Built for Kids:** Bright, playful interface with large album covers, plain-language prompts, and no technical jargon on the main screens.
* **Automatic Record Reader:** Open the app and hold any Mini Brands Vinyl record to the back of the phone to immediately see its album cover, song title, artist, and rarity badge (with extra highlights for **Rare** and **Exclusive** pulls).
* **Visual Song Picker with Favorites, Recents & Rarity Filters:** Browse a 2-column album art grid with search, A–Z sorting (**By Song (A–Z)** or **By Artist (A–Z)**), and filter chips (**All**, **Favorites**, **Rare**, **Uncommon**, **Common**, **Exclusive**). Tap the star in the bottom-right corner of any album cover to favorite a song, and jump right back to **Favorites** or **Recent Songs** from the quick shelves at the top of the picker.
* **Write Confirmation & Pause:** After writing and verifying a song, the app gives haptic feedback and switches to an **"All Done!"** screen while pausing additional NFC writes so holding the record near the phone a second longer does not trigger repeated writes.
* **Offline-Friendly Album Art Cache:** Automatically downloads album covers via the iTunes Search API on first view and caches them on-device (ignoring short server cache headers) so covers remain available offline; if app cache is cleared, missing covers automatically re-fetch once back online.
* **Hidden Parent / Advanced Settings:** Press and hold the gear icon on the Home Screen for **3 seconds** to reveal advanced controls and the installed app version:
  * **Only write to preformatted Mini Brands Vinyl records** *(checked by default)* — checks Pages `03`–`06` before writing so unrelated or blank tags are skipped unless explicitly allowed.
  * **Show hex codes & tag details** *(unchecked by default)* — reveals raw hex codes (`01`–`2D`) and Page `07` values for troubleshooting.

## Requirements

* **Android 10 (API 29) or higher**
* **NFC-capable Android device** with NFC enabled in system settings
* **Internet connection** *(optional — used once per track to download and cache album art locally for offline use; re-fetched automatically if app cache is cleared)*

## How to Use

> **NFC Antenna Tip:** The NFC sensor sits in a different spot depending on your phone model (often near the upper-center of the back). Hold the mini record flat and steady against that spot for a second while reading or writing so the connection does not drop mid-write.

### Check What Song Is on a Record

1. Open **Mini Vinyl Swap**.
2. Hold a mini vinyl record against the back of the phone.
3. The app displays the matching album art, song name, artist, and rarity badge.

### Change a Record's Song

1. Tap **Pick a New Song** (or **Change This Song** after scanning a record).
2. Search, sort (**By Song (A–Z)** or **By Artist (A–Z)**), filter by rarity (**All**, **Rare**, **Uncommon**, **Common**, **Exclusive**), or scroll to pick a track from the album grid.
3. Hold the mini vinyl record steady against the back of the phone until **"All Done!"** appears, then tap **Done** (or **Pick Another Song**).

### Initialize Blank MIFARE Ultralight Tags (Parent / Advanced Mode)

* **Blank Tag Compatibility:** Supports unlocked blank **MIFARE Ultralight** and **NFC Forum Type 2 / NTAG21x-compatible** tags (using the same 4-byte page layout described below). Read-only or locked tags cannot be written.

1. On the Home Screen, **press and hold the gear icon for 3 seconds**.
2. Uncheck **Only write to preformatted Mini Brands Vinyl records** (an amber warning banner appears while this is off).
3. Select a song and hold a blank MIFARE Ultralight tag to the back of the phone to write the full header (`03`–`06`), song code (`07`), and zeroed pages (`08`–`24`).
4. Re-check **Only write to preformatted Mini Brands Vinyl records** when finished.

---

## Technical Details

Mini Brands Vinyl records use **MIFARE Ultralight / NFC Forum Type 2** NFC tags accessed via Android's `android.nfc.tech.MifareUltralight` API (`readPages` and `writePage`), with an automatic raw `NfcA` Type 2 `READ` (`0x30`) / `WRITE` (`0xA2`) fallback for Ultralight/NTAG21x-compatible chips using non-NXP manufacturer UIDs.

### Tag Memory Layout

| Page | Value (Hex) | Purpose |
| :--- | :--- | :--- |
| `00` | `XX XX XX XX` | First 3 bytes of the factory 7-byte UID + `BCC0` checksum *(read-only, untouched)* |
| `01` | `XX XX XX XX` | Remaining 4 bytes of the factory 7-byte UID *(read-only, untouched)* |
| `02` | `XX XX 00 00` | `BCC1` checksum, internal byte, and static lock bytes (`00 00` = unlocked; *untouched*) |
| `03` | `E1101200` | Capability Container / OTP header |
| `04` | `010306CF` | Preformatted Mini Brands Vinyl header |
| `05` | `340300FE` | Preformatted Mini Brands Vinyl header |
| `06` | `00000000` | Empty / padding page |
| `07` | `000000XX` | **Song Code** — 1-byte hex track ID in the 4th byte (e.g., `00000005`, `00000007`, `00000008`) |
| `08`–`24` | `00000000` | Zeroed user memory |

### Read / Write Safety Behavior

* **Pages `00`–`02` are never written:** Pages `00` and `01` hold factory-locked UID bytes, and the last two bytes of Page `02` hold irreversible read-only lock bits. Leaving Page `02` untouched keeps tags rewritable.
* **Safe Mode (Default):** Reads Pages `03`–`06` via `readPages(3)` and verifies they match `E1101200`, `010306CF`, `340300FE`, and `00000000`. If matched, writes **only** Page `07` (`writePage(7, byteArrayOf(0x00, 0x00, 0x00, codeByte))`) and immediately reads Page `07` back to confirm the write succeeded.
* **Blank / Overwrite Mode:** Checks Page `03` (writing `E1101200` only if not already set), writes Pages `04`–`07`, zeroes Pages `08`–`24`, and reads back Pages `04`–`07` to verify.

---

## Supported Song Codes (Series 1 — 45 Songs)

| Hex | Page 07 Value | Song Name | Artist | Rarity |
| :---: | :---: | :--- | :--- | :---: |
| `01` | `00000001` | Squabble Up | Kendrick Lamar | Common |
| `02` | `00000002` | Low Down | Lil Baby | Common |
| `03` | `00000003` | Every Breath You Take | Sting | Rare |
| `04` | `00000004` | Message In A Bottle | Sting | Common |
| `05` | `00000005` | Dance, Dance | Fall Out Boy | Uncommon |
| `06` | `00000006` | Thunder | Imagine Dragons | Uncommon |
| `07` | `00000007` | Young Blood | 5 Seconds Of Summer | Common |
| `08` | `00000008` | Sugar, We're Goin Down | Fall Out Boy | Common |
| `09` | `00000009` | Brick House | The Commodores | Uncommon |
| `0A` | `0000000A` | Imagination | Shawn Mendes | Common |
| `0B` | `0000000B` | Sweet Caroline | Neil Diamond | Rare |
| `0C` | `0000000C` | ABC | Jackson 5 | Rare |
| `0D` | `0000000D` | Sucker | Jonas Brothers | Uncommon |
| `0E` | `0000000E` | Good Vibrations | The Beach Boys | Rare |
| `0F` | `0000000F` | Roar | Katy Perry | Rare |
| `10` | `00000010` | Man! I Feel Like A Woman! | Shania Twain | Uncommon |
| `11` | `00000011` | Last Friday Night | Katy Perry | Common |
| `12` | `00000012` | Not Like Us | Kendrick Lamar | Rare |
| `13` | `00000013` | Wild Thing | The Troggs | Common |
| `14` | `00000014` | Woah | Lil Baby | Common |
| `15` | `00000015` | Messy | Lola Young | Common |
| `16` | `00000016` | Sweet Home Alabama | Lynyrd Skynyrd | Uncommon |
| `17` | `00000017` | Delicious | Nick Jonas | Common |
| `18` | `00000018` | Walking On The Sun | Smash Mouth | Common |
| `19` | `00000019` | A Little Too Much | Shawn Mendes | Common |
| `1A` | `0000001A` | Can't Imagine | Shawn Mendes | Common |
| `1B` | `0000001B` | California Dreamin' | The Mamas & The Papas | Common |
| `1C` | `0000001C` | BIRDS OF A FEATHER | Billie Eilish | Rare |
| `1D` | `0000001D` | Renegades | X Ambassadors | Common |
| `1E` | `0000001E` | Shake Your Groove Thing | Peaches & Herb | Common |
| `1F` | `0000001F` | All Star | Smash Mouth | Uncommon |
| `20` | `00000020` | Born to Be Wild | Steppenwolf | Common |
| `21` | `00000021` | Beautiful Things | Benson Boone | Common |
| `22` | `00000022` | Ordinary | Alex Warren | Common |
| `23` | `00000023` | Here It Goes Again | OK Go | Common |
| `24` | `00000024` | APT. | Rosé & Bruno Mars | Exclusive |
| `25` | `00000025` | Good Luck, Babe! | Chappell Roan | Common |
| `26` | `00000026` | Pink Pony Club | Chappell Roan | Uncommon |
| `27` | `00000027` | Down | Marian Hill | Common |
| `28` | `00000028` | Englishman In New York | Sting | Uncommon |
| `29` | `00000029` | If I Ever Lose My Faith In You | Sting | Common |
| `2A` | `0000002A` | Centuries | Fall Out Boy | Common |
| `2B` | `0000002B` | My Songs Know What You Did In The Dark (Light Em Up) | Fall Out Boy | Uncommon |
| `2C` | `0000002C` | Rock And Roll All Nite | KISS | Uncommon |
| `2D` | `0000002D` | Super Freak | Rick James | Uncommon |

---

## Installing

1. Download the latest `MiniVinylSwap-v*.apk` file from the **Releases** page of this repository on your Android phone (Android 10+ with NFC).
2. Open the downloaded `.apk` file and allow installation from your browser/files app if prompted.
3. Make sure **NFC** is turned on in Android Settings, then launch **Mini Vinyl Swap**.

---

## Building from Source

1. Clone this repository (using the **Code** button URL on GitHub) and open it in **Android Studio**, or build from the command line with JDK 21:
   ```bash
   ./gradlew :app:assembleDebug
   ```
2. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.
3. **GitHub Actions Workflows:**
   - `.github/workflows/build-debug-apk.yml` automatically runs unit tests and builds a debug APK artifact on pushes and pull requests.
   - `.github/workflows/release-apk.yml` automatically runs unit tests, builds a shrunk & signed release APK (`MiniVinylSwap-v*.apk`) with a matching `.sha256` checksum file, and publishes a GitHub Release whenever a `v*` tag (such as `v1.1`) is pushed or manually triggered (requires `RELEASE_KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` configured in GitHub Actions secrets).

---

## License

Licensed under the [MIT License](LICENSE).

---

## Disclaimer

This is an independent, unofficial project created for personal use and is not affiliated with, endorsed by, or associated with ZURU or Mini Brands.
