package com.example.myapplication.view.components

import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.myapplication.ColorCyan
import com.example.myapplication.Mona12Font
import com.example.myapplication.model.Pista
import com.example.myapplication.model.Playlist
import com.example.myapplication.viewmodel.DEFAULT_COVER_URL
import kotlinx.coroutines.launch

enum class SubMenuOpciones {
    PRINCIPAL,
    ELEGIR_PLAYLIST,
    CAMBIAR_PORTADA
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpcionesCancionBottomSheet(
    pista: Pista,
    customPlaylists: List<Playlist>,
    onDismiss: () -> Unit,
    onAgregarASiguiente: (Pista) -> Unit,
    onGuardarEnPlaylist: (playlistId: String, pista: Pista) -> Unit,
    onCambiarPortada: (trackId: String, nuevaPortadaUrl: String) -> Unit,
    onCrearYGuardarPlaylist: ((nombrePlaylist: String, pista: Pista) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val scope = rememberCoroutineScope()

    var subMenuActual by remember { mutableStateOf(SubMenuOpciones.PRINCIPAL) }
    var nuevaPortadaInput by remember { mutableStateOf(pista.portadaUrl) }

    var creandoNuevaPlaylistState by remember { mutableStateOf(false) }
    var nombreNuevaPlaylistInput by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF181818),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .animateContentSize()
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.DarkGray)
                ) {
                    val portadaUrl = pista.portadaUrl.takeIf { it.isNotEmpty() } ?: DEFAULT_COVER_URL
                    AsyncImage(
                        model = portadaUrl,
                        contentDescription = pista.titulo,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pista.titulo,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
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

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (subMenuActual) {
                SubMenuOpciones.PRINCIPAL -> {
                    // Vista 1 (Compacta): 3 Opciones Principales
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF222B30))
                                .clickable {
                                    onAgregarASiguiente(pista)
                                    onDismiss()
                                }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.QueueMusic, contentDescription = "Siguiente", tint = ColorCyan, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(14.dp))
                            Text("Reproducir a continuación", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = Mona12Font)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF222B30))
                                .clickable {
                                    subMenuActual = SubMenuOpciones.ELEGIR_PLAYLIST
                                    scope.launch { sheetState.expand() }
                                }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Playlist", tint = Color(0xFF1DB954), modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(14.dp))
                            Text("Guardar en una playlist", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = Mona12Font)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF222B30))
                                .clickable {
                                    subMenuActual = SubMenuOpciones.CAMBIAR_PORTADA
                                    scope.launch { sheetState.expand() }
                                }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Portada", tint = ColorCyan, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(14.dp))
                            Text("Cambiar foto de portada", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = Mona12Font)
                        }
                    }
                }

                SubMenuOpciones.ELEGIR_PLAYLIST -> {
                    // Vista 2 (Desplegada Completa): Lista de Playlists + Botón Crear Nueva
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Selecciona la Playlist:", color = ColorCyan, fontWeight = FontWeight.Bold, fontSize = 14.sp, fontFamily = Mona12Font)

                            Button(
                                onClick = { creandoNuevaPlaylistState = !creandoNuevaPlaylistState },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Crear", tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("NUEVA PLAYLIST", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = Mona12Font)
                            }
                        }

                        if (creandoNuevaPlaylistState) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF222B30))
                                    .padding(12.dp)
                            ) {
                                Text("Nombre de la Nueva Playlist:", color = ColorCyan, fontSize = 12.sp, fontFamily = Mona12Font, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = nombreNuevaPlaylistInput,
                                    onValueChange = { nombreNuevaPlaylistInput = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("Ej: Mis Favoritas 2026", color = Color.Gray, fontFamily = Mona12Font) },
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
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        if (nombreNuevaPlaylistInput.isNotBlank()) {
                                            onCrearYGuardarPlaylist?.invoke(nombreNuevaPlaylistInput.trim(), pista)
                                            nombreNuevaPlaylistInput = ""
                                            creandoNuevaPlaylistState = false
                                            onDismiss()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("CREAR Y GUARDAR CANCIÓN", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = Mona12Font)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (customPlaylists.isEmpty() && !creandoNuevaPlaylistState) {
                            Text("No tienes playlists personalizadas aún. ¡Crea una arriba con el botón +!", color = Color.Gray, fontSize = 12.sp, fontFamily = Mona12Font)
                        } else if (customPlaylists.isNotEmpty()) {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(240.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(customPlaylists.size) { idx ->
                                    val pl = customPlaylists[idx]
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF222B30))
                                            .clickable {
                                                onGuardarEnPlaylist(pl.id, pista)
                                                onDismiss()
                                            }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.QueueMusic, contentDescription = "Playlist", tint = ColorCyan, modifier = Modifier.size(22.dp))
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(pl.nombre, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = Mona12Font, maxLines = 1)
                                            Text("${pl.cantidadPistas} canciones", color = Color.Gray, fontSize = 11.sp, fontFamily = Mona12Font)
                                        }
                                        Icon(Icons.Default.Add, contentDescription = "Añadir", tint = Color(0xFF1DB954))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { subMenuActual = SubMenuOpciones.PRINCIPAL },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("VOLVER", color = Color.LightGray, fontFamily = Mona12Font)
                        }
                    }
                }

                SubMenuOpciones.CAMBIAR_PORTADA -> {
                    // Vista 3 (Desplegada Completa): Cambiar Foto de Portada
                    Column {
                        Text("Ingresa la URL de la Nueva Portada:", color = ColorCyan, fontWeight = FontWeight.Bold, fontSize = 14.sp, fontFamily = Mona12Font)
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = nuevaPortadaInput,
                            onValueChange = { nuevaPortadaInput = it },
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

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { subMenuActual = SubMenuOpciones.PRINCIPAL },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("CANCELAR", color = Color.LightGray, fontFamily = Mona12Font)
                            }

                            Button(
                                onClick = {
                                    onCambiarPortada(pista.id, nuevaPortadaInput)
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("GUARDAR", color = Color.White, fontWeight = FontWeight.Bold, fontFamily = Mona12Font)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
