package com.example.myapplication.view.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ColorBarraInferior
import com.example.myapplication.ColorCyan
import com.example.myapplication.ColorMorado
import com.example.myapplication.Mona12Font
import com.example.myapplication.model.Playlist
import coil.compose.AsyncImage

@Composable
fun SeccionHorizontal(titulo: String, playlist: List<Playlist>, esCircular: Boolean,onItemClick: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = titulo,
                color = ColorCyan,
                fontFamily = Mona12Font,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Ver más", tint = ColorCyan)
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(playlist) { playlist ->
                Column(
                    modifier = Modifier.clickable { onItemClick(playlist.id) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (esCircular) 80.dp else 110.dp)
                            .clip(if (esCircular) CircleShape else RoundedCornerShape(12.dp))
                            .background(Color.DarkGray)
                    ){
                        AsyncImage(
                            model = playlist.portadaUrl,
                            contentDescription = playlist.nombre,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = playlist.nombre,
                        color = if (esCircular) ColorCyan else Color.LightGray,
                        fontFamily = Mona12Font,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SeccionHorizontalCanciones(
    titulo: String,
    pistas: List<com.example.myapplication.model.Pista>,
    esCircular: Boolean,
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
                color = ColorCyan,
                fontFamily = Mona12Font,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Ver más", tint = ColorCyan)
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(pistas) { pista ->
                Column(
                    modifier = Modifier
                        .width(110.dp)
                        .combinedClickable(
                            onClick = { onItemClick(pista.id) },
                            onLongClick = { onItemLongClick?.invoke(pista) }
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (esCircular) 80.dp else 110.dp)
                            .clip(if (esCircular) CircleShape else RoundedCornerShape(12.dp))
                            .background(Color.DarkGray)
                    ) {
                        val portadaAMostrar = pista.portadaUrl.takeIf { it.isNotEmpty() } ?: com.example.myapplication.viewmodel.DEFAULT_COVER_URL
                        AsyncImage(
                            model = portadaAMostrar,
                            contentDescription = pista.titulo,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = pista.titulo,
                        color = Color.White,
                        fontFamily = Mona12Font,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = pista.artista,
                        color = Color.Gray,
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
    val artista = pistaActual?.artista ?: "Spotify"
    val portada = pistaActual?.portadaUrl?.takeIf { it.isNotEmpty() } ?: com.example.myapplication.viewmodel.DEFAULT_COVER_URL

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ColorBarraInferior)
            .navigationBarsPadding()
    ) {
        // Mini Reproductor
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.Gray)
            ) {
                if (portada.isNotEmpty()) {
                    AsyncImage(
                        model = portada,
                        contentDescription = titulo,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    color = Color.White,
                    fontFamily = Mona12Font,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = artista,
                    color = Color.Gray,
                    fontFamily = Mona12Font,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
            if (isSongLoading) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    color = Color(0xFF1DB954),
                    strokeWidth = 3.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            androidx.compose.material3.IconButton(onClick = onPlayPausaClick) {
                Icon(
                    imageVector = if (estaReproduciendo) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (estaReproduciendo) "Pausa" else "Play",
                    tint = Color(0xFF1DB954),
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            androidx.compose.material3.IconButton(onClick = onSiguienteClick) {
                Icon(
                    Icons.Default.KeyboardArrowRight,
                    contentDescription = "Skip",
                    tint = Color(0xFF1DB954),
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.material3.IconButton(onClick = onCloudClick) {
                Icon(Icons.Default.Cloud, contentDescription = "Convertidor", tint = ColorMorado, modifier = Modifier.size(28.dp))
            }
            androidx.compose.material3.IconButton(onClick = onClick) {
                Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = ColorMorado, modifier = Modifier.size(28.dp))
            }
            androidx.compose.material3.IconButton(onClick = onMenuClick) {
                Icon(Icons.Default.Menu, contentDescription = "Playlists", tint = ColorMorado, modifier = Modifier.size(28.dp))
            }
        }
    }
}