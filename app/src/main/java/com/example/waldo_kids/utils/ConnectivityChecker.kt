package com.example.waldo_kids.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class ConnectivityChecker(private val context: Context) {

    private val timeout: Int = 3000 // Configurable

    // Verifica si hay una conexión de red activa
    fun isNetworkAvailable(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork
        val networkCapabilities = connectivityManager.getNetworkCapabilities(network)
        return networkCapabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) ?: false
    }

    // Verifica si Internet es accesible (ping a Google)
    suspend fun isInternetAccessible(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val url = URL("https://www.google.com")
                val urlConnection = url.openConnection() as HttpURLConnection
                urlConnection.connectTimeout = timeout
                urlConnection.connect()
                val responseCode = urlConnection.responseCode
                Log.d("Connectivity", "Response code: $responseCode")
                responseCode == 200
            } catch (e: Exception) {
                Log.e("Connectivity", "Error checking internet accessibility: ${e.message}", e)
                false
            }
        }
    }

    // Lógica de reintentos
    suspend fun isInternetAccessibleWithRetry(retries: Int = 2): Boolean {
        repeat(retries) {
            if (isInternetAccessible()) return true
            delay(1000)
        }
        return false
    }
}
