package com.example.waldo_kids.Classes

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.example.waldo_kids.Interfaces.IButtonAction
import com.example.waldo_kids.MainActivity
import com.example.waldo_kids.R

class GenerateQrButton(private val mainActivity: MainActivity) : IButtonAction {
    private var qrCodeDialog : QrCodeDialog = QrCodeDialog(mainActivity)
    override fun executeAction(listIdTextCode: ArrayList<TextView>) {
        val generateQRButton = mainActivity.findViewById<Button>(R.id.generateQRButton)
        var textCode = ""

        listIdTextCode.forEach { textView ->
            textCode += textView.text.toString()
        }
        generateQRButton.setOnClickListener {
            qrCodeDialog.show(textCode)
        }
    }
}