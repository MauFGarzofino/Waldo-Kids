package com.example.waldo_kids.Classes

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.example.waldo_kids.MainActivity
import com.example.waldo_kids.R

class CopyButton() {
    companion object{
        fun enableCopyButton(mainActivity: MainActivity, listIdTextCopy: ArrayList<TextView>){
            val buttonCopyText = mainActivity.findViewById<Button>(R.id.idButtonCopyCode)
            val clipboard = mainActivity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            var textCopy = ""

            listIdTextCopy.forEach { textView ->
                textCopy += textView.text.toString()
            }

            buttonCopyText.setOnClickListener {
                    val clip = ClipData.newPlainText("Texto copiado", textCopy)
                    clipboard.setPrimaryClip(clip)
                    Toast.makeText(mainActivity, "$textCopy copiado exitosamente", Toast.LENGTH_SHORT).show()
            }
        }
    }
}