package com.example.waldo_kids

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.waldo_kids.API.REST
import com.example.waldo_kids.Interfaces.ApiService
import com.example.waldo_kids.Repository.KidRepository
import com.example.waldo_kids.auth.AuthenticationManager
import com.example.waldo_kids.auth.UserPreferencesManager
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth

class SignInActivity : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var kidRepository: KidRepository
    private lateinit var authenticationManager: AuthenticationManager

    private lateinit var googleSignInLauncher: ActivityResultLauncher<Intent>

    companion object {
        private const val TAG = "SignInActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_in)

        initializeFirebaseAuth()
        initializeGoogleSignInClient()
        initializeRepository()
        initializeAuthenticationManager()

        if (UserPreferencesManager.isFirstRun(this)) {
            signOutFromGoogle()
        }

        setupGoogleSignInLauncher()
        findViewById<com.google.android.gms.common.SignInButton>(R.id.googleSignInButton).setOnClickListener {
            authenticationManager.signInWithGoogle(googleSignInLauncher)
        }
    }

    private fun initializeFirebaseAuth() {
        firebaseAuth = FirebaseAuth.getInstance()
    }

    private fun initializeGoogleSignInClient() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private fun initializeRepository() {
        val apiService = REST.getRestEngine().create(ApiService::class.java)
        kidRepository = KidRepository(apiService, this)
    }

    private fun initializeAuthenticationManager() {
        authenticationManager = AuthenticationManager(
            activity = this,
            firebaseAuth = firebaseAuth,
            googleSignInClient = googleSignInClient,
            kidRepository = kidRepository,
            onAuthSuccess = { intent ->
                startActivity(intent)
                finish()
            }
        )
    }

    private fun setupGoogleSignInLauncher() {
        googleSignInLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            handleSignInResult(task)
        }
    }

    private fun signOutFromGoogle() {
        firebaseAuth.signOut()
        googleSignInClient.signOut().addOnCompleteListener {
            Log.d(TAG, "Logged out from Google for first run setup")
        }
    }

    private fun handleSignInResult(task: Task<GoogleSignInAccount>) {
        try {
            val account = task.getResult(ApiException::class.java)
            account?.let { authenticationManager.handleSignInResult(it) }
        } catch (e: ApiException) {
            Log.w(TAG, "Google sign in failed", e)
        }
    }

    override fun onStart() {
        super.onStart()
        firebaseAuth.currentUser?.let {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}
