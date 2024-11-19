package com.example.waldo_kids.Classes

import android.app.Dialog
import android.content.Context
import android.graphics.Bitmap
import android.widget.ImageView
import com.example.waldo_kids.R

class QrCodeDialog(private val context: Context) {
    fun show(message: String) {
        val qrBitmap: Bitmap? = GeneratorQrCode.generateQrCode(message)
        val dialog = Dialog(context)
        dialog.setContentView(R.layout.dialog_qr)
        dialog.setCancelable(true)
        dialog.window?.setBackgroundDrawableResource(R.drawable.rounded_dialog_background)

        val qrImageView = dialog.findViewById<ImageView>(R.id.imageViewQR)
        qrBitmap?.let {
            qrImageView.setImageBitmap(it)
        }
        dialog.show()
    }
}