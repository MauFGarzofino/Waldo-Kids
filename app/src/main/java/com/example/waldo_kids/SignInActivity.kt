package com.example.waldo_kids

import android.content.Context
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
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SignInActivity : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var kidRepository: KidRepository

    companion object {
        private const val TAG = "GoogleSignIn"
        private const val PREFS_NAME = "com.example.waldo_kids"
        private const val FIRST_RUN_KEY = "first_run"
    }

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

        // Verificar si es la primera ejecución y cerrar sesión si es así
        if (isFirstRun()) {
            signOutFromGoogle() // Cerrar sesión en la primera instalación
        }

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

        kidRepository = KidRepository(REST.getRestEngine().create(ApiService::class.java), this)
    }

    private fun isFirstRun(): Boolean {
        val sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val isFirstRun = sharedPreferences.getBoolean(FIRST_RUN_KEY, true)
        if (isFirstRun) {
            sharedPreferences.edit().putBoolean(FIRST_RUN_KEY, false).apply()
        }
        return isFirstRun
    }

    private fun signInWithGoogle() {
        val signInIntent = googleSignInClient.signInIntent
        googleSignInLauncher.launch(signInIntent)
    }

    private fun signOutFromGoogle() {
        firebaseAuth.signOut()
        googleSignInClient.signOut().addOnCompleteListener {
            Log.d("SignInActivity", "Logged out from Google for first run setup")
        }
    }

    // Manejar el resultado del Sign-In con Google
    private fun handleSignInResult(task: Task<GoogleSignInAccount>) {
        try {
            val account = task.getResult(ApiException::class.java)!!
            Log.d(TAG, "firebaseAuthWithGoogle:" + firebaseAuth.currentUser?.uid)
            firebaseAuthWithGoogle(account)
        } catch (e: ApiException) {
            Log.w(TAG, "Google sign in failed", e)
        }
    }

    // Autenticarse en Firebase con el token de Google
    private fun firebaseAuthWithGoogle(account: GoogleSignInAccount) {
        Log.d(TAG, "JWT Token recibido: ${account.idToken}")
        val credential = GoogleAuthProvider.getCredential(account.idToken, null)
        firebaseAuth.signInWithCredential(credential).addOnCompleteListener(this) { task ->
            if (task.isSuccessful) {
                val intent = Intent(this, MainActivity::class.java)
                    .putExtra("idKid", firebaseAuth.currentUser?.uid.toString())

                Log.d(TAG, "UID usado ${firebaseAuth.currentUser?.uid.toString()}")
                // Llama a createKid y maneja la respuesta
                kidRepository.createKid(Kid(
                    firebaseAuth.currentUser?.uid.toString(),
                    account.familyName.toString(),
                    account.givenName.toString(),
                    account.photoUrl.toString(),
                    firebaseAuth.currentUser?.phoneNumber.toString(),
                    account.email.toString(),
                    "kid"
                )).enqueue(object : Callback<Kid> {
                    override fun onResponse(call: Call<Kid>, response: Response<Kid>) {
                        if (response.isSuccessful) {
                            val token = response.body()?.token
                            if (token != null) {
                                saveToken(token) // Guardar token en SharedPreferences
                            }
                            startActivity(intent)
                            finish()
                        } else {
                            Log.e(TAG, "Error en la respuesta: datos no enviados")
                        }
                    }

                    override fun onFailure(call: Call<Kid>, t: Throwable) {
                        Log.e(TAG, "Error al crear el usuario", t)
                    }
                })
            } else {
                Log.w(TAG, "signInWithCredential:failure", task.exception)
            }
        }
    }

    private fun saveToken(token: String) {
        val sharedPreferences = getSharedPreferences("auth", Context.MODE_PRIVATE)
        with(sharedPreferences.edit()) {
            putString("jwt_token", token)
            apply()
        }
    }

    override fun onStart() {
        super.onStart()
        if (firebaseAuth.currentUser != null) {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}
