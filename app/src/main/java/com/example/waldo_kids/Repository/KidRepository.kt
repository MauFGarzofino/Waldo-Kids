package com.example.waldo_kids.Repository

import android.util.Log
import com.example.waldo_kids.Interfaces.ApiService
import com.example.waldo_kids.LocationData
import com.example.waldo_kids.Models.Code
import com.example.waldo_kids.Models.Kid
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class KidRepository (private val apiService: ApiService) {

    fun CreateKid(kid: Kid){
        CoroutineScope(Dispatchers.IO).launch {
            apiService.createKid(kid).enqueue(object : Callback<Kid> {
                override fun onResponse(call: Call<Kid>, response: Response<Kid>) {
                    if (response.isSuccessful) {
                        Log.e("Send Data", "datos enviados")
                        val createdUser = response.body()
                    } else {
                        Log.e("Send Data", "datos no enviados")
                    }
                }
                override fun onFailure(call: Call<Kid>, t: Throwable) {
                }
            })
        }
    }
    fun getCodeById(id: String?, coder: com.example.waldo_kids.Classes.Code){
        CoroutineScope(Dispatchers.IO).launch {
            apiService.getCodeById(id).enqueue(object : Callback<Code> {

                override fun onResponse(call: Call<Code>, response: Response<Code>) {
                    if (response.isSuccessful) {
                        val code = response.body()

                        if (code != null) {
                            coder.generateCode(code.code)
                        };
                        Log.e("Code recibido", code.toString())
                    } else {
                        Log.e("Code no recibido", "codigo no recibido")
                    }
                }
                override fun onFailure(call: Call<Code>, t: Throwable) {

                }
            })
        }
    }
}