package com.example.waldo_kids

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.example.waldo_kids.API.REST
import com.example.waldo_kids.Classes.Code
import com.example.waldo_kids.Interfaces.ApiService
import com.example.waldo_kids.Repository.KidRepository
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.waldo_kids.API.Observer
import com.example.waldo_kids.Repository.CodeRepository
import com.example.waldo_kids.permission.PermissionManager
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.squareup.picasso.Picasso
import io.reactivex.rxjava3.disposables.CompositeDisposable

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
    private lateinit var codeRepository: CodeRepository
    private lateinit var userName: TextView
    private lateinit var observer : Observer
    private lateinit var disposable: CompositeDisposable
    private lateinit var recyclerView: RecyclerView

    private val permissionManager by lazy { PermissionManager(this) }
    private lateinit var googleSignInClient: GoogleSignInClient

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

       // kidRepository = KidRepository(REST.getRestEngine().create(ApiService::class.java), this)
        codeRepository = CodeRepository(REST.getRestEngine().create(ApiService::class.java), this)
        firebaseAuth = FirebaseAuth.getInstance()
        locationTextView = findViewById(R.id.locationTextView)
        codeGenerated = findViewById(R.id.codeGenerated)
        userName = findViewById(R.id.userName)
        observer = Observer()
        disposable = CompositeDisposable()
        recyclerView = findViewById(R.id.recycleParents)
        recyclerView.layoutManager = LinearLayoutManager(this)


        userName.text = firebaseAuth.currentUser?.displayName.toString()
        Picasso.get()
            .load(firebaseAuth.currentUser?.photoUrl.toString())
            .placeholder(R.drawable.defaults)
            .error(R.drawable.error)
            .into(findViewById<ImageView>(R.id.imageProfile))

        // cliente de Google Sign-In
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        //kidRepository.getCodeById(firebaseAuth.currentUser?.uid.toString(), Code(codeGenerated, this))
        codeRepository.getCodeById(firebaseAuth.currentUser?.uid.toString(), Code(codeGenerated, this))

        val logoutButton = findViewById<Button>(R.id.logoutButton)
        logoutButton.setOnClickListener {
            logout()
        }

        // Solicitar permisos de ubicación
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

        disposable.add(observer.observeData(REST.getRestEngine().create(ApiService::class.java), this))
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun requestPermissionsIfNeeded() {
        if (!permissionManager.hasLocationPermission()) {
            permissionManager.requestLocationPermission(this, LOCATION_PERMISSION_REQUEST_CODE)
        } else if (!permissionManager.hasNotificationPermission()) {
            permissionManager.requestNotificationPermission(this, NOTIFICATION_PERMISSION_REQUEST_CODE)
        } else {
            startLocationService()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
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

    @RequiresApi(Build.VERSION_CODES.O)
    private fun startLocationService() {
        val serviceIntent = Intent(this, LocationService::class.java)
        startForegroundService(serviceIntent)
    }

    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(this).unregisterReceiver(locationReceiver)
        disposable.clear()
    }

    private fun logout() {
        firebaseAuth.signOut()
        googleSignInClient.signOut().addOnCompleteListener(this) {
            // Eliminamos el token guardado
            val sharedPreferences = getSharedPreferences("auth", Context.MODE_PRIVATE)
            sharedPreferences.edit().remove("jwt_token").apply()

            // Redirige al usuario a la pantalla de inicio de sesión
            val intent = Intent(this, SignInActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }
}
