package com.generalkoski.scanner

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

fun isLink(value: String) = value.trim().lowercase().let { it.startsWith("http://") || it.startsWith("https://") }

class ScanActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) scan()
    }

    private fun scan() {
        GmsBarcodeScanning.getClient(this).startScan()
            .addOnSuccessListener { showResult(it) }
            .addOnCanceledListener { finish() }
            .addOnFailureListener { finish() }
    }

    private fun showResult(barcode: Barcode) {
        val value = barcode.rawValue ?: barcode.displayValue.orEmpty()
        var linkOpened = false
        val dialog = AlertDialog.Builder(this)
            .setTitle(if (barcode.format == Barcode.FORMAT_QR_CODE) "QR code" else "Codice a barre")
            .setMessage(value)
            .setPositiveButton("Copia") { _, _ ->
                getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("codice", value))
            }
            .setNegativeButton("Chiudi", null)
            .setOnDismissListener { if (linkOpened) finish() else scan() }
        if (isLink(value)) {
            dialog.setNeutralButton("Apri link") { _, _ ->
                linkOpened = true
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(value.trim()).normalizeScheme()))
            }
        }
        dialog.show()
    }
}
