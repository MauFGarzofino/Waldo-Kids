package com.example.waldo_kids.Interfaces

import com.example.waldo_kids.LocationData
import com.example.waldo_kids.Models.Code
import com.example.waldo_kids.Models.Kid
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {
    @POST("users")
    fun createKid(@Body Kid: Kid): Call<Kid>

    @GET("users/code/{id}")
    fun getCodeById(
        @Path("id") id: String?,
        @Header("Authorization") authHeader: String
    ): Call<Code>

    @POST("data-locations")
    fun sendLocation(
        @Body locationData: LocationData,
        @Header("Authorization") authHeader: String
    ): Call<LocationData>
}