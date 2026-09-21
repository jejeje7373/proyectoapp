package com.example.myapplication.view.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.myapplication.Mona12Font
import com.example.myapplication.model.Pista
import com.example.myapplication.model.Playlist
import com.example.myapplication.viewmodel.DEFAULT_COVER_URL

private enum class PanelOpciones {
    PRINCIPAL,
    AGREGAR_PLAYLIST,
    CAMBIAR_PORTADA
}

@Composable
fun SongOptionsPopover(
    pista: Pista,
    customPlaylists: List<Playlist>,
    onDismiss: () -> Unit,
    onAgregarASiguiente: (Pista) -> Unit,
    onGuardarEnPlaylist: (playlistId: String, pista: Pista) -> Unit,
    onCambiarPortada: (trackId: String, nuevaPortadaUrl: String) -> Unit,
    onCrearYGuardarPlaylist: ((nombrePlaylist: String, pista: Pista) -> Unit)? = null
) {
    var panelActual by remember { mutableStateOf(PanelOpciones.PRINCIPAL) }
    var nuevaPortadaInput by remember { mutableStateOf(pista.portadaUrl) }
    var nuevaPlaylistNombre by remember { mutableStateOf("") }

    AnimatedVisibility(
        visible = true,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(150))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Backdrop
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onDismiss() }
            )

            // Panel inferior
            Box(
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                AnimatedContent(
                    targetState = panelActual,
                    transitionSpec = {
                        if (targetState != PanelOpciones.PRINCIPAL) {
                            (slideInHorizontally(tween(280)) { it } + fadeIn(tween(200))) togetherWith
                            (slideOutHorizontally(tween(200)) { -it / 3 } + fadeOut(tween(150)))
                        } else {
                            (slideInHorizontally(tween(280)) { -it } + fadeIn(tween(200))) togetherWith
                            (slideOutHorizontally(tween(200)) { it / 3 } + fadeOut(tween(150)))
                        }
                    },
                    label = "panel_opciones"
                ) { panel ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                            .background(Color(0xFF0D0D0D))
                            .navigationBarsPadding()
                            .clickable(enabled = false) {}
                    ) {
                        when (panel) {
                            PanelOpciones.PRINCIPAL -> PanelPrincipal(
                                pista = pista,
                                onClose = onDismiss,
                                onAgregarASiguiente = {
                                    onAgregarASiguiente(pista)
                                    onDismiss()
                                },
                                onVerPlaylists = { panelActual = PanelOpciones.AGREGAR_PLAYLIST },
                                onCambiarPortada = { panelActual = PanelOpciones.CAMBIAR_PORTADA }
                            )
                            PanelOpciones.AGREGAR_PLAYLIST -> PanelAgregarPlaylist(
                                pista = pista,
                                customPlaylists = customPlaylists,
                                nuevaPlaylistNombre = nuevaPlaylistNombre,
                                onNombreChange = { nuevaPlaylistNombre = it },
                                onVolver = { panelActual = PanelOpciones.PRINCIPAL },
                                onSeleccionarPlaylist = { playlistId ->
                                    onGuardarEnPlaylist(playlistId, pista)
                                    onDismiss()
                                },
                                onCrearPlaylist = {
                                    if (nuevaPlaylistNombre.isNotBlank()) {
                                        onCrearYGuardarPlaylist?.invoke(nuevaPlaylistNombre.trim(), pista)
                                        onDismiss()
                                    }
                                }
                            )
                            PanelOpciones.CAMBIAR_PORTADA -> PanelCambiarPortada(
                                portadaInput = nuevaPortadaInput,
                                onPortadaChange = { nuevaPortadaInput = it },
                                onVolver = { panelActual = PanelOpciones.PRINCIPAL },
                                onGuardar = {
                                    onCambiarPortada(pista.id, nuevaPortadaInput)
                                    onDismiss()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PanelPrincipal(
    pista: Pista,
    onClose: () -> Unit,
    onAgregarASiguiente: () -> Unit,
    onVerPlaylists: () -> Unit,
    onCambiarPortada: () -> Unit
) {
    val portadaUrl = pista.portadaUrl.takeIf { it.isNotEmpty() } ?: DEFAULT_COVER_URL

    Column(modifier = Modifier.fillMaxWidth()) {
        // Header canción
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF222222))
            ) {
                AsyncImage(
                    model = portadaUrl,
                    contentDescription = pista.titulo,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pista.titulo,
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    maxLines = 1,
                    fontFamily = Mona12Font
                )
                Text(
                    text = pista.artista,
                    color = Color(0xFF888888),
                    fontSize = 12.sp,
                    maxLines = 1,
                    fontFamily = Mona12Font
                )
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color(0xFF555555))
            }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.06f))

        // Opciones
        OpcionItem(
            icon = Icons.Default.PlayArrow,
            label = "Reproducir a continuación",
            onClick = onAgregarASiguiente
        )
        OpcionItem(
            icon = Icons.Default.QueueMusic,
            label = "Agregar a playlist",
            onClick = onVerPlaylists,
            hasArrow = true
        )
        OpcionItem(
            icon = Icons.Default.Edit,
            label = "Cambiar portada",
            onClick = onCambiarPortada,
            hasArrow = true
        )

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun PanelAgregarPlaylist(
    pista: Pista,
    customPlaylists: List<Playlist>,
    nuevaPlaylistNombre: String,
    onNombreChange: (String) -> Unit,
    onVolver: () -> Unit,
    onSeleccionarPlaylist: (String) -> Unit,
    onCrearPlaylist: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color(0xFF888888))
            }
            Text(
                text = "Agregar a Playlist",
                color = Color.White,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                fontFamily = Mona12Font
            )
        }
        HorizontalDivider(color = Color.White.copy(alpha = 0.06f))

        // Nueva playlist inline
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = nuevaPlaylistNombre,
                onValueChange = onNombreChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Nueva playlist...", color = Color(0xFF555555), fontSize = 13.sp, fontFamily = Mona12Font) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color.White.copy(alpha = 0.2f),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.08f),
                    focusedContainerColor = Color(0xFF1A1A1A),
                    unfocusedContainerColor = Color(0xFF1A1A1A),
                    cursorColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            )
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (nuevaPlaylistNombre.isNotBlank()) Color.White else Color(0xFF1A1A1A))
                    .clickable(enabled = nuevaPlaylistNombre.isNotBlank()) { onCrearPlaylist() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Crear",
                    tint = if (nuevaPlaylistNombre.isNotBlank()) Color.Black else Color(0xFF444444),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (customPlaylists.isNotEmpty()) {
            HorizontalDivider(color = Color.White.copy(alpha = 0.04f))
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(customPlaylists) { pl ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSeleccionarPlaylist(pl.id) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.QueueMusic,
                            contentDescription = null,
                            tint = Color(0xFF555555),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pl.nombre, color = Color.White, fontSize = 14.sp, fontFamily = Mona12Font, maxLines = 1)
                            Text("${pl.cantidadPistas} canciones", color = Color(0xFF666666), fontSize = 11.sp, fontFamily = Mona12Font)
                        }
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF555555), modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun PanelCambiarPortada(
    portadaInput: String,
    onPortadaChange: (String) -> Unit,
    onVolver: () -> Unit,
    onGuardar: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color(0xFF888888))
            }
            Text(
                text = "Cambiar Portada",
                color = Color.White,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                fontFamily = Mona12Font
            )
        }
        HorizontalDivider(color = Color.White.copy(alpha = 0.06f))

        Column(modifier = Modifier.padding(16.dp)) {
            Text("URL de imagen", color = Color(0xFF888888), fontSize = 12.sp, fontFamily = Mona12Font)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = portadaInput,
                onValueChange = onPortadaChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("https://...", color = Color(0xFF555555), fontFamily = Mona12Font) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color.White.copy(alpha = 0.2f),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.08f),
                    focusedContainerColor = Color(0xFF1A1A1A),
                    unfocusedContainerColor = Color(0xFF1A1A1A),
                    cursorColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp, Alignment.End)
            ) {
                AnimatedDialogButton(
                    onClick = onVolver,
                    label = "Cancelar",
                    containerColor = Color(0xFF1C1C1C),
                    labelColor = Color(0xFF999999)
                )
                AnimatedDialogButton(
                    onClick = onGuardar,
                    label = "Guardar",
                    containerColor = Color.White,
                    labelColor = Color.Black
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun OpcionItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    hasArrow: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = Color(0xFF777777), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            color = Color(0xFFDDDDDD),
            fontSize = 14.sp,
            modifier = Modifier.weight(1f),
            fontFamily = Mona12Font
        )
        if (hasArrow) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = Color(0xFF444444),
                modifier = Modifier
                    .size(16.dp)
                    .then(Modifier) // mirrored via scale
            )
        }
    }
}
