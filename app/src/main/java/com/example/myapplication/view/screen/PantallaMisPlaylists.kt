package com.example.myapplication.view.screen

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.myapplication.Mona12Font
import com.example.myapplication.view.components.EditPlaylistDialog
import com.example.myapplication.viewmodel.SpotifyViewModel

@Composable
fun PantallaMisPlaylists(
    viewModel: SpotifyViewModel,
    onBack: () -> Unit,
    onNavigateToPlaylistDetail: (String) -> Unit
) {
    val cancionesMeGusta = viewModel.cancionesMeGusta
    val customPlaylists = viewModel.customPlaylists
    val usuarioSpotify = viewModel.nombreUsuarioSpotify

    val playlistMeGusta = com.example.myapplication.model.Playlist(
        id = "me_gusta_playlist",
        nombre = "Canciones guardadas",
        creador = usuarioSpotify,
        cantidadPistas = cancionesMeGusta.size,
        portadaUrl = cancionesMeGusta.firstOrNull()?.portadaUrl ?: "",
        origen = com.example.myapplication.model.OrigenPista.SPOTIFY
    )

    val todasLasPlaylists = (listOf(playlistMeGusta) + customPlaylists).distinctBy { it.id }

    var mostrarCrearDialog by remember { mutableStateOf(false) }
    var nombreNuevaPlaylist by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = Color(0xFF888888)
                    )
                }
                Text(
                    text = "Mis Playlists",
                    color = Color.White,
                    fontFamily = Mona12Font,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { mostrarCrearDialog = true }) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Nueva playlist",
                        tint = Color(0xFF888888),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
            Spacer(modifier = Modifier.height(8.dp))

            if (todasLasPlaylists.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "Aún no tenés playlists.",
                        color = Color(0xFF555555),
                        fontSize = 14.sp,
                        fontFamily = Mona12Font
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    items(todasLasPlaylists) { playlist ->
                        val interactionSource = remember { MutableInteractionSource() }
                        val isPressed by interactionSource.collectIsPressedAsState()
                        val scale by animateFloatAsState(
                            targetValue = if (isPressed) 0.97f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "playlist_press_scale"
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .scale(scale)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null
                                ) { onNavigateToPlaylistDetail(playlist.id) }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Thumbnail
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1A1A1A)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (playlist.portadaUrl.isNotEmpty()) {
                                    AsyncImage(
                                        model = playlist.portadaUrl,
                                        contentDescription = playlist.nombre,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.QueueMusic,
                                        contentDescription = "Playlist",
                                        tint = Color(0xFF444444),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = playlist.nombre,
                                    color = Color(0xFFEEEEEE),
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    fontFamily = Mona12Font
                                )
                                Text(
                                    text = "${playlist.cantidadPistas} canciones",
                                    color = Color(0xFF666666),
                                    fontSize = 11.sp,
                                    fontFamily = Mona12Font
                                )
                            }
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.04f))
                    }
                }
            }
        }

        // EditPlaylistDialog para crear nueva playlist
        EditPlaylistDialog(
            visible = mostrarCrearDialog,
            nombreInicial = nombreNuevaPlaylist,
            descripcionInicial = "",
            onDismiss = { mostrarCrearDialog = false; nombreNuevaPlaylist = "" },
            onGuardar = { nombre, _ ->
                viewModel.crearNuevaPlaylist(nombre)
                nombreNuevaPlaylist = ""
                mostrarCrearDialog = false
            }
        )
    }
}
