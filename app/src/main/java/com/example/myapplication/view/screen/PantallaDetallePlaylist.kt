package com.example.myapplication.view.screen

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.myapplication.Mona12Font
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import com.example.myapplication.model.Pista
import com.example.myapplication.view.components.BarraInferiorReproductor
import com.example.myapplication.view.components.EditPlaylistDialog
import com.example.myapplication.view.components.NetworkAlertDialog
import com.example.myapplication.view.components.SongOptionsPopover
import com.example.myapplication.viewmodel.SpotifyViewModel

@Composable
fun PantallaDetallePlaylist(
    playlistId: String,
    viewModel: SpotifyViewModel,
    onBack: () -> Unit,
    onNavigateToPlayer: () -> Unit = {},
    onNavigateToConverter: () -> Unit = {},
    onNavigateToPlaylists: () -> Unit = {},
    onReautenticar: () -> Unit = {}
) {
    val context = LocalContext.current

    LaunchedEffect(playlistId) {
        viewModel.cargarCancionesPlaylist(playlistId)
    }

    val canciones = viewModel.cancionesPlaylist
    val cancionesDescargadas = viewModel.cancionesDescargadas
    val customPlaylists = viewModel.customPlaylists
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage

    val customPl = customPlaylists.find { it.id == playlistId }
    val playlistNombre = customPl?.nombre ?: if (playlistId == "me_gusta_playlist") "Canciones guardadas" else "Playlist"
    val playlistPortada = customPl?.portadaUrl ?: viewModel.cancionesMeGusta.firstOrNull()?.portadaUrl ?: ""

    var mostrarAgregarModal by remember { mutableStateOf(false) }
    var mostrarBuscador by remember { mutableStateOf(false) }
    var textoBusqueda by remember { mutableStateOf("") }
    var mostrarEditarModal by remember { mutableStateOf(false) }
    var mostrarErrorDialog by remember { mutableStateOf(false) }

    var pistaOpciones by remember { mutableStateOf<Pista?>(null) }

    var nuevoNombreEdit by remember { mutableStateOf(playlistNombre) }
    var nuevaPortadaEdit by remember { mutableStateOf(playlistPortada) }

    LaunchedEffect(errorMessage) {
        mostrarErrorDialog = errorMessage != null
    }

    Scaffold(
        bottomBar = {
            BarraInferiorReproductor(
                pistaActual = viewModel.pistaActual,
                estaReproduciendo = viewModel.estaReproduciendo,
                isSongLoading = viewModel.isSongLoading,
                onPlayPausaClick = { viewModel.alternarReproduccion(context) },
                onSiguienteClick = { viewModel.siguienteCancion() },
                onCloudClick = onNavigateToConverter,
                onMenuClick = onNavigateToPlaylists,
                onClick = onNavigateToPlayer
            )
        },
        containerColor = Color.Black
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color.Black)
                    .statusBarsPadding()
            ) {
                // Barra superior
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color(0xFF888888)
                        )
                    }
                    Text(
                        text = playlistNombre,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        fontFamily = Mona12Font,
                        modifier = Modifier.weight(1f),
                        maxLines = 1
                    )
                    if (customPl != null) {
                        IconButton(onClick = { mostrarEditarModal = true }) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Editar",
                                tint = Color(0xFF555555),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    if (customPl != null) {
                        IconButton(onClick = { mostrarAgregarModal = true }) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Agregar música",
                                tint = Color(0xFF555555),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    // Botón lupa de búsqueda
                    IconButton(onClick = {
                        mostrarBuscador = !mostrarBuscador
                        if (!mostrarBuscador) textoBusqueda = ""
                    }) {
                        Icon(
                            if (mostrarBuscador) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = if (mostrarBuscador) "Cerrar búsqueda" else "Buscar",
                            tint = if (mostrarBuscador) Color(0xFFDDDDDD) else Color(0xFF555555),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.06f))

                // Barra de búsqueda animada
                AnimatedVisibility(
                    visible = mostrarBuscador,
                    enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                    exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
                ) {
                    OutlinedTextField(
                        value = textoBusqueda,
                        onValueChange = { textoBusqueda = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .imePadding(),
                        placeholder = {
                            Text(
                                "Buscar en playlist...",
                                color = Color(0xFF555555),
                                fontSize = 13.sp,
                                fontFamily = Mona12Font
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color.White.copy(alpha = 0.2f),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.08f),
                            focusedContainerColor = Color(0xFF111111),
                            unfocusedContainerColor = Color(0xFF111111),
                            cursorColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF555555), modifier = Modifier.size(18.dp))
                        }
                    )
                }

                when {
                    isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF888888), modifier = Modifier.size(28.dp), strokeWidth = 2.dp)
                    }
                    canciones.isEmpty() -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay canciones aquí.", color = Color(0xFF555555), fontSize = 13.sp, fontFamily = Mona12Font)
                    }
                    else -> LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        itemsIndexed(canciones) { index, pista ->
                            ItemCancion(
                                pista = pista,
                                numero = index + 1,
                                onClick = { viewModel.reproducirPista(pista, context) },
                                onOpcionesClick = { pistaOpciones = pista }
                            )
                            HorizontalDivider(color = Color.White.copy(alpha = 0.04f))
                        }
                    }
                }
            }

            // Modal agregar música descargada
            if (mostrarAgregarModal) {
                AlertDialog(
                    onDismissRequest = { mostrarAgregarModal = false },
                    title = { Text("Agregar música", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, fontFamily = Mona12Font) },
                    text = {
                        if (cancionesDescargadas.isEmpty()) {
                            Text("No hay canciones descargadas aún.", color = Color(0xFF888888), fontSize = 13.sp, fontFamily = Mona12Font)
                        } else {
                            androidx.compose.foundation.lazy.LazyColumn(
                                modifier = Modifier.fillMaxWidth().height(240.dp)
                            ) {
                                items(cancionesDescargadas.size) { idx ->
                                    val localTrack = cancionesDescargadas[idx]
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                viewModel.agregarCancionDescargadaAPlaylist(playlistId, localTrack)
                                                mostrarAgregarModal = false
                                            }
                                            .padding(vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color(0xFF555555), modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(localTrack.titulo, color = Color.White, fontSize = 13.sp, fontFamily = Mona12Font, maxLines = 1)
                                            Text(localTrack.artista, color = Color(0xFF666666), fontSize = 11.sp, fontFamily = Mona12Font, maxLines = 1)
                                        }
                                        Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF555555), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = { TextButton(onClick = { mostrarAgregarModal = false }) { Text("Cerrar", color = Color(0xFF888888), fontFamily = Mona12Font) } },
                    containerColor = Color(0xFF111111),
                    shape = RoundedCornerShape(16.dp)
                )
            }

            // EditPlaylistDialog
            EditPlaylistDialog(
                visible = mostrarEditarModal,
                nombreInicial = playlistNombre,
                descripcionInicial = "",
                onDismiss = { mostrarEditarModal = false },
                onGuardar = { nombre, _ ->
                    viewModel.editarPlaylist(playlistId, nombre, nuevaPortadaEdit)
                    nuevoNombreEdit = nombre
                    mostrarEditarModal = false
                }
            )

            // NetworkAlertDialog para errores
            NetworkAlertDialog(
                visible = mostrarErrorDialog,
                titulo = "Error al cargar",
                mensaje = errorMessage ?: "Ocurrió un error al cargar la playlist.",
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

            // SongOptionsPopover
            if (pistaOpciones != null) {
                SongOptionsPopover(
                    pista = pistaOpciones!!,
                    customPlaylists = customPlaylists,
                    onDismiss = { pistaOpciones = null },
                    onAgregarASiguiente = { pista -> viewModel.agregarComoSiguienteEnFila(pista) },
                    onGuardarEnPlaylist = { playlistId, pista -> viewModel.agregarCancionDescargadaAPlaylist(playlistId, pista) },
                    onCambiarPortada = { trackId, url -> viewModel.cambiarPortadaCancionDescargada(trackId, url) },
                    onCrearYGuardarPlaylist = { nombre, pista -> viewModel.crearYGuardarEnNuevaPlaylist(nombre, pista) }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ItemCancion(
    pista: Pista,
    numero: Int,
    onClick: () -> Unit = {},
    onOpcionesClick: () -> Unit = {}
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "item_press_scale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onOpcionesClick
            )
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$numero",
            color = Color(0xFF444444),
            modifier = Modifier.width(26.dp),
            fontSize = 12.sp,
            fontFamily = Mona12Font
        )

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF1A1A1A)),
            contentAlignment = Alignment.Center
        ) {
            if (pista.portadaUrl.isNotEmpty()) {
                AsyncImage(
                    model = pista.portadaUrl,
                    contentDescription = pista.titulo,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color(0xFF444444), modifier = Modifier.size(18.dp))
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(pista.titulo, color = Color(0xFFEEEEEE), fontWeight = FontWeight.Medium, fontSize = 13.sp, fontFamily = Mona12Font, maxLines = 1)
            Text(pista.artista, color = Color(0xFF666666), fontSize = 11.sp, fontFamily = Mona12Font, maxLines = 1)
        }

        IconButton(onClick = onOpcionesClick) {
            Icon(Icons.Default.MoreVert, contentDescription = "Opciones", tint = Color(0xFF444444), modifier = Modifier.size(18.dp))
        }
    }
}
