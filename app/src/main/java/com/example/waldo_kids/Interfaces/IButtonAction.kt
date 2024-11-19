package com.example.waldo_kids.Interfaces

import android.widget.TextView
import com.example.waldo_kids.MainActivity

interface IButtonAction {
    fun executeAction(listIdTextCode: ArrayList<TextView>)
}