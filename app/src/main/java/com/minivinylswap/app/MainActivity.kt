package com.minivinylswap.app

import android.content.ActivityNotFoundException
import android.content.Intent
import android.nfc.NfcAdapter
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.minivinylswap.app.ui.NfcAvailability
import com.minivinylswap.app.ui.VinylNfcScreen
import com.minivinylswap.app.ui.VinylNfcViewModel
import com.minivinylswap.app.ui.theme.VinylNfcTheme

class MainActivity : ComponentActivity() {

    private val viewModel: VinylNfcViewModel by viewModels()
    private var nfcAdapter: NfcAdapter? = null

    private val readerCallback = NfcAdapter.ReaderCallback { tag ->
        viewModel.onTagDiscovered(tag)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT,
            ),
        )

        nfcAdapter = NfcAdapter.getDefaultAdapter(this)
        refreshNfcAvailability()

        setContent {
            VinylNfcTheme {
                VinylNfcScreen(
                    viewModel = viewModel,
                    onOpenNfcSettings = ::openNfcSettings,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val adapter = NfcAdapter.getDefaultAdapter(this)
        nfcAdapter = adapter
        refreshNfcAvailability()

        if (adapter != null && adapter.isEnabled) {
            val extras = Bundle().apply {
                putInt(NfcAdapter.EXTRA_READER_PRESENCE_CHECK_DELAY, 250)
            }
            adapter.enableReaderMode(
                this,
                readerCallback,
                NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK,
                extras,
            )
        }
    }

    override fun onPause() {
        super.onPause()
        nfcAdapter?.disableReaderMode(this)
    }

    private fun refreshNfcAvailability() {
        val adapter = nfcAdapter
        val status = when {
            adapter == null -> NfcAvailability.UNSUPPORTED
            !adapter.isEnabled -> NfcAvailability.DISABLED
            else -> NfcAvailability.AVAILABLE
        }
        viewModel.updateNfcAvailability(status)
    }

    private fun openNfcSettings() {
        val nfcSettingsIntent = Intent(Settings.ACTION_NFC_SETTINGS)
        try {
            startActivity(nfcSettingsIntent)
        } catch (_: ActivityNotFoundException) {
            runCatching {
                startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS))
            }
        }
    }
}
