package com.example.waldo_kids.Interfaces

import com.example.waldo_kids.DTO.CreateCodeDTO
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

    @POST("data-locations")
    fun sendLocation(
        @Body locationData: LocationData,
        @Header("Authorization") authHeader: String
    ): Call<LocationData>

    @POST("codes")
    fun getLastCode(
        @Body createCodeDTO:CreateCodeDTO,
        @Header("Authorization") authHeader: String
    ): Call<Code>
}