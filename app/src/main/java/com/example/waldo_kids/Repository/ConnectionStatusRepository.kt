package com.example.waldo_kids.Repository

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.content.Context
import android.util.Log
import com.example.waldo_kids.DTO.ConnectionStatusDto
import com.example.waldo_kids.Interfaces.ApiService

class ConnectionStatusRepository(
    private val apiService: ApiService,
    context: Context
) : BaseRepository(context) {

    fun updateConnectionStatus(connectionStatusDto: ConnectionStatusDto) {
        val token = getToken()
        if (token == null) {
            Log.e("ConnectionStatusRepository", "Error: No se encontró el token")
            return
        }

        apiService.updateConnectionStatus(connectionStatusDto, "Bearer $token").enqueue(object : Callback<Void> {
            override fun onResponse(call: Call<Void>, response: Response<Void>) {
                if (response.isSuccessful) {
                    Log.d("ConnectionStatusRepository", "Estado actualizado correctamente")
                } else {
                    Log.e("ConnectionStatusRepository", "Error en la actualización: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<Void>, t: Throwable) {
                Log.e("ConnectionStatusRepository", "Error de conexión", t)
            }
        })
    }
}