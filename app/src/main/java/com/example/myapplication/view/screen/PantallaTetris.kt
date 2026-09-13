package com.example.myapplication.view.screen

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.Mona12Font
import com.example.myapplication.view.components.BarraInferiorReproductor
import com.example.myapplication.viewmodel.SpotifyViewModel
import com.example.myapplication.viewmodel.UserViewModel
import com.example.myapplication.viewmodel.TetrisViewModel

@Composable
fun PantallaTetris(
    viewModel: SpotifyViewModel,
    tetrisViewModel: TetrisViewModel = viewModel(),
    userViewModel: UserViewModel = viewModel(),
    onBack: () -> Unit,
    onNavigateToPlayer: () -> Unit,
    onNavigateToConverter: () -> Unit = {},
    onNavigateToPlaylists: () -> Unit = {}
) {
    val context = LocalContext.current
    val usuarioEmail = userViewModel.userEmail.ifEmpty {
        viewModel.nombreUsuarioSpotify.let {
            if (it.contains("@")) it else "$it@spotify.com"
        }
    }

    var mostrarLeaderboardModal by remember { mutableStateOf(false) }
    var enviadoScoreGameOver by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "TetrisBeat")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = if (viewModel.estaReproduciendo) 0.94f else 1.0f,
        targetValue = if (viewModel.estaReproduciendo) 1.08f else 1.0f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(durationMillis = 460, easing = androidx.compose.animation.core.FastOutSlowInEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "PulseScale"
    )

    val borderGlowAlpha by infiniteTransition.animateFloat(
        initialValue = if (viewModel.estaReproduciendo) 0.4f else 1.0f,
        targetValue = if (viewModel.estaReproduciendo) 1.0f else 1.0f,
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
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.Cyan)
                }

                Text(
                    text = "TETRO",
                    color = Color.White,
                    fontFamily = Mona12Font,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                IconButton(onClick = {
                    tetrisViewModel.cargarLeaderboard()
                    mostrarLeaderboardModal = true
                }) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = "Leaderboard", tint = Color(0xFFFFD700))
                }
            }

            // Stats Header Box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF141414))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("SCORES", color = Color.Gray, fontSize = 10.sp, fontFamily = Mona12Font)
                    Text("${tetrisViewModel.score}", color = Color.Cyan, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = Mona12Font)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("RÉCORD", color = Color.Gray, fontSize = 10.sp, fontFamily = Mona12Font)
                    Text("${tetrisViewModel.highScore}", color = Color(0xFFFFD700), fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = Mona12Font)
                }
                Column(
                    modifier = Modifier.clickable {
                        val actualInt = tetrisViewModel.currentBpm.toInt()
                        val siguienteBpm = if (actualInt >= 280) 20f else (actualInt + 10).toFloat()
                        tetrisViewModel.setGameBpm(siguienteBpm)
                    },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("BPM 🎵", color = Color.Gray, fontSize = 10.sp, fontFamily = Mona12Font)
                    Text("${tetrisViewModel.currentBpm.toInt()}", color = Color(0xFF00E5FF), fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = Mona12Font)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("NIVEL", color = Color.Gray, fontSize = 10.sp, fontFamily = Mona12Font)
                    Text("${tetrisViewModel.level}", color = Color(0xFF1DB954), fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = Mona12Font)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("LÍNEAS", color = Color.Gray, fontSize = 10.sp, fontFamily = Mona12Font)
                    Text("${tetrisViewModel.linesCleared}", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = Mona12Font)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Tetris Game Board + Next Piece Side Box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 10x20 Tetris Grid con Bombeo y Parpadeo al Ritmo de la Música
                Box(
                    modifier = Modifier
                        .weight(0.7f)
                        .aspectRatio(0.5f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF080808))
                        .border(2.dp, Color.Cyan.copy(alpha = realTimeFlashAlpha.coerceIn(0.3f, 1.0f)), RoundedCornerShape(8.dp))
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        for (r in 0 until tetrisViewModel.rows) {
                            Row(modifier = Modifier.weight(1f)) {
                                for (c in 0 until tetrisViewModel.columns) {
                                    val isCurrentPieceCell = tetrisViewModel.currentPieceBlocks.any { (bx, by) ->
                                        tetrisViewModel.currentPieceX + bx == c && tetrisViewModel.currentPieceY + by == r
                                    }

                                    val cellColor = if (isCurrentPieceCell) {
                                        tetrisViewModel.currentPieceType.color
                                    } else {
                                        tetrisViewModel.boardGrid[r][c]
                                    }

                                    val alphaVal = if (isCurrentPieceCell && viewModel.estaReproduciendo) realTimeFlashAlpha else 1.0f

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .padding(0.5.dp)
                                            .scale(if (isCurrentPieceCell && viewModel.estaReproduciendo) realTimeScale else 1.0f)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background((cellColor ?: Color(0xFF121212)).copy(alpha = alphaVal.coerceIn(0.25f, 1.0f)))
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Side Column: Next Piece Preview + Pause/Restart
                Column(
                    modifier = Modifier.weight(0.3f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Next Piece Box
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF141414)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("SIGUIENTE", color = Color.Gray, fontSize = 10.sp, fontFamily = Mona12Font)
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .background(Color.Black, RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                val nextType = tetrisViewModel.nextPieceType
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    for (r in 0..2) {
                                        Row {
                                            for (c in 0..3) {
                                                val exists = nextType.shape.any { it.first == c && it.second == r }
                                                Box(
                                                    modifier = Modifier
                                                        .size(12.dp)
                                                        .padding(0.5.dp)
                                                        .background(if (exists) nextType.color else Color.Transparent)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Botón Pausa
                    IconButton(
                        onClick = { tetrisViewModel.togglePause() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF222222))
                    ) {
                        Icon(
                            imageVector = if (tetrisViewModel.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = "Pausa",
                            tint = Color.Cyan
                        )
                    }

                    // Botón Reiniciar
                    IconButton(
                        onClick = {
                            enviadoScoreGameOver = false
                            tetrisViewModel.iniciarNuevaPartida()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF222222))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reiniciar",
                            tint = Color.Cyan
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // D-Pad On-Screen Game Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Mover Izquierda
                    Button(
                        onClick = { tetrisViewModel.moveLeft() },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .padding(horizontal = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E1E1E)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Izquierda", tint = Color.Cyan)
                    }

                    // Rotar
                    Button(
                        onClick = { tetrisViewModel.rotate() },
                        modifier = Modifier
                            .weight(1.2f)
                            .height(50.dp)
                            .padding(horizontal = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.RotateRight, contentDescription = "Rotar", tint = Color.Black)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ROTAR", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = Mona12Font)
                    }

                    // Mover Derecha
                    Button(
                        onClick = { tetrisViewModel.moveRight() },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .padding(horizontal = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E1E1E)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "Derecha", tint = Color.Cyan)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Caída Suave (Soft Drop)
                    Button(
                        onClick = { tetrisViewModel.step() },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .padding(horizontal = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B2B2B)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = "Abajo", tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ABAJO", color = Color.White, fontSize = 11.sp, fontFamily = Mona12Font)
                    }

                    // Caída Rápida Instantánea (Hard Drop)
                    Button(
                        onClick = { tetrisViewModel.hardDrop() },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .padding(horizontal = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                        shape = RoundedCornerShape(10.dp)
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
