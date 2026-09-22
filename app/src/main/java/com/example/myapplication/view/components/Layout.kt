package com.example.myapplication.view.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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

val ColorCyan = com.example.myapplication.view.screen.ColorCyan
val ColorBarraInferior = Color(0xFF0D0D0D)
val ColorMorado = com.example.myapplication.view.screen.ColorMorado

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SeccionHorizontalCanciones(
    titulo: String,
    pistas: List<com.example.myapplication.model.Pista>,
    esCircular: Boolean = false,
    onHeaderClick: () -> Unit = {},
    onItemClick: (String) -> Unit,
    onItemLongClick: ((com.example.myapplication.model.Pista) -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onHeaderClick() }
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = titulo,
                color = Color(0xFFCCCCCC),
                fontFamily = Mona12Font,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            )
            Icon(
                Icons.Default.KeyboardArrowRight,
                contentDescription = "Ver más",
                tint = Color(0xFF555555),
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(pistas) { pista ->
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    targetValue = if (isPressed) 0.93f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "song_press_scale"
                )

                Column(
                    modifier = Modifier
                        .width(100.dp)
                        .scale(scale)
                        .combinedClickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onItemClick(pista.id) },
                            onItemLongClick = { onItemLongClick?.invoke(pista) }
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (esCircular) 80.dp else 100.dp)
                            .clip(if (esCircular) CircleShape else RoundedCornerShape(10.dp))
                            .background(Color(0xFF1A1A1A))
                    ) {
                        val portadaAMostrar = pista.portadaUrl.takeIf { it.isNotEmpty() }
                            ?: com.example.myapplication.viewmodel.DEFAULT_COVER_URL
                        AsyncImage(
                            model = portadaAMostrar,
                            contentDescription = pista.titulo,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(modifier = Modifier.height(7.dp))
                    Text(
                        text = pista.titulo,
                        color = Color(0xFFDDDDDD),
                        fontFamily = Mona12Font,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                    Text(
                        text = pista.artista,
                        color = Color(0xFF666666),
                        fontFamily = Mona12Font,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SeccionHorizontalPlaylists(
    titulo: String,
    playlists: List<com.example.myapplication.model.Playlist>,
    onHeaderClick: () -> Unit = {},
    onItemClick: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onHeaderClick() }
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = titulo,
                color = Color(0xFFCCCCCC),
                fontFamily = Mona12Font,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            )
            Icon(
                Icons.Default.KeyboardArrowRight,
                contentDescription = "Ver todas",
                tint = Color(0xFF555555),
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(playlists) { playlist ->
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    targetValue = if (isPressed) 0.93f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "playlist_press_scale"
                )

                Column(
                    modifier = Modifier
                        .width(105.dp)
                        .scale(scale)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onItemClick(playlist.id) }
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(105.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF161616)),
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
                                Icons.Default.Menu,
                                contentDescription = null,
                                tint = Color(0xFF555555),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(7.dp))
                    Text(
                        text = playlist.nombre,
                        color = Color(0xFFDDDDDD),
                        fontFamily = Mona12Font,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                    Text(
                        text = "${playlist.cantidadPistas} canciones",
                        color = Color(0xFF666666),
                        fontFamily = Mona12Font,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun BarraInferiorReproductor(
    pistaActual: com.example.myapplication.model.Pista? = null,
    estaReproduciendo: Boolean = false,
    isSongLoading: Boolean = false,
    onPlayPausaClick: () -> Unit = {},
    onSiguienteClick: () -> Unit = {},
    onCloudClick: () -> Unit = {},
    onMenuClick: () -> Unit = {},
    onClick: () -> Unit = {}
) {
    val titulo = pistaActual?.titulo ?: "Selecciona una canción"
    val artista = pistaActual?.artista ?: ""
    val portada = pistaActual?.portadaUrl?.takeIf { it.isNotEmpty() }
        ?: com.example.myapplication.viewmodel.DEFAULT_COVER_URL

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ColorBarraInferior)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = Color.White.copy(alpha = 0.06f))

        // 1. Mini Reproductor
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Portada
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1A1A1A))
            ) {
                AsyncImage(
                    model = portada,
                    contentDescription = titulo,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Título y artista
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    color = Color(0xFFEEEEEE),
                    fontFamily = Mona12Font,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    maxLines = 1
                )
                if (artista.isNotEmpty()) {
                    Text(
                        text = artista,
                        color = Color(0xFF666666),
                        fontFamily = Mona12Font,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }

            // Play/Pause animado: se reemplaza por el spinner en el MISMO lugar durante la carga
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = isSongLoading,
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                    },
                    label = "play_loading_swap"
                ) { loading ->
                    if (loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color(0xFF1DB954),
                            strokeWidth = 2.dp
                        )
                    } else {
                        IconButton(onClick = onPlayPausaClick) {
                            Icon(
                                imageVector = if (estaReproduciendo) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (estaReproduciendo) "Pausa" else "Play",
                                tint = Color(0xFF1DB954),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }

            // Skip
            IconButton(onClick = onSiguienteClick) {
                Icon(
                    Icons.Default.SkipNext,
                    contentDescription = "Siguiente",
                    tint = Color(0xFF888888),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.04f))

        // 2. Fila de botones de navegación: Convertidor, Reproductor grande, Playlists
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onCloudClick) {
                Icon(
                    imageVector = Icons.Default.Cloud,
                    contentDescription = "Convertidor",
                    tint = ColorMorado,
                    modifier = Modifier.size(26.dp)
                )
            }
            IconButton(onClick = onClick) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Reproductor",
                    tint = ColorMorado,
                    modifier = Modifier.size(26.dp)
                )
            }
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Mis Playlists",
                    tint = ColorMorado,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}
