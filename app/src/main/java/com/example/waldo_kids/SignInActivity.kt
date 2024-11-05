package com.example.waldo_kids

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.waldo_kids.API.REST
import com.example.waldo_kids.Interfaces.ApiService
import com.example.waldo_kids.Models.Kid
import com.example.waldo_kids.Repository.KidRepository
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Api
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create

class SignInActivity : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var kidRepository: KidRepository

    companion object {
        private const val TAG = "GoogleSignIn"
    }

    // Usaremos ActivityResultLauncher en lugar de startActivityForResult
    private lateinit var googleSignInLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_in)

        // Inicializando FirebaseAuth
        firebaseAuth = FirebaseAuth.getInstance()

        // Configuración de Google Sign-In
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.web_client_id))
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        // Inicializando el ActivityResultLauncher para Google Sign-In
        googleSignInLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            handleSignInResult(task)
        }

        // Botón de Google Sign-In
        val googleSignInButton = findViewById<com.google.android.gms.common.SignInButton>(R.id.googleSignInButton)
        googleSignInButton.setOnClickListener {
            signInWithGoogle()
        }

        kidRepository = KidRepository(REST.getRestEngine().create(ApiService::class.java))
    }

    // Iniciar el proceso de Google Sign-In usando ActivityResultLauncher
    private fun signInWithGoogle() {
        val signInIntent = googleSignInClient.signInIntent
        googleSignInLauncher.launch(signInIntent)
    }

    // Manejar el resultado del Sign-In con Google
    private fun handleSignInResult(task: Task<GoogleSignInAccount>) {
        try {1
            val account = task.getResult(ApiException::class.java)!!
            Log.d(TAG, "firebaseAuthWithGoogle:" + account.id)
            firebaseAuthWithGoogle(account.idToken!!, account)
            kidRepository.CreateKid( Kid(
                account.id.toString(),
                account.familyName.toString(),
                account.givenName.toString(),
                account.email.toString()
            ))

        } catch (e: ApiException) {
            Log.w(TAG, "Google sign in failed", e)
        }
    }

    // Autenticarse en Firebase con el token de Google
    private fun firebaseAuthWithGoogle(idToken: String, account: GoogleSignInAccount) {

        Log.d(TAG, "JWT Token recibido: $idToken")
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        firebaseAuth.signInWithCredential(credential).addOnCompleteListener(this) { task ->
            if (task.isSuccessful) {
                val intent = Intent(this, MainActivity::class.java)
                    .putExtra("idKid", account.id.toString())!!
                    .putExtra("familyName", account.familyName.toString())
                    .putExtra("givenName", account.givenName.toString())
                    .putExtra("email", account.email.toString())
                    .putExtra("photoUrl", account.photoUrl.toString())
                startActivity(intent)
                finish()
            } else {
                Log.w(TAG, "signInWithCredential:failure", task.exception)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // Si el usuario ya está autenticado, redirigir a MainActivity
        if (firebaseAuth.currentUser != null) {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}
