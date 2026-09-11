package com.example.myapplication.view.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.myapplication.view.components.BarraInferiorReproductor
import com.example.myapplication.view.components.SeccionHorizontalCanciones
import com.example.myapplication.viewmodel.SpotifyViewModel
import com.example.myapplication.viewmodel.UserViewModel

val ColorFondo = Color(0xFF050505)
val ColorCyan = Color(0xFF00E5FF)
val ColorBarraInferior = Color(0xFF1A262C)
val ColorMorado = Color(0xFFB388FF)

@Composable
fun HomeScreen(
    onNavigateToPlayer: () -> Unit,
    onNavigateToPlaylistDetail: (String) -> Unit,
    onNavigateToConverter: () -> Unit = {},
    onNavigateToPlaylists: () -> Unit = {},
    onNavigateToTetris: () -> Unit = {},
    onNavigateToGba: () -> Unit = {},
    viewModel: SpotifyViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onReautenticar: () -> Unit = {},
    userViewModel: UserViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val cancionesMeGusta = viewModel.cancionesMeGusta
    val cancionesRecientes = viewModel.cancionesRecientes
    val cancionesDescargadas = viewModel.cancionesDescargadas
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage
    val estaVacio = cancionesMeGusta.isEmpty() && cancionesRecientes.isEmpty() && cancionesDescargadas.isEmpty()
    val pistaActual = viewModel.pistaActual

    var pistaOpcionesHome by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<com.example.myapplication.model.Pista?>(null) }
    var mostrarSeleccionarPlaylistModalHome by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var mostrarZonaArcadeModal by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    val context = androidx.compose.ui.platform.LocalContext.current

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.cargarMusicaDescargada(context)
    }

    Scaffold(
        bottomBar = {
            BarraInferiorReproductor(
                pistaActual = pistaActual,
                estaReproduciendo = viewModel.estaReproduciendo,
                isSongLoading = viewModel.isSongLoading,
                onPlayPausaClick = { viewModel.alternarReproduccion(context) },
                onSiguienteClick = { viewModel.siguienteCancion(context) },
                onCloudClick = onNavigateToConverter,
                onMenuClick = onNavigateToPlaylists,
                onClick = onNavigateToPlayer
            )
        },
        containerColor = ColorFondo
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(top = 4.dp, bottom = 24.dp)
        ) {
            // Header Top Bar con Botón de Zona Arcade / Minijuegos
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.IconButton(onClick = { mostrarZonaArcadeModal = true }) {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = "jueguitos:3",
                        tint = ColorCyan,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            val serverStatus = viewModel.serverStatusText
            if (serverStatus != null && serverStatus != "Servidor activo") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1F1A00)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color(0xFFFFD700),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "⚡ $serverStatus...",
                            color = Color(0xFFFFD700),
                            fontSize = 12.sp,
                            fontFamily = com.example.myapplication.Mona12Font,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
            // Animación ASCII Hatsune Miku fija en la parte superior
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .padding(horizontal = 4.dp)
            ) {
                AndroidView(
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
                            android.webkit.WebView.setWebContentsDebuggingEnabled(true)

                            addJavascriptInterface(
                                object {
                                    @android.webkit.JavascriptInterface
                                    fun setDeviceId(deviceId: String) {
                                        android.util.Log.d("SPOTIFY_DEBUG", "Device ID del Web Player recibido: $deviceId")
                                        viewModel.webDeviceId = deviceId
                                    }
                                },
                                "AndroidBridge"
                            )

                            webViewClient = android.webkit.WebViewClient()
                            setBackgroundColor(android.graphics.Color.parseColor("#050505"))
                            loadUrl("file:///android_asset/index.html")
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    onRelease = { webView ->
                        webView.stopLoading()
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            val estaConectadoSpotify = viewModel.tokenActual.isNotEmpty()
            val modoLibre = viewModel.modoLibreActivo

            if (!estaConectadoSpotify && !modoLibre && !isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.desactivarModoLibre(context)
                                onReautenticar()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Conectar con Spotify", color = Color.White, fontFamily = com.example.myapplication.Mona12Font, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                        }

                        Button(
                            onClick = { viewModel.activarModoLibre(context) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2A2A)),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Modo Libre 🎵", color = Color.LightGray, fontFamily = com.example.myapplication.Mona12Font, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ColorCyan)
                }
            } else if (errorMessage != null && !modoLibre && estaVacio) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2B1212))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Estado de conexión:", color = Color.Red, fontWeight = FontWeight.Bold, fontFamily = com.example.myapplication.Mona12Font)
                            IconButton(onClick = { viewModel.setError(null) }) {
                                Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.Gray)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(errorMessage, color = Color.LightGray, fontFamily = com.example.myapplication.Mona12Font)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.desactivarModoLibre(context)
                                    onReautenticar()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Re-conectar", color = Color.White, fontFamily = com.example.myapplication.Mona12Font, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            Button(
                                onClick = { viewModel.activarModoLibre(context) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2A2A)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Modo Libre", color = Color.LightGray, fontFamily = com.example.myapplication.Mona12Font, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Sección 1: Escuchado Recientemente
            if (cancionesRecientes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                SeccionHorizontalCanciones(
                    titulo = "Escuchado Recientemente de tu spotify :3",
                    pistas = cancionesRecientes,
                    esCircular = true,
                    onItemClick = { pistaId ->
                        val pista = cancionesRecientes.find { it.id == pistaId }
                        if (pista != null) {
                            viewModel.reproducirPista(pista, context, listaOrigen = cancionesRecientes)
                        }
                    },
                    onItemLongClick = { pista -> pistaOpcionesHome = pista }
                )
            }

            // Sección 2: Tus Canciones Guardadas (Me Gusta)
            if (cancionesMeGusta.isNotEmpty()) {
                Spacer(modifier = Modifier.height(32.dp))
                SeccionHorizontalCanciones(
                    titulo = "Tus papu canciones del spotify:3 (Me Gusta)",
                    pistas = cancionesMeGusta,
                    esCircular = false,
                    onHeaderClick = { onNavigateToPlaylistDetail("me_gusta_playlist") },
                    onItemClick = { pistaId ->
                        val pista = cancionesMeGusta.find { it.id == pistaId }
                        if (pista != null) {
                            viewModel.reproducirPista(pista, context, listaOrigen = cancionesMeGusta)
                        }
                    },
                    onItemLongClick = { pista -> pistaOpcionesHome = pista }
                )
            }

            // Sección 3: Música Descargada
            if (cancionesDescargadas.isNotEmpty()) {
                Spacer(modifier = Modifier.height(32.dp))
                SeccionHorizontalCanciones(
                    titulo = "Música Descargadas mjejemej",
                    pistas = cancionesDescargadas,
                    esCircular = false,
                    onItemClick = { pistaId ->
                        val pista = cancionesDescargadas.find { it.id == pistaId }
                        if (pista != null) {
                            viewModel.reproducirPista(pista, context, listaOrigen = cancionesDescargadas)
                        }
                    },
                    onItemLongClick = { pista -> pistaOpcionesHome = pista }
                )
            }
        }

        // Modal Bottom Sheet Fluido de Opciones en HomeScreen
        if (pistaOpcionesHome != null) {
            com.example.myapplication.view.components.OpcionesCancionBottomSheet(
                pista = pistaOpcionesHome!!,
                customPlaylists = viewModel.customPlaylists,
                onDismiss = { pistaOpcionesHome = null },
                onAgregarASiguiente = { pista -> viewModel.agregarComoSiguienteEnFila(pista) },
                onGuardarEnPlaylist = { playlistId, pista -> viewModel.agregarCancionDescargadaAPlaylist(playlistId, pista) },
                onCambiarPortada = { trackId, url -> viewModel.cambiarPortadaCancionDescargada(trackId, url) },
                onCrearYGuardarPlaylist = { nombre, pista -> viewModel.crearYGuardarEnNuevaPlaylist(nombre, pista) }
            )
        }

        // Modal "Zona Arcade" / Minijuegos
        if (mostrarZonaArcadeModal) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { mostrarZonaArcadeModal = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SportsEsports, contentDescription = "Arcade", tint = ColorCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ZONA ARCADE / MINIJUEGOS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, fontFamily = com.example.myapplication.Mona12Font)
                    }
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Elige el minijuego que deseas jugar mientras escuchas tu música:", color = Color.LightGray, fontSize = 12.sp, fontFamily = com.example.myapplication.Mona12Font)

                        // Opción 1: Tetris Clásico
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF222B30))
                                .clickable {
                                    mostrarZonaArcadeModal = false
                                    onNavigateToTetris()
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🧱", fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Tetris Clásico", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = com.example.myapplication.Mona12Font)
                                Text("Con bombeo al ritmo de la música", color = Color.Gray, fontSize = 11.sp, fontFamily = com.example.myapplication.Mona12Font)
                            }
                        }

                        // Opción 2: Emulador Game Boy Advance (Nativo)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF222B30))
                                .clickable {
                                    mostrarZonaArcadeModal = false
                                    context.startActivity(android.content.Intent(context, com.example.myapplication.view.screen.GbaActivity::class.java))
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🎮", fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Emulador GBA (Game Boy Advance)", color = ColorCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = com.example.myapplication.Mona12Font)
                                Text("Carga tu juego (.gba) y juega en móvil", color = Color.Gray, fontSize = 11.sp, fontFamily = com.example.myapplication.Mona12Font)
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { mostrarZonaArcadeModal = false }) {
                        Text("CERRAR", color = Color.Gray, fontFamily = com.example.myapplication.Mona12Font)
                    }
                },
                containerColor = Color(0xFF181818),
                shape = RoundedCornerShape(16.dp)
            )
        }

        // Diálogo para elegir formato de descarga al celular
        val trackParaDescargar = viewModel.trackParaDescargarFormatos
        if (trackParaDescargar != null) {
            com.example.myapplication.view.components.FormatSelectionDialog(
                pista = trackParaDescargar,
                onDismiss = { viewModel.cerrarDialogoFormatos() },
                onConfirmDownload = { formato, calidad ->
                    viewModel.iniciarDescargaConFormato(context, trackParaDescargar, formato, calidad)
                }
            )
        }
    }
}
