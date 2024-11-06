package com.example.waldo_kids.Interfaces

import com.example.waldo_kids.LocationData
import com.example.waldo_kids.Models.Code
import com.example.waldo_kids.Models.Kid
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {
    @POST("kids")
    fun createKid(@Body Kid: Kid): Call<Kid>

    @GET("kids/code/{id}")
    fun getCodeById(@Path("id") id : String?): Call<Code>

    @POST("data-locations")
    fun sendLocation(@Body locationData: LocationData) : Call<LocationData>
}