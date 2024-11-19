package com.example.waldo_kids.Classes

import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.compose.ui.text.toUpperCase
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import com.example.waldo_kids.Interfaces.IButtonAction
import com.example.waldo_kids.MainActivity

class Code(val constrainLayout : ConstraintLayout, val mainActivity : MainActivity) {
    private var listTextCopyId : ArrayList<TextView> = ArrayList<TextView>()

    fun generateCode(code : String){
        for (i in 0 until code.length) {
            val textView = TextView(mainActivity)
            textView.id = View.generateViewId()
            textView.layoutParams = ConstraintLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            textView.text = code[i].toString().uppercase()
            textView.setTextColor(Color.parseColor("#003448"))
            textView.setBackgroundColor(Color.parseColor(("#ffffff")))
            textView.setTypeface(null, Typeface.BOLD)
            textView.textSize = 30f
            textView.layoutParams = ConstraintLayout.LayoutParams(80,ViewGroup.LayoutParams.WRAP_CONTENT)
            textView.gravity = Gravity.CENTER

            listTextCopyId.add(textView)
            constrainLayout.addView(textView)

            val constraintSet = ConstraintSet()
            constraintSet.clone(constrainLayout)

            if (i == 0) {
                constraintSet.connect(textView.id, ConstraintSet.LEFT, constrainLayout.id, ConstraintSet.LEFT, 32)
                constraintSet.connect(textView.id, ConstraintSet.TOP, constrainLayout.id, ConstraintSet.TOP, 32)
//                constraintSet.centerHorizontally(textView.id, constrainLayout.id)
            } else {
                constraintSet.connect(textView.id, ConstraintSet.LEFT, constrainLayout.getChildAt(i - 1).id, ConstraintSet.RIGHT, 16)
                constraintSet.connect(textView.id, ConstraintSet.TOP, constrainLayout.id, ConstraintSet.TOP, 32)
//                constraintSet.centerHorizontally(textView.id, constrainLayout.id)
            }
            executeButtons(CopyButton(mainActivity), listTextCopyId)
            executeButtons(GenerateQrButton(mainActivity), listTextCopyId)
            constraintSet.applyTo(constrainLayout)
        }
    }
    private fun executeButtons(buttonAction : IButtonAction, listText : ArrayList<TextView>){
        buttonAction.executeAction(listText)
    }
}