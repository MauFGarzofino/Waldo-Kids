package com.example.waldo_kids.Classes

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class PhonePermissions {
    companion object{
         fun checkAndRequestCallPhonePermission(activity: Activity) {
            if (ContextCompat.checkSelfPermission(activity, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    activity,
                    arrayOf(Manifest.permission.CALL_PHONE),
                    100
                )
            } else {
                //No hacer nada
            }
        }
    }
}