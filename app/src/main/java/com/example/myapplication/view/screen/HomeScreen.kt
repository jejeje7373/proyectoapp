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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.unit.sp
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
import com.example.myapplication.view.components.BarraInferiorReproductor
import com.example.myapplication.view.components.NetworkAlertDialog
import com.example.myapplication.view.components.SeccionHorizontalCanciones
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
                // Header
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
                            contentDescription = "Minijuegos",
                            tint = Color(0xFF555555),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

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
                    Spacer(modifier = Modifier.height(28.dp))
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = Color.White.copy(alpha = 0.05f)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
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
                    Spacer(modifier = Modifier.height(28.dp))
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = Color.White.copy(alpha = 0.05f)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    SeccionHorizontalCanciones(
                        titulo = "Descargadas",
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

            // Modal Zona Arcade — minimalista
            if (mostrarZonaArcadeModal) {
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { mostrarZonaArcadeModal = false },
                    title = {
                        Text("Minijuegos", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, fontFamily = com.example.myapplication.Mona12Font)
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
                                    .background(Color(0xFF111111))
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
                                    Text("Al ritmo de la música", color = Color(0xFF666666), fontSize = 11.sp, fontFamily = com.example.myapplication.Mona12Font)
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF111111))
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
                                    Text("Emulador GBA", color = Color(0xFFCCCCCC), fontWeight = FontWeight.Medium, fontSize = 13.sp, fontFamily = com.example.myapplication.Mona12Font)
                                    Text("Cargá tu juego .gba", color = Color(0xFF666666), fontSize = 11.sp, fontFamily = com.example.myapplication.Mona12Font)
                                }
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = {
                        TextButton(onClick = { mostrarZonaArcadeModal = false }) {
                            Text("Cerrar", color = Color(0xFF666666), fontFamily = com.example.myapplication.Mona12Font)
                        }
                    },
                    containerColor = Color(0xFF0D0D0D),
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

            // SongOptionsPopover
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

            // NetworkAlertDialog para errores de Spotify
            NetworkAlertDialog(
                visible = mostrarErrorDialog,
                titulo = "Sin conexión",
                mensaje = errorMessage ?: "No se pudo cargar la música. Verificá tu sesión de Spotify.",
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
