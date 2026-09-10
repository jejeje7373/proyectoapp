package com.example.myapplication.model

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

object ServerWakeUpManager {

    private const val HEALTH_URL = "${BASE_URL}health"
    private const val LAMBDA_WAKEUP_URL = "https://zdnm3i4yddior67nlwgx533aju0ydroj.lambda-url.us-east-2.on.aws/"

    private val pingClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .writeTimeout(6, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val wakeUpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    suspend fun asegurarServidorActivo(
        onStatusUpdate: ((String) -> Unit)? = null
    ): Boolean = withContext(Dispatchers.IO) {
        Log.d("SERVER_WAKEUP", "Iniciando verificación de estado del servidor en $HEALTH_URL")

        if (probarHealthCheck()) {
            Log.d("SERVER_WAKEUP", "El servidor ya se encuentra activo (200 OK).")
            withContext(Dispatchers.Main) {
                onStatusUpdate?.invoke("Servidor activo")
            }
            return@withContext true
        }

        Log.w("SERVER_WAKEUP", "Servidor no responde. Enviando petición Wake-Up a AWS Lambda...")
        withContext(Dispatchers.Main) {
            onStatusUpdate?.invoke("Despertando servidor...")
        }

        dispararLambdaWakeUp()

        val maxIntentos = 8
        for (intento in 1..maxIntentos) {
            delay(3500)
            Log.d("SERVER_WAKEUP", "Reintento de conexión #$intento de $maxIntentos...")
            withContext(Dispatchers.Main) {
                onStatusUpdate?.invoke("Conectando con servidor (intento $intento/$maxIntentos)...")
            }

            if (probarHealthCheck()) {
                Log.d("SERVER_WAKEUP", "¡Servidor despertado y activo exitosamente en intento #$intento!")
                withContext(Dispatchers.Main) {
                    onStatusUpdate?.invoke("Servidor conectado")
                }
                delay(1500)
                withContext(Dispatchers.Main) {
                    onStatusUpdate?.invoke("Servidor activo")
                }
                return@withContext true
            }
        }

        Log.e("SERVER_WAKEUP", "No se pudo conectar con el servidor tras $maxIntentos intentos.")
        withContext(Dispatchers.Main) {
            onStatusUpdate?.invoke("Error al conectar servidor")
        }
        return@withContext false
    }

    private fun probarHealthCheck(): Boolean {
        val urlsAProbar = listOf(
            HEALTH_URL,
            "${BASE_URL}health/",
            BASE_URL,
            "https://appmusica.duckdns.org/health"
        )

        for (url in urlsAProbar) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .get()
                    .build()
                val response = pingClient.newCall(request).execute()
                val code = response.code
                response.close()
                if (code in 200..399) {
                    Log.d("SERVER_WAKEUP", "Health Check exitoso en $url (code: $code)")
                    return true
                }
            } catch (e: Exception) {
                Log.w("SERVER_WAKEUP", "Health Check falló en $url: ${e.message}")
            }
        }
        return false
    }

    private fun dispararLambdaWakeUp() {
        try {
            val request = Request.Builder()
                .url(LAMBDA_WAKEUP_URL)
                .get()
                .build()
            val response = wakeUpClient.newCall(request).execute()
            Log.d("SERVER_WAKEUP", "Respuesta de AWS Lambda Wake-Up: code=${response.code}")
            response.close()
        } catch (e: Exception) {
            Log.e("SERVER_WAKEUP", "Excepción enviando petición a Lambda Wake-Up: ${e.message}", e)
        }
    }
}
