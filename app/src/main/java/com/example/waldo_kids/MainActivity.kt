package com.example.waldo_kids


import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.example.waldo_kids.location.LocationHandler
import com.example.waldo_kids.permission.PermissionManager
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 100
    }

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var locationTextView: TextView
    private lateinit var locationReceiver: BroadcastReceiver

    private val permissionManager by lazy { PermissionManager(this) }
    private val locationHandler by lazy { LocationHandler(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        firebaseAuth = FirebaseAuth.getInstance()
        locationTextView = findViewById(R.id.locationTextView)

        findViewById<Button>(R.id.logoutButton).setOnClickListener {
            logout()
        }

        // Solicitar permisos de ubicación si es necesario
        requestLocationPermissionIfNeeded()

        // Inicializar el BroadcastReceiver para recibir actualizaciones de ubicación
        locationReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val latitude = intent?.getDoubleExtra("latitude", 0.0)
                val longitude = intent?.getDoubleExtra("longitude", 0.0)
                val batteryLevel = intent?.getIntExtra("batteryLevel", 0)

                Log.d("MainActivity", "Received location update: Lat: $latitude, Long: $longitude, Battery: $batteryLevel%")
                locationTextView.text = "Lat: $latitude, Long: $longitude, Battery: $batteryLevel%"
            }
        }

        // Registrar el receptor
        LocalBroadcastManager.getInstance(this).registerReceiver(locationReceiver, IntentFilter("LOCATION_UPDATE"))
    }

    private fun requestLocationPermissionIfNeeded() {
        if (permissionManager.hasLocationPermission()) {
            locationHandler.initializeLocationUpdates()
        } else {
            permissionManager.requestLocationPermission(this, LOCATION_PERMISSION_REQUEST_CODE)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE && permissionManager.hasLocationPermission()) {
            locationHandler.initializeLocationUpdates()
        } else {
            Log.e("MainActivity", "Location permission denied.")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(this).unregisterReceiver(locationReceiver)
    }

    private fun logout() {
        firebaseAuth.signOut()
        val intent = Intent(this, SignInActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }
}