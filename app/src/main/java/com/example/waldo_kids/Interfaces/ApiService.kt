package com.example.waldo_kids.Interfaces

import com.example.waldo_kids.DTO.ConnectionStatusDto
import com.example.waldo_kids.DTO.CreateCodeDTO
import com.example.waldo_kids.LocationData
import com.example.waldo_kids.Models.Code
import com.example.waldo_kids.Models.EnrollmentParent
import com.example.waldo_kids.Models.Kid
import io.reactivex.rxjava3.core.Observable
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
    suspend fun sendLocation(
        @Body locationData: LocationData,
        @Header("Authorization") authHeader: String
    ): LocationData

    @POST("codes")
    suspend fun getLastCode(
        @Body createCodeDTO: CreateCodeDTO,
        @Header("Authorization") authHeader: String
    ): Code

    @GET("enrollments-fathers/{id_Kid}")
    fun getAllParentsByIDKid(
        @Path("id_Kid") id_Kid: String,
        @Header("Authorization") authHeader: String?
    ): Observable<List<EnrollmentParent>>

    @POST("connection-status/update")
    fun updateConnectionStatus(
        @Body connectionStatusDto: ConnectionStatusDto,
        @Header("Authorization") authHeader: String
    ): Call<Void>
}