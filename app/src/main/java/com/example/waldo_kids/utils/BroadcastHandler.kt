package com.example.waldo_kids.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import android.widget.TextView
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.firebase.auth.FirebaseAuth

class BroadcastHandler(
    private val context: Context,
    private val firebaseAuth: FirebaseAuth,
    private val locationTextView: TextView
    ) {

    private val locationReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val latitude = intent?.getDoubleExtra("latitude", 0.0)
            val longitude = intent?.getDoubleExtra("longitude", 0.0)
            val batteryLevel = intent?.getIntExtra("batteryLevel", 0)

            val uid = firebaseAuth.currentUser?.uid
            Log.d("BroadcastHandler", "Received location: $latitude, $longitude, Battery: $batteryLevel%, ID: $uid" )
            locationTextView.text = "Lat: $latitude, Long: $longitude, Battery: $batteryLevel%"
        }
    }

    fun registerReceiver() {
        LocalBroadcastManager.getInstance(context)
            .registerReceiver(locationReceiver, IntentFilter("LOCATION_UPDATE"))
    }

    fun unregisterReceiver() {
        LocalBroadcastManager.getInstance(context).unregisterReceiver(locationReceiver)
    }
}