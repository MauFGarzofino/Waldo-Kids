package com.example.waldo_kids.Repository

import android.content.Context
import android.util.Log
import com.example.waldo_kids.Interfaces.ApiService
import com.example.waldo_kids.LocationData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LocationDataRepository(
    private val apiService: ApiService,
    context: Context
) : BaseRepository(context) {

    suspend fun sendDataLocation(locationData: LocationData): Result<LocationData> {
        val token = getToken()
        if (token == null) {
            Log.e("LocationDataRepository", "No token found, unable to send location data.")
            return Result.failure(Throwable("Token not found"))
        }

        val authHeader = "Bearer $token"
        return try {
            val response = apiService.sendLocation(locationData, authHeader)
            Log.d("LocationDataRepository", "Location sent successfully: $response")
            Result.success(response)
        } catch (e: Exception) {
            Log.e("LocationDataRepository", "Failed to send location data", e)
            Result.failure(e)
        }
    }
}
