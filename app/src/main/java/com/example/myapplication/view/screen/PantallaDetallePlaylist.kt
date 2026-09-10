package com.example.myapplication.view.screen

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.myapplication.Mona12Font
import com.example.myapplication.model.Pista
import com.example.myapplication.view.components.BarraInferiorReproductor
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

    // Buscar datos de la playlist actual
    val customPl = customPlaylists.find { it.id == playlistId }
    val playlistNombre = customPl?.nombre ?: if (playlistId == "me_gusta_playlist") "Tus Canciones Guardadas (Me Gusta)" else "Playlist"
    val playlistPortada = customPl?.portadaUrl ?: viewModel.cancionesMeGusta.firstOrNull()?.portadaUrl ?: ""

    var mostrarAgregarModal by remember { mutableStateOf(false) }
    var mostrarEditarModal by remember { mutableStateOf(false) }

    var pistaOpciones by remember { mutableStateOf<Pista?>(null) }
    var mostrarSeleccionarPlaylistModal by remember { mutableStateOf(false) }

    var pistaParaEditarPortada by remember { mutableStateOf<Pista?>(null) }
    var nuevaPortadaCancionUrl by remember { mutableStateOf("") }

    var nuevoNombreEdit by remember { mutableStateOf(playlistNombre) }
    var nuevaPortadaEdit by remember { mutableStateOf(playlistPortada) }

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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.Black)
                .statusBarsPadding()
        ) {
            // Barra superior con botón de volver
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, start = 8.dp, end = 16.dp),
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
                    text = "Detalle de la Playlist",
                    color = Color.White,
                    fontFamily = com.example.myapplication.Mona12Font,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Portada de la Playlist + Información + Lápiz Celeste Miku de Edición
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.DarkGray),
                    contentAlignment = Alignment.Center
                ) {
                    if (playlistPortada.isNotEmpty()) {
                        AsyncImage(
                            model = playlistPortada,
                            contentDescription = playlistNombre,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            Icons.Default.QueueMusic,
                            contentDescription = "Portada",
                            tint = Color.Cyan,
                            modifier = Modifier.size(54.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = playlistNombre,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${canciones.size} canciones • Creador: Tú",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }

                // Lápiz Celeste Hatsune Miku para Editar Nombre y Foto
                IconButton(
                    onClick = {
                        nuevoNombreEdit = playlistNombre
                        nuevaPortadaEdit = playlistPortada
                        mostrarEditarModal = true
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar Playlist",
                        tint = Color.Cyan,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Botón para agregar música descargada
            if (playlistId != "me_gusta_playlist") {
                Button(
                    onClick = {
                        viewModel.cargarMusicaDescargada(context)
                        mostrarAgregarModal = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AGREGAR MÚSICA DESCARGADA", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.Cyan)
                }
            } else if (errorMessage != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2B1212))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Error al cargar canciones:", color = Color.Red, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(errorMessage, color = Color.LightGray, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onReautenticar,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954))
                        ) {
                            Text("Re-conectar con Spotify", color = Color.White)
                        }
                    }
                }
            } else if (canciones.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay canciones en esta lista. ¡Agrega música descargada!", color = Color.Gray, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(canciones.size) { index ->
                        val pista = canciones[index]
                        ItemCancion(
                            pista = pista,
                            numero = index + 1,
                            onClick = { viewModel.reproducirPista(pista, context) },
                            onOpcionesClick = {
                                pistaOpciones = pista
                            }
                        )
                    }
                }
            }
        }
    }

    // Modal Editar Nombre y Foto de la Playlist (Lápiz Celeste)
    if (mostrarEditarModal) {
        AlertDialog(
            onDismissRequest = { mostrarEditarModal = false },
            title = {
                Text("Editar Playlist", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            },
            text = {
                Column {
                    Text("Nombre de la Playlist:", color = Color.Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = nuevoNombreEdit,
                        onValueChange = { nuevoNombreEdit = it },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF1DB954),
                            unfocusedBorderColor = Color.DarkGray,
                            focusedContainerColor = Color(0xFF121212),
                            unfocusedContainerColor = Color(0xFF121212)
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("URL de Foto de Portada:", color = Color.Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = nuevaPortadaEdit,
                        onValueChange = { nuevaPortadaEdit = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("https://...", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF1DB954),
                            unfocusedBorderColor = Color.DarkGray,
                            focusedContainerColor = Color(0xFF121212),
                            unfocusedContainerColor = Color(0xFF121212)
                        ),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.editarPlaylist(playlistId, nuevoNombreEdit, nuevaPortadaEdit)
                        mostrarEditarModal = false
                    }
                ) {
                    Text("GUARDAR", color = Color(0xFF1DB954), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarEditarModal = false }) {
                    Text("CANCELAR", color = Color.Gray)
                }
            },
            containerColor = Color(0xFF1E1E1E),
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Modal para seleccionar e insertar música descargada
    if (mostrarAgregarModal) {
        AlertDialog(
            onDismissRequest = { mostrarAgregarModal = false },
            title = {
                Text("Agregar Música Descargada", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            },
            text = {
                if (cancionesDescargadas.isEmpty()) {
                    Text("No hay canciones descargadas aún en tu celular.", color = Color.Gray, fontSize = 13.sp)
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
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
                                Icon(Icons.Default.MusicNote, contentDescription = "Pista", tint = Color.Cyan, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(localTrack.titulo, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                                    Text(localTrack.artista, color = Color.Gray, fontSize = 11.sp, maxLines = 1)
                                }
                                Icon(Icons.Default.Add, contentDescription = "Añadir", tint = Color(0xFF1DB954))
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { mostrarAgregarModal = false }) {
                    Text("CERRAR", color = Color.Gray)
                }
            },
            containerColor = Color(0xFF1E1E1E),
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Modal Cambiar Portada de Canción
    if (pistaParaEditarPortada != null) {
        AlertDialog(
            onDismissRequest = { pistaParaEditarPortada = null },
            title = {
                Text("Cambiar Foto de Portada", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, fontFamily = Mona12Font)
            },
            text = {
                Column {
                    Text("Canción: ${pistaParaEditarPortada?.titulo}", color = Color.Cyan, fontSize = 13.sp, fontFamily = Mona12Font)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Ingresa URL de la Imagen de Portada:", color = Color.LightGray, fontSize = 12.sp, fontFamily = Mona12Font)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = nuevaPortadaCancionUrl,
                        onValueChange = { nuevaPortadaCancionUrl = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("https://...", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF1DB954),
                            unfocusedBorderColor = Color.DarkGray,
                            focusedContainerColor = Color(0xFF121212),
                            unfocusedContainerColor = Color(0xFF121212)
                        ),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val pista = pistaParaEditarPortada
                        if (pista != null) {
                            viewModel.cambiarPortadaCancionDescargada(pista.id, nuevaPortadaCancionUrl)
                        }
                        pistaParaEditarPortada = null
                    }
                ) {
                    Text("GUARDAR PORTADA", color = Color(0xFF1DB954), fontWeight = FontWeight.Bold, fontFamily = Mona12Font)
                }
            },
            dismissButton = {
                TextButton(onClick = { pistaParaEditarPortada = null }) {
                    Text("CANCELAR", color = Color.Gray, fontFamily = Mona12Font)
                }
            },
            containerColor = Color(0xFF1E1E1E),
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Modal Bottom Sheet Fluido de Opciones de Canción
    if (pistaOpciones != null) {
        com.example.myapplication.view.components.OpcionesCancionBottomSheet(
            pista = pistaOpciones!!,
            customPlaylists = viewModel.customPlaylists,
            onDismiss = { pistaOpciones = null },
            onAgregarASiguiente = { pista -> viewModel.agregarComoSiguienteEnFila(pista) },
            onGuardarEnPlaylist = { playlistId, pista -> viewModel.agregarCancionDescargadaAPlaylist(playlistId, pista) },
            onCambiarPortada = { trackId, url -> viewModel.cambiarPortadaCancionDescargada(trackId, url) },
            onCrearYGuardarPlaylist = { nombre, pista -> viewModel.crearYGuardarEnNuevaPlaylist(nombre, pista) }
        )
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onOpcionesClick
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$numero",
            color = Color.LightGray,
            modifier = Modifier.width(30.dp),
            fontSize = 14.sp,
            fontFamily = Mona12Font
        )

        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.DarkGray),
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
                Icon(
                    Icons.Default.MusicNote,
                    contentDescription = "Portada",
                    tint = Color.Cyan,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = pista.titulo,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                fontFamily = Mona12Font,
                maxLines = 1
            )
            Text(
                text = pista.artista,
                color = Color.Gray,
                fontSize = 12.sp,
                fontFamily = Mona12Font,
                maxLines = 1
            )
        }

        IconButton(onClick = onOpcionesClick) {
            Icon(Icons.Default.MoreVert, contentDescription = "Opciones", tint = Color.Cyan)
        }
    }
}
