package com.example.waldo_kids

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.example.waldo_kids.API.REST
import com.example.waldo_kids.Interfaces.ApiService
import com.example.waldo_kids.Repository.LocationDataRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LocationService() : Service() {

    private lateinit var locationManager: LocationManager
    private lateinit var locationDataRepository: LocationDataRepository
    private lateinit var firebaseAuth: FirebaseAuth

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService() // Iniciamos el servidor en primer plano
        }
        firebaseAuth = FirebaseAuth.getInstance()
        locationDataRepository = LocationDataRepository(
            REST.getRestEngine().create(ApiService::class.java),
            this
        )
        getLocation()
        return START_STICKY
    }

    private fun startForegroundService() {
        val channelId = "location_service_channel"
        val channelName = "Location Service"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationChannel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_LOW
            )
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(notificationChannel)
        }

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Tracking Location")
            .setContentText("Tracking your location in the background.")
            .setSmallIcon(R.drawable.error)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        startForeground(1, notification)
    }

    private fun getLocation() {
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        val locationListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                val latitude = location.latitude
                val longitude = location.longitude
                val batteryLevel = getBatteryLevel()
                Log.d("LocationService", "Location updated to Latitude: $latitude, Longitude: $longitude")
                sendLocationAndBatteryToServer(latitude, longitude, batteryLevel)
            }

            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                1000L, // Intervalo de actualización de 1 segundo
                1f,
                locationListener,
                Looper.getMainLooper()
            )
            locationManager.requestLocationUpdates(
                LocationManager.NETWORK_PROVIDER,
                1000L,
                1f,
                locationListener,
                Looper.getMainLooper()
            )
        } else {
            Log.e("LocationService", "Location permission not granted")
        }
    }

    private fun getBatteryLevel(): Int {
        val batteryManager = getSystemService(BATTERY_SERVICE) as BatteryManager
        return batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    }

    private fun sendLocationAndBatteryToServer(latitude: Double, longitude: Double, batteryLevel: Int) {
        val intent = Intent("LOCATION_UPDATE")
        intent.putExtra("latitude", latitude)
        intent.putExtra("longitude", longitude)
        intent.putExtra("batteryLevel", batteryLevel)

        Log.d("LocationService", "Sending location to server: Lat: $latitude, Long: $longitude, Battery: $batteryLevel%")

        // Llamada en una coroutine para la función suspendida
        CoroutineScope(Dispatchers.IO).launch {
            locationDataRepository.sendDataLocation(
                LocationData(firebaseAuth.currentUser?.uid.toString(), latitude, longitude, batteryLevel)
            )
        }

        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
