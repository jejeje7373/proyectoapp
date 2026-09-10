package com.example.myapplication.model

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

object DownloadManagerHelper {

    suspend fun iniciarProcesoDescarga(
        context: Context,
        sourceUrl: String,
        formato: String,
        calidad: String = "high",
        onStatusUpdate: (String, Float) -> Unit
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            onStatusUpdate("Iniciando conversión en servidor...", 0.05f)

            val req = DownloadRequest(source_url = sourceUrl, format = formato.lowercase(), quality = calidad)
            val resp = RetrofitClient.fastApi.iniciarDescargaServidor(req)

            if (!resp.isSuccessful || resp.body() == null) {
                Log.e("FASTAPI_DEBUG", "Error iniciando descarga en servidor (${resp.code()})")
                onStatusUpdate("Error al iniciar conversión en servidor", 0f)
                return@withContext false
            }

            val downloadId = resp.body()!!.download_id
            Log.d("FASTAPI_DEBUG", "Descarga en servidor iniciada con ID: $downloadId")

            var completado = false
            var fileId: String? = null

            // Polling cada 1.5 segundos
            while (!completado) {
                delay(1500)
                val statusResp = RetrofitClient.fastApi.consultarEstadoDescarga(downloadId)
                if (statusResp.isSuccessful && statusResp.body() != null) {
                    val statusObj = statusResp.body()!!
                    val status = statusObj.status
                    val progress = statusObj.progress ?: 0.5f

                    Log.d("FASTAPI_DEBUG", "Estado de conversión: $status, Progreso: $progress")
                    onStatusUpdate("Procesando servidor: ${(progress * 100).toInt()}%", progress)

                    if (status == "completed") {
                        completado = true
                        fileId = statusObj.file_id
                    } else if (status == "failed") {
                        onStatusUpdate("Fallo la conversión en servidor", 0f)
                        return@withContext false
                    }
                }
            }

            if (!fileId.isNullOrEmpty()) {
                onStatusUpdate("Descargando archivo al celular...", 0.9f)
                descargarArchivoBinarioAlCelular(context, fileId)
                onStatusUpdate("¡Descarga completada con éxito!", 1.0f)
                return@withContext true
            }

            false
        } catch (e: Exception) {
            Log.e("FASTAPI_DEBUG", "Excepción en proceso de descarga: ${e.message}", e)
            onStatusUpdate("Error de red: ${e.message}", 0f)
            false
        }
    }

    fun limpiarNombreArchivo(rawName: String): String {
        var name = rawName
            .replace("^[a-f0-9]{8}_".toRegex(), "")
            .replace("^[a-f0-9]{8}-".toRegex(), "")
            .replace("yt_song_", "")
            .replace("fastapi_song_", "")
            .replace("song_full_", "")
            .replace("_", " ")

        val extension = when {
            rawName.endsWith(".mp3", ignoreCase = true) -> ".mp3"
            rawName.endsWith(".wav", ignoreCase = true) -> ".wav"
            rawName.endsWith(".flac", ignoreCase = true) -> ".flac"
            rawName.endsWith(".m4a", ignoreCase = true) -> ".m4a"
            rawName.endsWith(".aac", ignoreCase = true) -> ".aac"
            rawName.endsWith(".ogg", ignoreCase = true) -> ".ogg"
            else -> ""
        }

        name = name.substringBeforeLast(".")
            .replace("(?i)\\(official video\\)".toRegex(), "")
            .replace("(?i)\\(official music video\\)".toRegex(), "")
            .replace("(?i)\\(official audio\\)".toRegex(), "")
            .replace("(?i)\\(lyric video\\)".toRegex(), "")
            .replace("(?i)\\(audio\\)".toRegex(), "")
            .replace("(?i)\\[4k\\]".toRegex(), "")
            .replace("(?i)\\[hd\\]".toRegex(), "")
            .replace("(?i)\\[official video\\]".toRegex(), "")
            .replace("[^a-zA-Z0-9 áéíóúÁÉÍÓÚñÑ\\-\\(\\)]".toRegex(), " ")
            .replace("\\s+".toRegex(), " ")
            .trim()

        return if (extension.isNotEmpty()) "$name$extension" else name
    }

    private fun descargarArchivoBinarioAlCelular(context: Context, fileId: String) {
        val fileUrl = "${BASE_URL}download-file/$fileId"
        val nombreLimpio = limpiarNombreArchivo(fileId)
        Log.d("FASTAPI_DEBUG", "Iniciando Android DownloadManager para URL: $fileUrl con nombre limpio: $nombreLimpio")

        val request = DownloadManager.Request(Uri.parse(fileUrl))
            .setTitle(nombreLimpio)
            .setDescription("Descargando música a tu celular...")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_MUSIC, nombreLimpio)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(true)

        val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        downloadManager.enqueue(request)
    }
}
