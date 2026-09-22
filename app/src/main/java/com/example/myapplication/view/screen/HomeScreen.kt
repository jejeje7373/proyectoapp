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
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.myapplication.view.components.BarraInferiorReproductor
import com.example.myapplication.view.components.NetworkAlertDialog
import com.example.myapplication.view.components.SeccionHorizontalCanciones
import com.example.myapplication.view.components.SeccionHorizontalPlaylists
import com.example.myapplication.view.components.SongOptionsPopover
import com.example.myapplication.viewmodel.SpotifyViewModel
import com.example.myapplication.viewmodel.UserViewModel

val ColorFondo = Color(0xFF050505)
val ColorCyan = Color(0xFF00E5FF)
val ColorBarraInferior = Color(0xFF0D0D0D)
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
    val pistaActual = viewModel.pistaActual

    var pistaOpcionesHome by remember { mutableStateOf<com.example.myapplication.model.Pista?>(null) }
    var mostrarZonaArcadeModal by remember { mutableStateOf(false) }
    var mostrarErrorDialog by remember { mutableStateOf(false) }

    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.cargarMusicaDescargada(context)
    }

    LaunchedEffect(errorMessage) {
        mostrarErrorDialog = errorMessage != null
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
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 4.dp, bottom = 24.dp)
            ) {
                // Header con botón de Zona Arcade
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { mostrarZonaArcadeModal = true }) {
                        Icon(
                            imageVector = Icons.Default.SportsEsports,
                            contentDescription = "Zona Arcade",
                            tint = ColorCyan,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Estado del servidor / EC2
                val serverStatus = viewModel.serverStatus
                if (serverStatus.isNotEmpty() && serverStatus != "ONLINE") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚡ $serverStatus...",
                            color = Color(0xFFFFD700),
                            fontSize = 12.sp,
                            fontFamily = com.example.myapplication.Mona12Font,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                // ==========================================
                // Animación ASCII Hatsune Miku + Web Player
                // ==========================================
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
                                            android.util.Log.d("SPOTIFY_DEBUG", "Device ID recibido: $deviceId")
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

                // Botón reconectar / modo libre si no está conectado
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
                                    .height(44.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    "Re-conectar Spotify",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = com.example.myapplication.Mona12Font
                                )
                            }
                            Button(
                                onClick = { viewModel.activarModoLibre(context) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF222222)),
                                modifier = Modifier
                                    .weight(0.8f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    "Modo Libre",
                                    color = Color.LightGray,
                                    fontSize = 12.sp,
                                    fontFamily = com.example.myapplication.Mona12Font
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }


                // Sección: Tus Playlists Creadas (Aparece automáticamente cuando se crea una)
                val customPlaylists = viewModel.customPlaylists
                if (customPlaylists.isNotEmpty()) {
                    SeccionHorizontalPlaylists(
                        titulo = "Tus Playlists",
                        playlists = customPlaylists,
                        onHeaderClick = onNavigateToPlaylists,
                        onItemClick = { playlistId ->
                            onNavigateToPlaylistDetail(playlistId)
                        }
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = Color.White.copy(alpha = 0.05f)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }
                // Sección 1: Canciones Recientes
                if (cancionesRecientes.isNotEmpty()) {
                    SeccionHorizontalCanciones(
                        titulo = "Reproducidas recientemente",
                        pistas = cancionesRecientes,
                        esCircular = false,
                        onHeaderClick = { onNavigateToPlaylistDetail("me_gusta_playlist") },
                        onItemClick = { pistaId ->
                            val pista = cancionesRecientes.find { it.id == pistaId }
                            if (pista != null) {
                                viewModel.reproducirPista(pista, context, listaOrigen = cancionesRecientes)
                            }
                        },
                        onItemLongClick = { pista -> pistaOpcionesHome = pista }
                    )
                }

                // Sección 2: Canciones de Me Gusta
                if (cancionesMeGusta.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = Color.White.copy(alpha = 0.05f)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    SeccionHorizontalCanciones(
                        titulo = "Me gusta · Spotify",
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
                    Spacer(modifier = Modifier.height(24.dp))
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = Color.White.copy(alpha = 0.05f)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    SeccionHorizontalCanciones(
                        titulo = "Música descargada",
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

            // Modal Zona Arcade
            if (mostrarZonaArcadeModal) {
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { mostrarZonaArcadeModal = false },
                    title = {
                        Text(
                            "Minijuegos",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            fontFamily = com.example.myapplication.Mona12Font
                        )
                    },
                    text = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF141414))
                                    .clickable {
                                        mostrarZonaArcadeModal = false
                                        onNavigateToTetris()
                                    }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("🧱", fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Tetris Clásico", color = Color.White, fontWeight = FontWeight.Medium, fontSize = 13.sp, fontFamily = com.example.myapplication.Mona12Font)
                                    Text("Al ritmo de la música", color = Color(0xFF777777), fontSize = 11.sp, fontFamily = com.example.myapplication.Mona12Font)
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF141414))
                                    .clickable {
                                        mostrarZonaArcadeModal = false
                                        context.startActivity(android.content.Intent(context, com.example.myapplication.view.screen.GbaActivity::class.java))
                                    }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("🎮", fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Emulador GBA", color = ColorCyan, fontWeight = FontWeight.Medium, fontSize = 13.sp, fontFamily = com.example.myapplication.Mona12Font)
                                    Text("Cargá tu juego .gba con trucos", color = Color(0xFF777777), fontSize = 11.sp, fontFamily = com.example.myapplication.Mona12Font)
                                }
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = {
                        TextButton(onClick = { mostrarZonaArcadeModal = false }) {
                            Text("Cerrar", color = Color(0xFF777777), fontFamily = com.example.myapplication.Mona12Font)
                        }
                    },
                    containerColor = Color(0xFF101010),
                    shape = RoundedCornerShape(16.dp)
                )
            }

            // FormatSelectionDialog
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

            // SongOptionsPopover (Minimalista)
            if (pistaOpcionesHome != null) {
                SongOptionsPopover(
                    pista = pistaOpcionesHome!!,
                    customPlaylists = viewModel.customPlaylists,
                    onDismiss = { pistaOpcionesHome = null },
                    onAgregarASiguiente = { pista -> viewModel.agregarComoSiguienteEnFila(pista) },
                    onGuardarEnPlaylist = { playlistId, pista -> viewModel.agregarCancionDescargadaAPlaylist(playlistId, pista) },
                    onCambiarPortada = { trackId, url -> viewModel.cambiarPortadaCancionDescargada(trackId, url) },
                    onCrearYGuardarPlaylist = { nombre, pista -> viewModel.crearYGuardarEnNuevaPlaylist(nombre, pista) }
                )
            }

            // NetworkAlertDialog para errores
            NetworkAlertDialog(
                visible = mostrarErrorDialog,
                titulo = "Sin conexión",
                mensaje = errorMessage ?: "No se pudo cargar la música de Spotify.",
                labelCancelar = "Cancelar",
                labelAccion = "Reconectar",
                onCancelar = {
                    mostrarErrorDialog = false
                    viewModel.limpiarError()
                },
                onAccion = {
                    mostrarErrorDialog = false
                    onReautenticar()
                }
            )
        }
    }
}
