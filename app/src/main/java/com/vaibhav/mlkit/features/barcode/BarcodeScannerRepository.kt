package com.vaibhav.mlkit.features.barcode

import android.graphics.Bitmap
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.tasks.await

data class BarcodeResult(
    val rawValue: String,
    val format: String,
    val valueType: String
)

class BarcodeScannerRepository {

    private val scanner = BarcodeScanning.getClient()

    suspend fun scan(bitmap: Bitmap): Result<List<BarcodeResult>> = runCatching {
        val image = InputImage.fromBitmap(bitmap, 0)
        scanner.process(image).await().map { barcode ->
            BarcodeResult(
                rawValue = barcode.rawValue ?: "N/A",
                format = formatName(barcode.format),
                valueType = valueTypeName(barcode.valueType)
            )
        }
    }

    fun close() = scanner.close()

    private fun formatName(format: Int) = when (format) {
        Barcode.FORMAT_QR_CODE -> "QR Code"
        Barcode.FORMAT_CODE_128 -> "Code 128"
        Barcode.FORMAT_CODE_39 -> "Code 39"
        Barcode.FORMAT_EAN_13 -> "EAN-13"
        Barcode.FORMAT_EAN_8 -> "EAN-8"
        Barcode.FORMAT_UPC_A -> "UPC-A"
        Barcode.FORMAT_UPC_E -> "UPC-E"
        Barcode.FORMAT_PDF417 -> "PDF417"
        Barcode.FORMAT_AZTEC -> "Aztec"
        Barcode.FORMAT_DATA_MATRIX -> "Data Matrix"
        else -> "Unknown ($format)"
    }

    private fun valueTypeName(type: Int) = when (type) {
        Barcode.TYPE_URL -> "URL"
        Barcode.TYPE_TEXT -> "Text"
        Barcode.TYPE_WIFI -> "Wi-Fi"
        Barcode.TYPE_EMAIL -> "Email"
        Barcode.TYPE_PHONE -> "Phone"
        Barcode.TYPE_SMS -> "SMS"
        Barcode.TYPE_CONTACT_INFO -> "Contact"
        Barcode.TYPE_GEO -> "Location"
        Barcode.TYPE_CALENDAR_EVENT -> "Calendar"
        else -> "Other"
    }
}

