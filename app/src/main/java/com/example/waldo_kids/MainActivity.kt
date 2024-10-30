package com.example.waldo_kids

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.BatteryManager
import android.os.Bundle
import android.os.Looper
import android.util.Log
import android.view.Surface
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.waldo_kids.R

class MainActivity : AppCompatActivity() {

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Verificar permisos de ubicación
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        } else {
            // Si ya tiene permisos, obtener la ubicación
            getLocation()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                // Si se otorgan permisos, obtener la ubicación
                getLocation()
            } else {
                // Si no se otorgan, muestra un mensaje
                Log.e("MainActivity", "Location permission denied.")
            }
        }
    }

    private lateinit var locationManager: LocationManager

    private fun getLocation() {
        locationManager = getSystemService(LOCATION_SERVICE) as LocationManager

        // Verificar si el proveedor GPS o la red están habilitados
        val isGPSEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        val isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

        // Crear un listener para recibir actualizaciones de la ubicación
        val locationListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                // Obtener la ubicación
                val latitude = location.latitude
                val longitude = location.longitude

                // Obtener el nivel de batería
                val batteryLevel = getBatteryLevel()

                // Mostrar en logs la ubicación y nivel de batería
                Log.d("MainActivity", "Latitude: $latitude, Longitude: $longitude, Battery: $batteryLevel%")

                // Aquí puedes enviar los datos a Firebase o el backend que uses
                sendLocationAndBatteryToServer(latitude, longitude, batteryLevel)
            }

            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }

        // Verificar permisos antes de solicitar actualizaciones
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return
        }

        // Prioridad: Última ubicación conocida > Red > GPS
        if (isNetworkEnabled) {
            val lastKnownLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            if (lastKnownLocation != null) {
                locationListener.onLocationChanged(lastKnownLocation)
            } else {
                locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    10000L,  // 10 segundos (minTime)
                    5f,      // 5 metros (minDistance)
                    locationListener,
                    Looper.getMainLooper()
                )
            }
        } else if (isGPSEnabled) {
            val lastKnownLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            if (lastKnownLocation != null) {
                locationListener.onLocationChanged(lastKnownLocation)
            } else {
                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    400L, 1f,
                    locationListener, Looper.getMainLooper()
                )
            }
        }
    }

    private fun getBatteryLevel(): Int {
        val batteryManager = getSystemService(BATTERY_SERVICE) as BatteryManager
        return batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    }

    private fun sendLocationAndBatteryToServer(latitude: Double, longitude: Double, batteryLevel: Int) {
        // FirebaseDatabase.getInstance().getReference("locations").push().setValue(...)
    }
}
