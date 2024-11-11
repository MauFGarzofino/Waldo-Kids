package com.example.waldo_kids.Repository

import android.content.Context
import android.util.Log
import com.example.waldo_kids.DTO.CreateCodeDTO
import com.example.waldo_kids.Interfaces.ApiService
import com.example.waldo_kids.Models.Code
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CodeRepository(private val apiService: ApiService, private val context: Context) {
    private fun getToken(): String? {
        val sharedPreferences = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
        return sharedPreferences.getString("jwt_token", null)
    }
    fun getCodeById(id: String?, coder: com.example.waldo_kids.Classes.Code) {
        val token = getToken()
        Log.e("TOKEN AUTH", "NTOKE ${token}")
        if (token == null) {
            Log.e("AuthError", "No se encontró el token JWT en SharedPreferences")
            return
        }
        CoroutineScope(Dispatchers.IO).launch {
            apiService.getLastCode(CreateCodeDTO(id.toString()), "Bearer $token").enqueue(object : Callback<Code> {
                override fun onResponse(call: Call<Code>, response: Response<Code>) {
                    if (response.isSuccessful) {
                        val code = response.body()
                        code?.let {
                            coder.generateCode(it.code)
                        }
                        Log.e("Code creado", code.toString())
                    } else {
                        Log.e("Code no creado y recibido", "Error en la respuesta del servidor: ${response.code()}")
                    }
                }
                override fun onFailure(call: Call<Code>, t: Throwable) {
                    Log.e("Error", "Error en la solicitud de código de vinculación", t)
                }
            })
        }
    }
}