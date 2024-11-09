package com.example.waldo_kids.Repository

import android.content.Context
import android.util.Log
import com.example.waldo_kids.Interfaces.ApiService
import com.example.waldo_kids.LocationData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LocationDataRepository(private val apiService: ApiService, private val context: Context) {
    fun sendDataLocation(locationData: LocationData) {
        val sharedPreferences = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
        val token = sharedPreferences.getString("jwt_token", null)

        if (token == null) {
            Log.e("LocationDataRepository", "No token found, unable to send location data.")
            return
        }

        val authHeader = "Bearer $token"
        Log.d("LocationDataRepository", "Sending data to server: $locationData with token: $authHeader")

        CoroutineScope(Dispatchers.IO).launch {
            apiService.sendLocation(locationData, authHeader).enqueue(object : Callback<LocationData> {
                override fun onResponse(call: Call<LocationData>, response: Response<LocationData>) {
                    if (response.isSuccessful) {
                        Log.e("Location sent to database", response.body().toString())
                    } else {
                        Log.e("Location not sent to database", "Error: ${response.code()} - ${response.message()}")
                    }
                }

                override fun onFailure(call: Call<LocationData>, t: Throwable) {
                    Log.e("Location Error", "Failed to send location data", t)
                }
            })
        }
    }
}