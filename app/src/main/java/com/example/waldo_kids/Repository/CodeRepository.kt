package com.example.waldo_kids.Repository

import android.content.Context
import com.example.waldo_kids.DTO.CreateCodeDTO
import com.example.waldo_kids.Interfaces.ApiService
import com.example.waldo_kids.Models.Code
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CodeRepository(private val apiService: ApiService, context: Context) : BaseRepository(context) {

    suspend fun getCodeById(id: String): Result<Code> {
        val token = getToken()
        return if (token != null) {
            try {
                // Realizar la llamada en el contexto de IO y devuelve el código dentro de un objeto Result
                withContext(Dispatchers.IO) {
                    val code = apiService.getLastCode(CreateCodeDTO(id), "Bearer $token")
                    Result.success(code)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        } else {
            Result.failure(Throwable("Token not found"))
        }
    }
}
