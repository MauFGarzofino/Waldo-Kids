package com.example.waldo_kids.utils

import android.content.Context
import android.util.Log
import com.example.waldo_kids.DTO.ConnectionStatusDto
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ConnectionStatusCache(private val context: Context) {
    private val sharedPreferences = context.getSharedPreferences("connection_status_cache", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveConnectionStatus(connectionStatusDto: ConnectionStatusDto) {
        val currentCache = getConnectionStatusCache().toMutableList()
        if (currentCache.size >= 100) {
            Log.d("ConnectionStatusCache", "Limpiando caché al límite de 100 estados")
            currentCache.removeAt(0)
        }
        currentCache.add(connectionStatusDto)
        val json = gson.toJson(currentCache)
        sharedPreferences.edit().putString("connection_status_list", json).apply()
        Log.d("ConnectionStatusCache", "Estado guardado en caché: $connectionStatusDto")
    }

    fun getConnectionStatusCache(): List<ConnectionStatusDto> {
        val json = sharedPreferences.getString("connection_status_list", null)
        return if (json != null) {
            val type = object : TypeToken<List<ConnectionStatusDto>>() {}.type
            val cachedStatuses = gson.fromJson<List<ConnectionStatusDto>>(json, type)
            Log.d("ConnectionStatusCache", "Cargando caché con ${cachedStatuses.size} registros")
            cachedStatuses
        } else {
            Log.d("ConnectionStatusCache", "No hay registros en la caché")
            emptyList()
        }
    }

    fun clearCache() {
        sharedPreferences.edit().remove("connection_status_list").apply()
    }
}
