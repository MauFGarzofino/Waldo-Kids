package com.example.waldo_kids.Repository

import android.util.Log
import com.example.waldo_kids.Interfaces.ApiService
import com.example.waldo_kids.LocationData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LocationDataRepository(private val apiService: ApiService) {
    fun sendDataLocation(locationData: LocationData){
        CoroutineScope(Dispatchers.IO).launch {
            apiService.sendLocation(locationData).enqueue(object : Callback<LocationData> {
                override fun onResponse(call: Call<LocationData>, response: Response<LocationData>) {
                    if (response.isSuccessful) {
                        val locationData = response.body()
                        Log.e("Location sent to database", locationData.toString())
                    } else {
                        Log.e("Location don't sent to database", "some error to sent data")
                    }
                }
                override fun onFailure(p0: Call<LocationData>, p1: Throwable) {
                    TODO("Not yet implemented")
                }
            })
        }
    }
}