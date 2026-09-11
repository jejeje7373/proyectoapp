package com.example.myapplication.view.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.Mona12Font
import com.example.myapplication.viewmodel.SpotifyViewModel

@Composable
fun PantallaConvertidor(
    viewModel: SpotifyViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val pistaActual = viewModel.pistaActual

    var urlOCancionInput by remember { mutableStateOf("") }
    var formatoSeleccionado by remember { mutableStateOf("mp3") }
    var calidadSeleccionada by remember { mutableStateOf("high") }

    var fuenteSeleccionada by remember { mutableStateOf("auto") }

    val fuentes = listOf(
        "auto" to "Auto 🔍",
        "soundcloud" to "SoundCloud 🧡",
        "youtube" to "YouTube 📺"
    )

    val formatos = listOf(
        "mp3" to "MP3 (.mp3)",
        "wav" to "WAV (.wav)",
        "flac" to "FLAC (.flac)",
        "m4a" to "M4A (.m4a)",
        "aac" to "AAC (.aac)",
        "ogg" to "OGG (.ogg)"
    )

    val calidades = listOf(
        "high" to "Alta Calidad (320kbps)",
        "medium" to "Media (192kbps)",
        "lossless" to "Sin Pérdida (Lossless)"
    )

    val estadoDescarga = viewModel.downloadStatusText
    val progresoDescarga = viewModel.downloadProgress

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Barra Superior
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = Color.Cyan
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "CONVERTIDOR DE MÚSICA",
                color = Color.White,
                fontFamily = Mona12Font,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Selección de Plataforma de Origen (SoundCloud / YouTube / Auto)
        Text(
            text = "Plataforma de Origen:",
            color = Color.Cyan,
            fontFamily = Mona12Font,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            fuentes.forEach { (key, label) ->
                val seleccionado = (fuenteSeleccionada == key)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (seleccionado) Color(0xFFFF5500) else Color(0xFF1A1A1A))
                        .clickable { fuenteSeleccionada = key },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (seleccionado) Color.White else Color.LightGray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        fontFamily = Mona12Font
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Campo de entrada de URL o Canción
        Text(
            text = "Ingresa Enlace o Nombre de Canción:",
            color = Color.Cyan,
            fontFamily = Mona12Font,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = urlOCancionInput,
            onValueChange = { urlOCancionInput = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Ej: https://soundcloud.com/... o https://youtube.com/...", color = Color.Gray, fontFamily = Mona12Font) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFFFF5500),
                unfocusedBorderColor = Color.DarkGray,
                focusedContainerColor = Color(0xFF121212),
                unfocusedContainerColor = Color(0xFF121212)
            ),
            singleLine = true
        )

        if (urlOCancionInput.contains("soundcloud.com", ignoreCase = true)) {
            Spacer(modifier = Modifier.height(6.dp))
            Text("🧡 Enlace de SoundCloud detectado", color = Color(0xFFFF5500), fontSize = 12.sp, fontFamily = Mona12Font)
        }

        // Botón pre-llenar con canción actual
        if (pistaActual != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1A262C))
                    .clickable {
                        urlOCancionInput = "${pistaActual.artista} - ${pistaActual.titulo}"
                    }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.MusicNote, contentDescription = "Pista", tint = Color.Cyan, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Usar canción actual: ${pistaActual.titulo}",
                    color = Color.LightGray,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Selección de Formato (.mp3, .wav, .flac, .m4a, .aac, .ogg)
        Text(
            text = "Selecciona el Formato de Salida:",
            color = Color.Cyan,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            formatos.chunked(2).forEach { fila ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    fila.forEach { (key, label) ->
                        val seleccionado = (formatoSeleccionado == key)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (seleccionado) Color(0xFF1DB954) else Color(0xFF1A1A1A))
                                .clickable { formatoSeleccionado = key },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (seleccionado) Color.White else Color.LightGray,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Selección de Calidad
        Text(
            text = "Calidad de Audio:",
            color = Color.Cyan,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            calidades.forEach { (key, label) ->
                val seleccionado = (calidadSeleccionada == key)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (seleccionado) Color(0xFF00E5FF) else Color(0xFF1A1A1A))
                        .clickable { calidadSeleccionada = key }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = label,
                        color = if (seleccionado) Color.Black else Color.LightGray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Botón Convertir y Descargar
        Button(
            onClick = {
                val inputLimpio = urlOCancionInput.trim()
                if (inputLimpio.isNotBlank()) {
                    val tituloPista = if (inputLimpio.contains("://")) {
                        inputLimpio.substringAfterLast("/").substringBefore("?")
                    } else {
                        inputLimpio
                    }
                    val pistaObj = com.example.myapplication.model.Pista(
                        id = "custom_${System.currentTimeMillis()}",
                        titulo = tituloPista,
                        artista = "Convertidor",
                        portadaUrl = "",
                        origen = com.example.myapplication.model.OrigenPista.SPOTIFY,
                        previewUrl = inputLimpio
                    )
                    viewModel.iniciarDescargaConFormato(context, pistaObj, formatoSeleccionado, calidadSeleccionada)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.CloudDownload, contentDescription = "Convertir", tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("CONVERTIR Y DESCARGAR AL CELULAR", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        // Card Estado de Progreso de Conversión / Descarga
        if (estadoDescarga != null) {
            Spacer(modifier = Modifier.height(24.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF121212)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Estado de Conversión:", color = Color.Cyan, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(estadoDescarga, color = Color.White, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progresoDescarga },
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF1DB954),
                        trackColor = Color.DarkGray
                    )
                }
            }
        }
    }
}
