package com.generalkoski.scanner

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView

fun isLink(value: String) = value.trim().lowercase().let { it.startsWith("http://") || it.startsWith("https://") }

class ScanActivity : Activity() {
    private lateinit var camera: DecoratedBarcodeView
    private var dialogOpen = false
    private var lastValue: String? = null
    private var lastSeenAt = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        camera = DecoratedBarcodeView(this)
        camera.setStatusText("Inquadra un codice a barre o un QR")
        camera.decodeContinuous { onBarcode(it) }
        setContentView(camera)
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.CAMERA), 0)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) camera.resume() else finish()
    }

    override fun onResume() {
        super.onResume()
        // back from the browser: the code just opened stays ignored while it is still in frame
        lastSeenAt = SystemClock.elapsedRealtime()
        if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) camera.resume()
    }

    override fun onPause() {
        super.onPause()
        camera.pause()
    }

    private fun onBarcode(result: BarcodeResult) {
        val now = SystemClock.elapsedRealtime()
        // the same code pops up again only after it has not been read for 1.5s (left the frame)
        val repeated = result.text == lastValue && now - lastSeenAt < 1500
        lastValue = result.text
        lastSeenAt = now
        if (!dialogOpen && !repeated) showResult(result)
    }

    private fun showResult(result: BarcodeResult) {
        val value = result.text
        dialogOpen = true
        val dialog = AlertDialog.Builder(this)
            .setTitle(if (result.barcodeFormat == BarcodeFormat.QR_CODE) "QR code" else "Codice a barre")
            .setMessage(value)
            .setPositiveButton("Copia") { _, _ ->
                getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("codice", value))
            }
            .setNegativeButton("Chiudi", null)
            .setOnDismissListener { dialogOpen = false }
        if (isLink(value)) {
            dialog.setNeutralButton("Apri link") { _, _ ->
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(value.trim()).normalizeScheme()))
            }
        }
        dialog.show()
    }
}
