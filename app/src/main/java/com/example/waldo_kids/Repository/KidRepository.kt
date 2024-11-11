package com.example.waldo_kids.Repository

import android.content.Context
import com.example.waldo_kids.Interfaces.ApiService
import com.example.waldo_kids.Models.Kid
import retrofit2.Call

class KidRepository(private val apiService: ApiService, context: Context) : BaseRepository(context) {

    fun createKid(kid: Kid): Call<Kid> {
        return apiService.createKid(kid)
    }
}
