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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.myapplication.Mona12Font
import com.example.myapplication.model.ExoPlayerManager
import com.example.myapplication.viewmodel.ModoBucle
import com.example.myapplication.viewmodel.SpotifyViewModel
import kotlinx.coroutines.delay

@Composable
fun ReproductorScreen(
    viewModel: SpotifyViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onBack: () -> Unit = {}
) {
    val pista = viewModel.pistaActual
    val estaReproduciendo = viewModel.estaReproduciendo
    val esAleatorio = viewModel.esAleatorio
    val modoBucle = viewModel.modoBucle
    val context = androidx.compose.ui.platform.LocalContext.current

    // Sincronización en tiempo real del progreso de la canción
    var posicionActual by remember { mutableLongStateOf(0L) }
    var duracionTotal by remember { mutableLongStateOf(1L) }
    var isDraggingSlider by remember { mutableStateOf(false) }
    var dragPositionProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(estaReproduciendo, pista) {
        while (true) {
            if (!isDraggingSlider) {
                posicionActual = ExoPlayerManager.getPosicionActual(context)
                duracionTotal = ExoPlayerManager.getDuracionTotal(context)
            }
            delay(500)
        }
    }

    val sliderProgress = if (isDraggingSlider) dragPositionProgress else (posicionActual.toFloat() / duracionTotal.toFloat()).coerceIn(0f, 1f)

    fun formatMs(ms: Long): String {
        val totalSeconds = ms / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    var mostrarFilaReproduccion by remember { mutableStateOf(false) }
    val filaPistas = viewModel.cancionesPlaylist.ifEmpty { viewModel.cancionesMeGusta }

    var mostrarMenuFormato by remember { mutableStateOf(false) }
    val formatoActual = viewModel.formatoPreferido.uppercase()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = Color.Cyan
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "REPRODUCTOR",
                    color = Color.LightGray,
                    fontFamily = Mona12Font,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))

                val esCancionLocal = pista?.id?.startsWith("local_") == true || pista?.id?.startsWith("backend_tr_") == true
                val formatoFijoLocal = if (pista?.previewUrl?.endsWith(".wav", ignoreCase = true) == true || pista?.artista?.contains("WAV", ignoreCase = true) == true) "WAV" else "MP3"

                if (esCancionLocal) {
                    // Canción ya descargada: Muestra su formato fijo en etiqueta gris fija
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF181818))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "FORMATO: $formatoFijoLocal",
                            color = Color.Gray,
                            fontFamily = Mona12Font,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    // Canción de Spotify: Selector Dropdown interactivo para descargas
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF1F2A30))
                                .clickable { mostrarMenuFormato = true }
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "FORMATO: $formatoActual ▾",
                                color = Color.Cyan,
                                fontFamily = Mona12Font,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        androidx.compose.material3.DropdownMenu(
                            expanded = mostrarMenuFormato,
                            onDismissRequest = { mostrarMenuFormato = false },
                            modifier = Modifier.background(Color(0xFF1E1E1E))
                        ) {
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text("MP3 (.mp3 - Comprimido)", color = if (formatoActual == "MP3") Color.Cyan else Color.White, fontFamily = Mona12Font, fontSize = 12.sp) },
                                onClick = {
                                    viewModel.guardarFormatoPreferido(context, "mp3")
                                    mostrarMenuFormato = false
                                }
                            )
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text("WAV (.wav - Sin Pérdida)", color = if (formatoActual == "WAV") Color.Cyan else Color.White, fontFamily = Mona12Font, fontSize = 12.sp) },
                                onClick = {
                                    viewModel.guardarFormatoPreferido(context, "wav")
                                    mostrarMenuFormato = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Botón 3 rectángulos para ver la Fila de Reproducción
            IconButton(
                onClick = { mostrarFilaReproduccion = true },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.QueueMusic,
                    contentDescription = "Fila de Reproducción",
                    tint = Color.Cyan
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Portada  (240.dp)
        val portadaUrlAMostrar = pista?.portadaUrl?.takeIf { it.isNotEmpty() } ?: com.example.myapplication.viewmodel.DEFAULT_COVER_URL
        Box(
            modifier = Modifier
                .size(240.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.DarkGray)
        ) {
            AsyncImage(
                model = portadaUrlAMostrar,
                contentDescription = pista?.titulo ?: "Portada",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(70.dp))

        // Animación Teto ASCII WebView en Fondo Negro Puro cargando Nombre de Canción y Artista
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black)
        ) {
            androidx.compose.ui.viewinterop.AndroidView(
                factory = { ctx ->
                    android.webkit.WebView(ctx).apply {
                        layoutParams = android.view.ViewGroup.LayoutParams(
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.allowFileAccess = true
                        settings.allowFileAccessFromFileURLs = true
                        settings.allowUniversalAccessFromFileURLs = true
                        webViewClient = object : android.webkit.WebViewClient() {
                            override fun onPageFinished(view: android.webkit.WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                val currentTitle = pista?.titulo ?: viewModel.pistaActual?.titulo ?: "MUSICA"
                                val safeTitle = currentTitle.replace("'", "\\'")
                                view?.evaluateJavascript(
                                    "if(window.updateSongTitle) { window.updateSongTitle('$safeTitle'); }",
                                    null
                                )
                            }
                        }
                        setBackgroundColor(android.graphics.Color.BLACK)
                        loadUrl("file:///android_asset/indexteto.html")
                    }
                },
                update = { webView ->
                    val songTitle = pista?.titulo ?: viewModel.pistaActual?.titulo ?: "MUSICA"
                    val safeTitle = songTitle.replace("'", "\\'")
                    webView.evaluateJavascript(
                        "if(window.updateSongTitle) { window.updateSongTitle('$safeTitle'); }",
                        null
                    )
                },
                onRelease = { webView ->
                    webView.stopLoading()
                    webView.destroy()
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(120.dp))

        // Barra de progreso y tiempos sincronizados
        Column(modifier = Modifier.fillMaxWidth()) {
            Slider(
                value = sliderProgress,
                onValueChange = { newProgress ->
                    isDraggingSlider = true
                    dragPositionProgress = newProgress
                },
                onValueChangeFinished = {
                    val targetMs = (dragPositionProgress * duracionTotal).toLong()
                    ExoPlayerManager.seekTo(context, targetMs)
                    posicionActual = targetMs
                    isDraggingSlider = false
                },
                modifier = Modifier.fillMaxWidth(),
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF1DB954),
                    activeTrackColor = Color(0xFF1DB954),
                    inactiveTrackColor = Color.DarkGray
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatMs(posicionActual),
                    color = Color.LightGray,
                    fontFamily = Mona12Font,
                    fontSize = 12.sp
                )
                Text(
                    text = formatMs(duracionTotal),
                    color = Color.LightGray,
                    fontFamily = Mona12Font,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Controles de Reproducción posicionados más abajo
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Botón Aleatorio
            IconButton(onClick = { viewModel.alternarAleatorio() }) {
                Icon(
                    imageVector = Icons.Default.Shuffle,
                    contentDescription = "Aleatorio",
                    tint = if (esAleatorio) Color(0xFF1DB954) else Color.Gray,
                    modifier = Modifier.size(60.dp)
                )
            }

            // Botón Retroceder / Anterior
            IconButton(onClick = { viewModel.anteriorCancion(context) }) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = "Anterior",
                    tint = Color.White,
                    modifier = Modifier.size(60.dp)
                )
            }

            // Botón Play / Pausa + Círculo de Carga Sincronizado
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (viewModel.isSongLoading) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(60.dp),
                        color = Color.Cyan,
                        strokeWidth = 3.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }

                IconButton(
                    onClick = { viewModel.alternarReproduccion(context) },
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.Cyan)
                ) {
                    Icon(
                        imageVector = if (estaReproduciendo) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (estaReproduciendo) "Pausa" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(60.dp)
                    )
                }
            }

            // Botón Avanzar / Siguiente
            IconButton(onClick = { viewModel.siguienteCancion(context) }) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Siguiente",
                    tint = Color.White,
                    modifier = Modifier.size(60.dp)
                )
            }

            // Botón Bucle / Repetir
            IconButton(onClick = { viewModel.alternarBucle(context) }) {
                Icon(
                    imageVector = if (modoBucle == ModoBucle.CANCION) Icons.Default.RepeatOne else Icons.Default.Repeat,
                    contentDescription = "Repetir",
                    tint = if (modoBucle != ModoBucle.OFF) Color(0xFF1DB954) else Color.Gray,
                    modifier = Modifier.size(60.dp)
                )
            }
        }
    }

    // Modal Fila de Reproducción (3 Rectángulos)
    if (mostrarFilaReproduccion) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { mostrarFilaReproduccion = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("FILA DE REPRODUCCIÓN", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, fontFamily = Mona12Font)
                    Text("${filaPistas.size} temas", color = Color.Cyan, fontSize = 12.sp, fontFamily = Mona12Font)
                }
            },
            text = {
                if (filaPistas.isEmpty()) {
                    Text("No hay canciones en la fila de reproducción.", color = Color.Gray, fontSize = 13.sp, fontFamily = Mona12Font)
                } else {
                    androidx.compose.foundation.lazy.LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filaPistas.size) { index ->
                            val track = filaPistas[index]
                            val esLaPistaActual = (track.id == pista?.id)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (esLaPistaActual) Color(0xFF1DB954).copy(alpha = 0.25f)
                                        else Color(0xFF141414)
                                    )
                                    .clickable {
                                        viewModel.reproducirPista(track, context)
                                        mostrarFilaReproduccion = false
                                    }
                                    .padding(vertical = 10.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (esLaPistaActual) "▶" else "${index + 1}",
                                    color = if (esLaPistaActual) Color(0xFF1DB954) else Color.Gray,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = Mona12Font,
                                    modifier = Modifier.width(28.dp)
                                )

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = track.titulo,
                                            color = if (esLaPistaActual) Color(0xFF1DB954) else Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            fontFamily = Mona12Font,
                                            maxLines = 1,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (esLaPistaActual) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "• SONANDO AHORA",
                                                color = Color.Cyan,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = Mona12Font
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = track.artista,
                                        color = Color.Gray,
                                        fontSize = 11.sp,
                                        fontFamily = Mona12Font,
                                        maxLines = 1
                                    )
                                }

                                if (esLaPistaActual) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Sonando",
                                        tint = Color(0xFF1DB954),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { mostrarFilaReproduccion = false }) {
                    Text("CERRAR", color = Color.Gray, fontFamily = Mona12Font)
                }
            },
            containerColor = Color(0xFF1A1A1A),
            shape = RoundedCornerShape(16.dp)
        )
    }
}
