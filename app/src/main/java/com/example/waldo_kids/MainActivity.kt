package com.example.waldo_kids

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.waldo_kids.API.REST
import com.example.waldo_kids.Classes.Code
import com.example.waldo_kids.Interfaces.ApiService
import com.example.waldo_kids.Repository.KidRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.squareup.picasso.Picasso

class MainActivity : AppCompatActivity() {

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 100
    }
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var locationTextView: TextView
    private lateinit var locationReceiver: BroadcastReceiver
    private lateinit var codeGenerated: ConstraintLayout
    private lateinit var kidRepository: KidRepository
    private lateinit var userName: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val intent = intent
        val idKid = intent.getStringExtra("idKid")
        val familyName = intent.getStringExtra("familyName")
        val givenName = intent.getStringExtra("givenName")
        val email = intent.getStringExtra("email")
        val photoUrl = intent.getStringExtra("photoUrl")
        Log.e("Imagen profile", photoUrl.toString() )

        kidRepository = KidRepository(REST.getRestEngine().create(ApiService::class.java))
        firebaseAuth = FirebaseAuth.getInstance()
        locationTextView = findViewById(R.id.locationTextView)
        codeGenerated = findViewById<ConstraintLayout>(R.id.codeGenerated)
        userName = findViewById(R.id.userName)

        userName.text = familyName.toString()+ " " + givenName.toString();
        Picasso.get()
            .load(photoUrl.toString())
            .placeholder(R.drawable.defaults)
            .error(R.drawable.error)
            .into(findViewById<ImageView>(R.id.imageProfile))



        kidRepository.getCodeById( idKid.toString(),  Code(codeGenerated, this))

        val logoutButton = findViewById<Button>(R.id.logoutButton)
        logoutButton.setOnClickListener {
            logout()
        }

        // TEST
        // Inicializar el BroadcastReceiver
        locationReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val latitude = intent?.getDoubleExtra("latitude", 0.0)
                val longitude = intent?.getDoubleExtra("longitude", 0.0)
                val batteryLevel = intent?.getIntExtra("batteryLevel", 0)

                locationTextView.text = "Lat: $latitude, Long: $longitude, Battery: $batteryLevel%"
            }
        }

        // Registrar el receptor
        registerReceiver(locationReceiver, IntentFilter("LOCATION_UPDATE"))
        // TEST

        // Iniciar el servicio de ubicación en primer plano
        val serviceIntent = Intent(this, LocationService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        } else {
            getLocation()
        }
    }
    //test
    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(locationReceiver)
    }
    //test

    private fun logout() {
        firebaseAuth.signOut()
        // Redirige al usuario a SignInActivity después del logout
        val intent = Intent(this, SignInActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish() // Finaliza MainActivity para evitar que el usuario regrese con el botón de retroceso
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                getLocation()
            } else {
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
