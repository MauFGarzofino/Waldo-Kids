package com.example.waldo_kids.Classes

import android.graphics.Bitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.WriterException
import com.google.zxing.qrcode.QRCodeWriter


class GeneratorQrCode {
    companion object{
        fun generateQrCode(message: String) : Bitmap?{
            val qrCodeWriter = QRCodeWriter()
            return try {
                val bitMatrix = qrCodeWriter.encode(message, BarcodeFormat.QR_CODE, 800, 800) // Tamaño del QR
                val width = bitMatrix.width
                val height = bitMatrix.height
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
                for (x in 0 until width) {
                    for (y in 0 until height) {
                        bitmap.setPixel(x, y, if (bitMatrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
                    }
                }
                bitmap
            } catch (e: WriterException) {
                e.printStackTrace()
                null
            }
        }
    }
}