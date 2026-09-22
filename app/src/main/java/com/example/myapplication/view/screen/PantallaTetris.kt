package com.example.myapplication.view.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.KeyboardDoubleArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.Mona12Font
import com.example.myapplication.view.components.BarraInferiorReproductor
import com.example.myapplication.viewmodel.SpotifyViewModel
import com.example.myapplication.viewmodel.TetrisViewModel
import com.example.myapplication.viewmodel.UserViewModel

@Composable
fun PantallaTetris(
    onBack: () -> Unit,
    viewModel: SpotifyViewModel,
    userViewModel: UserViewModel,
    onNavigateToPlayer: () -> Unit = {},
    onNavigateToConverter: () -> Unit = {},
    onNavigateToPlaylists: () -> Unit = {}
) {
    val context = LocalContext.current
    val tetrisViewModel: TetrisViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    val usuarioEmail = userViewModel.currentUser?.email ?: "invitado@tetris.com"

    var mostrarLeaderboardModal by remember { mutableStateOf(false) }
    var enviadoScoreGameOver by remember { mutableStateOf(false) }

    val borderGlowAlpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (viewModel.estaReproduciendo) 1.0f else 0.3f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(durationMillis = 460, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "BorderGlow"
    )

    // NextGenVisualizer FFT Audio Visualizer Helper conectado a ExoPlayer
    val audioSessionId = com.example.myapplication.model.ExoPlayerManager.getAudioSessionId(context)
    val visualizerHelper = remember(audioSessionId) {
        com.example.myapplication.model.VisualizerHelper(audioSessionId)
    }

    DisposableEffect(audioSessionId, viewModel.estaReproduciendo) {
        if (viewModel.estaReproduciendo && audioSessionId != 0) {
            visualizerHelper.enable()
        } else {
            visualizerHelper.disable()
        }
        onDispose {
            visualizerHelper.release()
        }
    }

    val realTimeScale = if (viewModel.estaReproduciendo && visualizerHelper.isEnabled) {
        visualizerHelper.beatScale
    } else if (viewModel.estaReproduciendo) {
        tetrisViewModel.beatPulseScale
    } else {
        1.0f
    }

    val realTimeFlashAlpha = if (viewModel.estaReproduciendo && visualizerHelper.isEnabled) {
        visualizerHelper.beatFlashAlpha
    } else if (viewModel.estaReproduciendo) {
        borderGlowAlpha
    } else {
        1.0f
    }

    LaunchedEffect(usuarioEmail) {
        tetrisViewModel.cargarPuntajeUsuario(usuarioEmail)
    }

    LaunchedEffect(tetrisViewModel.isGameOver) {
        if (tetrisViewModel.isGameOver && !enviadoScoreGameOver) {
            enviadoScoreGameOver = true
            tetrisViewModel.enviarPuntajeAlTerminar(usuarioEmail, tetrisViewModel.score)
        }
    }

    Scaffold(
        bottomBar = {
            BarraInferiorReproductor(
                pistaActual = viewModel.pistaActual,
                estaReproduciendo = viewModel.estaReproduciendo,
                isSongLoading = viewModel.isSongLoading,
                onPlayPausaClick = { viewModel.alternarReproduccion(context) },
                onSiguienteClick = { viewModel.siguienteCancion(context) },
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
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Bar Superior con controles rápidos (Pausa, Reiniciar, Leaderboard)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.Cyan)
                }

                Text(
                    text = "TETRIS",
                    color = Color.White,
                    fontFamily = Mona12Font,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Botón Pausa / Continuar
                    IconButton(
                        onClick = { tetrisViewModel.togglePause() },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (tetrisViewModel.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = "Pausa",
                            tint = if (tetrisViewModel.isPaused) Color(0xFFFFD700) else Color.White
                        )
                    }

                    // Botón Reiniciar Partida
                    IconButton(
                        onClick = {
                            enviadoScoreGameOver = false
                            tetrisViewModel.iniciarNuevaPartida()
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reiniciar", tint = Color.LightGray)
                    }

                    // Botón Trofeo / Leaderboard
                    IconButton(
                        onClick = {
                            tetrisViewModel.cargarLeaderboard()
                            mostrarLeaderboardModal = true
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = "Leaderboard", tint = Color(0xFFFFD700))
                    }
                }
            }

            // Barra de Estadísticas compacta y adaptable
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF141414))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("PUNTAJE", color = Color.Gray, fontSize = 9.sp, fontFamily = Mona12Font)
                    Text("${tetrisViewModel.score}", color = Color.Cyan, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = Mona12Font)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("RÉCORD", color = Color.Gray, fontSize = 9.sp, fontFamily = Mona12Font)
                    Text("${tetrisViewModel.highScore}", color = Color(0xFFFFD700), fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = Mona12Font)
                }
                Column(
                    modifier = Modifier.clickable {
                        val actualInt = tetrisViewModel.currentBpm.toInt()
                        val siguienteBpm = if (actualInt >= 280) 20f else (actualInt + 10).toFloat()
                        tetrisViewModel.setGameBpm(siguienteBpm)
                    },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("BPM 🎵", color = Color.Gray, fontSize = 9.sp, fontFamily = Mona12Font)
                    Text("${tetrisViewModel.currentBpm.toInt()}", color = Color(0xFF00E5FF), fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = Mona12Font)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("NIVEL", color = Color.Gray, fontSize = 9.sp, fontFamily = Mona12Font)
                    Text("${tetrisViewModel.level}", color = Color(0xFF1DB954), fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = Mona12Font)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("LÍNEAS", color = Color.Gray, fontSize = 9.sp, fontFamily = Mona12Font)
                    Text("${tetrisViewModel.linesCleared}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = Mona12Font)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Tablero Principal + Siguiente Pieza (Totalmente adaptable)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Tablero de Tetris con escala reactiva a la música
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectRatio(0.5f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0A0A0A))
                            .border(1.5.dp, Color.Cyan.copy(alpha = realTimeFlashAlpha.coerceIn(0.3f, 1.0f)), RoundedCornerShape(8.dp))
                            .scale(realTimeScale),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceEvenly
                        ) {
                            for (row in 0 until 20) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    for (col in 0 until 10) {
                                        val colorVal = tetrisViewModel.boardDisplay[row][col]
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .padding(0.6.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(
                                                    if (colorVal != 0) Color(colorVal) else Color(0xFF121212)
                                                )
                                        )
                                    }
                                }
                            }
                        }

                        // Overlay cuando está en Pausa
                        if (tetrisViewModel.isPaused) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.75f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "PAUSA",
                                    color = Color(0xFFFFD700),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = Mona12Font
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    // Panel Lateral: Siguiente Pieza
                    Column(
                        modifier = Modifier
                            .width(84.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF141414))
                            .border(0.8.dp, Color.DarkGray, RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "SIGUIENTE",
                            color = Color.LightGray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = Mona12Font
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF0A0A0A)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column {
                                val nextGrid = tetrisViewModel.nextPiece.shape
                                for (r in nextGrid.indices) {
                                    Row {
                                        for (c in nextGrid[r].indices) {
                                            val isFilled = nextGrid[r][c] == 1
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .padding(0.6.dp)
                                                    .background(
                                                        if (isFilled) Color(tetrisViewModel.nextPiece.color) else Color.Transparent
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Controles Táctiles Adaptables y Ergonómicos
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Fila 1: Izquierda, Rotar, Derecha
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = { tetrisViewModel.moveLeft() },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .padding(horizontal = 3.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C1C1C)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Izquierda", tint = Color.Cyan)
                    }

                    Button(
                        onClick = { tetrisViewModel.rotate() },
                        modifier = Modifier
                            .weight(1.3f)
                            .height(44.dp)
                            .padding(horizontal = 3.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.RotateRight, contentDescription = "Rotar", tint = Color.Black)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ROTAR", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = Mona12Font)
                    }

                    Button(
                        onClick = { tetrisViewModel.moveRight() },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .padding(horizontal = 3.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C1C1C)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "Derecha", tint = Color.Cyan)
                    }
                }

                // Fila 2: Bajar Suave y Caída Rápida Instantánea
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = { tetrisViewModel.step() },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .padding(horizontal = 3.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF262626)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = "Bajar", tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ABAJO", color = Color.White, fontSize = 11.sp, fontFamily = Mona12Font)
                    }

                    Button(
                        onClick = { tetrisViewModel.hardDrop() },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .padding(horizontal = 3.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.KeyboardDoubleArrowDown, contentDescription = "Caída Rápida", tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("CAÍDA RÁPIDA", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = Mona12Font)
                    }
                }
            }
        }

        // Modal Game Over
        if (tetrisViewModel.isGameOver) {
            AlertDialog(
                onDismissRequest = {},
                title = {
                    Text("GAME OVER", color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 20.sp, fontFamily = Mona12Font)
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Puntaje Final: ${tetrisViewModel.score}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = Mona12Font)
                        Spacer(modifier = Modifier.height(6.dp))

                        if (tetrisViewModel.isNewHighScore) {
                            Text("🎉 ¡NUEVO RÉCORD ALCANZADO! 🎉", color = Color(0xFFFFD700), fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = Mona12Font)
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        Text("Récord Máximo: ${tetrisViewModel.highScore}", color = Color.Cyan, fontSize = 13.sp, fontFamily = Mona12Font)
                        Text("Partidas Jugadas: ${tetrisViewModel.gamesPlayed}", color = Color.Gray, fontSize = 12.sp, fontFamily = Mona12Font)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            enviadoScoreGameOver = false
                            tetrisViewModel.iniciarNuevaPartida()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954))
                    ) {
                        Text("JUGAR OTRA VEZ", color = Color.White, fontWeight = FontWeight.Bold, fontFamily = Mona12Font)
                    }
                },
                dismissButton = {
                    TextButton(onClick = onBack) {
                        Text("SALIR", color = Color.Gray, fontFamily = Mona12Font)
                    }
                },
                containerColor = Color(0xFF1A1A1A),
                shape = RoundedCornerShape(16.dp)
            )
        }

        // Modal Ranking / Leaderboard
        if (mostrarLeaderboardModal) {
            AlertDialog(
                onDismissRequest = { mostrarLeaderboardModal = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = "Trofeo", tint = Color(0xFFFFD700))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("RANKING TOP 10 TETRIS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = Mona12Font)
                    }
                },
                text = {
                    if (tetrisViewModel.leaderboardList.isEmpty()) {
                        Text("Cargando posiciones...", color = Color.Gray, fontSize = 13.sp, fontFamily = Mona12Font)
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                        ) {
                            items(tetrisViewModel.leaderboardList.size) { idx ->
                                val item = tetrisViewModel.leaderboardList[idx]
                                val rankStr = item.rank?.toString() ?: "${idx + 1}"
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("#$rankStr", color = if (idx == 0) Color(0xFFFFD700) else Color.Cyan, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = Mona12Font, modifier = Modifier.width(30.dp))
                                    Text(item.email.substringBefore("@"), color = Color.White, fontSize = 12.sp, fontFamily = Mona12Font, modifier = Modifier.weight(1f), maxLines = 1)
                                    Text("${item.high_score} pts", color = Color(0xFF1DB954), fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = Mona12Font)
                                }
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { mostrarLeaderboardModal = false }) {
                        Text("CERRAR", color = Color.Gray, fontFamily = Mona12Font)
                    }
                },
                containerColor = Color(0xFF1E1E1E),
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}
