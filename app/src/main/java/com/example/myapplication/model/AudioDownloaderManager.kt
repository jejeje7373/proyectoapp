package com.example.myapplication.model

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

object AudioDownloaderManager {

    suspend fun obtenerOBuscarAudioFile(context: Context, pista: Pista): File? = withContext(Dispatchers.IO) {
        // 1. Si la pista tiene una ruta de archivo local directa y válida
        if (!pista.previewUrl.isNullOrEmpty()) {
            val fileFromUrl = File(pista.previewUrl)
            if (fileFromUrl.exists() && fileFromUrl.length() > 0) {
                Log.d("SPOTIFY_DEBUG", "Archivo local existente detectado en previewUrl: ${fileFromUrl.absolutePath}")
                return@withContext fileFromUrl
            }
        }

        // 2. Si la pista tiene fileId definido, buscarlo en la carpeta pública de Música
        if (!pista.fileId.isNullOrEmpty()) {
            val musicDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_MUSIC)
            val fileInMusic = File(musicDir, pista.fileId)
            if (fileInMusic.exists() && fileInMusic.length() > 0) {
                Log.d("SPOTIFY_DEBUG", "Archivo detectado por fileId en carpeta Musica: ${fileInMusic.absolutePath}")
                return@withContext fileInMusic
            }
        }

        // 2. Si es una pista local ("local_") buscar el archivo en la caché o carpeta de Música
        if (pista.id.startsWith("local_")) {
            val cleanName = pista.id.replace("local_", "")
            val localInCache = File(context.cacheDir, cleanName)
            if (localInCache.exists() && localInCache.length() > 0) {
                return@withContext localInCache
            }

            val musicDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_MUSIC)
            val localInMusic = File(musicDir, cleanName)
            if (localInMusic.exists() && localInMusic.length() > 0) {
                return@withContext localInMusic
            }
        }

        val fileName = "fastapi_song_${pista.id.replace("[^a-zA-Z0-9]".toRegex(), "_")}.mp3"
        val cachedFile = File(context.cacheDir, fileName)

        if (cachedFile.exists() && cachedFile.length() > 50000) {
            Log.d("SPOTIFY_DEBUG", "Canción encontrada en memoria local: ${cachedFile.absolutePath}")
            return@withContext cachedFile
        }


        val audioUrl = buscarStreamDesdeFastApi(pista.artista, pista.titulo) ?: pista.previewUrl
        if (audioUrl.isNullOrEmpty()) {
            Log.e("SPOTIFY_DEBUG", "No se encontró enlace de audio en FastAPI para ${pista.titulo}")
            return@withContext null
        }

        try {
            Log.d("SPOTIFY_DEBUG", "Iniciando descarga de CANCIÓN COMPLETA desde FastAPI (${pista.titulo}): $audioUrl")
            val url = URL(audioUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.connect()

            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val inputStream = connection.inputStream
                val outputStream = FileOutputStream(cachedFile)
                val buffer = ByteArray(8192)
                var bytesRead: Int
                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                    outputStream.write(buffer, 0, bytesRead)
                }
                outputStream.flush()
                outputStream.close()
                inputStream.close()

                Log.d("SPOTIFY_DEBUG", "¡DESCARGA DESDE FASTAPI COMPLETADA EXITOSAMENTE!: ${cachedFile.length()} bytes")
                return@withContext cachedFile
            } else {
                Log.e("SPOTIFY_DEBUG", "Error descargando audio HTTP code: ${connection.responseCode}")
                null
            }
        } catch (e: Exception) {
            Log.e("SPOTIFY_DEBUG", "Excepción al descargar desde FastAPI: ${e.message}", e)
            if (cachedFile.exists()) {
                cachedFile.delete()
            }
            null
        }
    }

    private suspend fun buscarStreamDesdeFastApi(artista: String, titulo: String): String? {
        val queryText = "$artista $titulo"
        Log.d("SPOTIFY_DEBUG", "Consultando servidor FastAPI (192.168.0.33:8000) para: '$queryText'")

        return try {
            val searchReq = SearchRequest(query = queryText, limit = 1)
            val searchResp = RetrofitClient.fastApi.buscarCanciones(searchReq)

            if (searchResp.isSuccessful && !searchResp.body().isNullOrEmpty()) {
                val primerResultado = searchResp.body()!!.first()
                val sourceUrl = primerResultado.source_url

                val streamResp = RetrofitClient.fastApi.obtenerStreamDirecto(sourceUrl)
                if (streamResp.isSuccessful && streamResp.body() != null) {
                    val streamUrl = streamResp.body()!!.stream_url
                    Log.d("SPOTIFY_DEBUG", "Stream directo obtenido desde FastAPI: $streamUrl")
                    return streamUrl
                }
            }
            null
        } catch (e: Exception) {
            Log.e("SPOTIFY_DEBUG", "Error conectando al servidor FastAPI en 192.168.0.33:8000: ${e.message}")
            null
        }
    }
}
