package com.example.waldo_kids.Repository

import android.content.Context
import android.util.Log
import com.example.waldo_kids.Interfaces.ApiService
import com.example.waldo_kids.LocationData
import com.example.waldo_kids.Models.Code
import com.example.waldo_kids.Models.Kid
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class KidRepository(private val apiService: ApiService, private val context: Context) {

    // Devuelve la llamada para que sea manejada en SignInActivity
    fun createKid(kid: Kid): Call<Kid> {
        return apiService.createKid(kid)
    }

    // Recupera el token almacenado en SharedPreferences
    private fun getToken(): String? {
        val sharedPreferences = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
        return sharedPreferences.getString("jwt_token", null)
    }
}