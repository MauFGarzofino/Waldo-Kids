package com.example.waldo_kids

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.example.waldo_kids.API.REST
import com.example.waldo_kids.Classes.Code
import com.example.waldo_kids.Interfaces.ApiService
import com.example.waldo_kids.Repository.KidRepository
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.example.waldo_kids.permission.PermissionManager
import com.google.firebase.auth.FirebaseAuth
import com.squareup.picasso.Picasso

class MainActivity : AppCompatActivity() {

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 100
        private const val NOTIFICATION_PERMISSION_REQUEST_CODE = 101
    }

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var locationTextView: TextView
    private lateinit var locationReceiver: BroadcastReceiver
    private lateinit var codeGenerated: ConstraintLayout
    private lateinit var kidRepository: KidRepository
    private lateinit var userName: TextView
    private lateinit var listCodeTextId : ArrayList<Int>;

    private val permissionManager by lazy { PermissionManager(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val intent = intent

        kidRepository = KidRepository(REST.getRestEngine().create(ApiService::class.java))
        firebaseAuth = FirebaseAuth.getInstance()
        locationTextView = findViewById(R.id.locationTextView)
        codeGenerated = findViewById(R.id.codeGenerated)
        userName = findViewById(R.id.userName)

        userName.text = firebaseAuth.currentUser?.displayName.toString()
        Picasso.get()
            .load(firebaseAuth.currentUser?.photoUrl.toString())
            .placeholder(R.drawable.defaults)
            .error(R.drawable.error)
            .into(findViewById<ImageView>(R.id.imageProfile))

        kidRepository.getCodeById(firebaseAuth.currentUser?.uid.toString(), Code(codeGenerated, this))

        val logoutButton = findViewById<Button>(R.id.logoutButton)
        logoutButton.setOnClickListener {
            logout()
        }

        // Solicitar permisos de ubicación si es necesario
        requestPermissionsIfNeeded()

        // Inicializar el BroadcastReceiver para recibir actualizaciones de ubicación
        locationReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val idKid = firebaseAuth.currentUser?.uid.toString()
                val latitude = intent?.getDoubleExtra("latitude", 0.0)
                val longitude = intent?.getDoubleExtra("longitude", 0.0)
                val batteryLevel = intent?.getIntExtra("batteryLevel", 0)

                Log.d(
                    "MainActivity",
                    "Received location update: Lat: ,$idKid ,$latitude, Long: $longitude, Battery: $batteryLevel%"
                )
                locationTextView.text =
                    "Lat: $latitude, Long: $longitude, Battery: $batteryLevel%"
            }
        }

        // Registrar el receptor
        LocalBroadcastManager.getInstance(this)
            .registerReceiver(locationReceiver, IntentFilter("LOCATION_UPDATE"))
    }

    private fun requestPermissionsIfNeeded() {
        if (!permissionManager.hasLocationPermission()) {
            permissionManager.requestLocationPermission(this, LOCATION_PERMISSION_REQUEST_CODE)
        } else if (!permissionManager.hasNotificationPermission()) {
            permissionManager.requestNotificationPermission(this, NOTIFICATION_PERMISSION_REQUEST_CODE)
        } else {
            startLocationService()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            LOCATION_PERMISSION_REQUEST_CODE -> {
                if (permissionManager.hasLocationPermission()) {
                    if (!permissionManager.hasNotificationPermission()) {
                        permissionManager.requestNotificationPermission(this, NOTIFICATION_PERMISSION_REQUEST_CODE)
                    } else {
                        startLocationService()
                    }
                } else {
                    Log.e("MainActivity", "Location permission denied.")
                }
            }
            NOTIFICATION_PERMISSION_REQUEST_CODE -> {
                if (permissionManager.hasNotificationPermission()) {
                    startLocationService()
                } else {
                    Log.e("MainActivity", "Notification permission denied.")
                }
            }
        }
    }

    private fun startLocationService() {
        val serviceIntent = Intent(this, LocationService::class.java)
        startForegroundService(serviceIntent)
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
