package com.example.waldo_kids.auth

import android.app.Activity
import android.content.Intent
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import com.example.waldo_kids.MainActivity
import com.example.waldo_kids.Models.Kid
import com.example.waldo_kids.Repository.KidRepository
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AuthenticationManager(
    private val activity: Activity,
    private val firebaseAuth: FirebaseAuth,
    private val googleSignInClient: GoogleSignInClient,
    private val kidRepository: KidRepository,
    private val onAuthSuccess: (Intent) -> Unit
) {
    companion object {
        private const val TAG = "AuthenticationManager"
    }

    fun signInWithGoogle(googleSignInLauncher: ActivityResultLauncher<Intent>) {
        val signInIntent = googleSignInClient.signInIntent
        googleSignInLauncher.launch(signInIntent)
    }

    fun handleSignInResult(account: GoogleSignInAccount) {
        val credential = GoogleAuthProvider.getCredential(account.idToken, null)
        firebaseAuth.signInWithCredential(credential).addOnCompleteListener(activity) { task ->
            if (task.isSuccessful) {
                createUserInBackend(account)
            } else {
                Log.w(TAG, "signInWithCredential:failure", task.exception)
            }
        }
    }

    private fun createUserInBackend(account: GoogleSignInAccount) {
        val currentUser = firebaseAuth.currentUser
        if (currentUser != null) {
            val kid = Kid(
                currentUser.uid,
                account.familyName ?: "",
                account.givenName ?: "",
                account.photoUrl.toString(),
                currentUser.phoneNumber ?: "",
                account.email ?: "",
                "kid"
            )
            kidRepository.createKid(kid).enqueue(object : Callback<Kid> {
                override fun onResponse(call: Call<Kid>, response: Response<Kid>) {
                    if (response.isSuccessful) {
                        val intent = Intent(activity, MainActivity::class.java)
                        response.body()?.token?.let { UserPreferencesManager.saveToken(activity, it) }
                        onAuthSuccess(intent)
                    } else {
                        Log.e(TAG, "Error en la respuesta: datos no enviados")
                    }
                }
                override fun onFailure(call: Call<Kid>, t: Throwable) {
                    Log.e(TAG, "Error al crear el usuario", t)
                }
            })
        }
    }
}
