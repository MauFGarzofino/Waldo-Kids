package com.example.waldo_kids

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.waldo_kids.API.Observer
import com.example.waldo_kids.API.REST
import com.example.waldo_kids.Classes.Code
import com.example.waldo_kids.Classes.QrCodeDialog
import com.example.waldo_kids.Interfaces.ApiService
import com.example.waldo_kids.Repository.CodeRepository
import com.example.waldo_kids.permission.PermissionsHandler
import com.example.waldo_kids.utils.BroadcastHandler
import com.example.waldo_kids.utils.UserProfileManager
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import io.reactivex.rxjava3.disposables.CompositeDisposable

class MainActivity : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var codeGenerated: ConstraintLayout
    private lateinit var codeRepository: CodeRepository
    private lateinit var permissionsHandler: PermissionsHandler
    private lateinit var userProfileManager: UserProfileManager
    private lateinit var broadcastHandler: BroadcastHandler
    private lateinit var recyclerView: RecyclerView
    private lateinit var disposable: CompositeDisposable
    private lateinit var observer : Observer

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializar componentes
        initFirebaseAuth()
        initGoogleSignIn()
        initRepositories()
        initViewComponents()
        setupButtons()
        fetchCodeForUser()

        // register broadcast receiver
        broadcastHandler.registerReceiver()
    }

    private fun initFirebaseAuth() {
        firebaseAuth = FirebaseAuth.getInstance()
    }

    private fun initGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private fun initRepositories() {
        val apiService = REST.getRestEngine().create(ApiService::class.java)
        codeRepository = CodeRepository(apiService, this)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun initViewComponents() {
        codeGenerated = findViewById(R.id.codeGenerated)
        userProfileManager = UserProfileManager(findViewById(R.id.userName), findViewById(R.id.imageProfile), firebaseAuth)
        userProfileManager.loadProfileImage()

        recyclerView = findViewById(R.id.recycleParents)
        recyclerView.layoutManager = LinearLayoutManager(this)

        disposable = CompositeDisposable()
        observer = Observer()
        permissionsHandler = PermissionsHandler(this)
        broadcastHandler = BroadcastHandler(this, firebaseAuth, findViewById(R.id.locationTextView))
        permissionsHandler.requestPermissionsIfNeeded {
            startLocationService()
        }
        observer.observeData(REST.getRestEngine().create(ApiService::class.java), this)
    }

    private fun setupButtons() {
        findViewById<Button>(R.id.logoutButton).setOnClickListener { logout() }
        findViewById<Button>(R.id.generateCodeButton).setOnClickListener { fetchCodeForUser() }
    }

    private fun fetchCodeForUser() {
        lifecycleScope.launch {
            val id = firebaseAuth.currentUser?.uid.toString()
            val result = codeRepository.getCodeById(id)
            result.onSuccess { code ->
                Code(codeGenerated, this@MainActivity).generateCode(code.code)
            }.onFailure { error ->
                Log.e("MainActivity", "Error fetching code", error)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun startLocationService() {
        val serviceIntent = Intent(this, LocationService::class.java)
        startForegroundService(serviceIntent)
    }

    private fun logout() {
        firebaseAuth.signOut()
        googleSignInClient.signOut().addOnCompleteListener(this) {
            clearToken()
            navigateToSignIn()
        }
    }

    private fun clearToken() {
        getSharedPreferences("auth", Context.MODE_PRIVATE)
            .edit()
            .remove("jwt_token")
            .apply()
    }

    private fun navigateToSignIn() {
        val intent = Intent(this, SignInActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        broadcastHandler.unregisterReceiver()
        disposable.clear()
    }
}