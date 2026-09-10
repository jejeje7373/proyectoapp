package com.example.myapplication.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.model.RetrofitClient
import com.example.myapplication.model.TetrisLeaderboardItem
import com.example.myapplication.model.TetrisScoreRequest
import com.example.myapplication.model.TetrisScoreResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class TetrisBlock(
    val x: Int,
    val y: Int,
    val color: Color
)

enum class TetrominoType(val shape: List<Pair<Int, Int>>, val color: Color) {
    I(listOf(0 to 0, 1 to 0, 2 to 0, 3 to 0), Color(0xFF00E5FF)), // Cyan
    J(listOf(0 to 0, 0 to 1, 1 to 1, 2 to 1), Color(0xFF2979FF)), // Blue
    L(listOf(2 to 0, 0 to 1, 1 to 1, 2 to 1), Color(0xFFFF9100)), // Orange
    O(listOf(0 to 0, 1 to 0, 0 to 1, 1 to 1), Color(0xFFFFEA00)), // Yellow
    S(listOf(1 to 0, 2 to 0, 0 to 1, 1 to 1), Color(0xFF00E676)), // Green
    T(listOf(1 to 0, 0 to 1, 1 to 1, 2 to 1), Color(0xFFD500F9)), // Purple
    Z(listOf(0 to 0, 1 to 0, 1 to 1, 2 to 1), Color(0xFFFF1744))  // Red
}

class TetrisViewModel : ViewModel() {

    // Backend Score State
    var score by mutableIntStateOf(0)
        private set

    var highScore by mutableIntStateOf(0)
        private set

    var gamesPlayed by mutableIntStateOf(0)
        private set

    var isNewHighScore by mutableStateOf(false)
        private set

    var linesCleared by mutableIntStateOf(0)
        private set

    var level by mutableIntStateOf(1)

    var currentBpm by mutableFloatStateOf(20.0f)

    var beatPulseScale by mutableFloatStateOf(1.0f)
        private set

    fun setGameBpm(bpm: Float) {
        currentBpm = bpm.coerceIn(20.0f, 280.0f)
    }

    fun actualizarPulsoBpmFrame(timeMs: Long = System.currentTimeMillis()) {
        val msPerBeat = (60000.0f / currentBpm).coerceAtLeast(100.0f)
        val phase = (timeMs % msPerBeat.toLong()) / msPerBeat
        val decay = kotlin.math.exp(-4.5f * phase)
        beatPulseScale = 1.0f + (0.16f * decay)
    }

    var isGameOver by mutableStateOf(false)
        private set

    var isPaused by mutableStateOf(false)
        private set

    var isBackendLoading by mutableStateOf(false)
        private set

    var leaderboardList by mutableStateOf<List<TetrisLeaderboardItem>>(emptyList())
        private set

    // Game Board Dimensions (10x20)
    val columns = 10
    val rows = 20

    // Fixed locked blocks on board
    var boardGrid by mutableStateOf<Array<Array<Color?>>>(Array(rows) { Array(columns) { null } })
        private set

    // Current active piece
    var currentPieceType by mutableStateOf(TetrominoType.I)
        private set

    var currentPieceBlocks by mutableStateOf<List<Pair<Int, Int>>>(emptyList())
        private set

    var currentPieceX by mutableIntStateOf(3)
        private set

    var currentPieceY by mutableIntStateOf(0)
        private set

    var nextPieceType by mutableStateOf(TetrominoType.O)
        private set

    private var gameJob: Job? = null

    init {
        nextPieceType = TetrominoType.entries.random()
        iniciarNuevaPartida()
    }

    fun iniciarNuevaPartida() {
        gameJob?.cancel()
        boardGrid = Array(rows) { Array(columns) { null } }
        score = 0
        linesCleared = 0
        level = 1
        isGameOver = false
        isNewHighScore = false
        isPaused = false

        spawnPiece()
        startGameLoop()
    }

    private fun spawnPiece() {
        currentPieceType = nextPieceType
        nextPieceType = TetrominoType.entries.random()
        currentPieceX = 3
        currentPieceY = 0
        currentPieceBlocks = currentPieceType.shape

        if (checkCollision(currentPieceX, currentPieceY, currentPieceBlocks)) {
            isGameOver = true
            gameJob?.cancel()
        }
    }

    private fun startGameLoop() {
        gameJob?.cancel()
        gameJob = viewModelScope.launch {
            var lastStepTime = System.currentTimeMillis()
            while (!isGameOver) {
                val currentTime = System.currentTimeMillis()
                actualizarPulsoBpmFrame(currentTime)

                val stepInterval = (700 - (level * 40)).coerceAtLeast(150).toLong()
                if (!isPaused && (currentTime - lastStepTime >= stepInterval)) {
                    step()
                    lastStepTime = currentTime
                }
                delay(16)
            }
        }
    }

    fun step() {
        if (isGameOver || isPaused) return
        if (!checkCollision(currentPieceX, currentPieceY + 1, currentPieceBlocks)) {
            currentPieceY += 1
        } else {
            lockPiece()
        }
    }

    fun moveLeft() {
        if (isGameOver || isPaused) return
        if (!checkCollision(currentPieceX - 1, currentPieceY, currentPieceBlocks)) {
            currentPieceX -= 1
        }
    }

    fun moveRight() {
        if (isGameOver || isPaused) return
        if (!checkCollision(currentPieceX + 1, currentPieceY, currentPieceBlocks)) {
            currentPieceX += 1
        }
    }

    fun rotate() {
        if (isGameOver || isPaused) return
        val rotated = currentPieceBlocks.map { (x, y) -> -y to x }
        if (!checkCollision(currentPieceX, currentPieceY, rotated)) {
            currentPieceBlocks = rotated
        }
    }

    fun hardDrop() {
        if (isGameOver || isPaused) return
        while (!checkCollision(currentPieceX, currentPieceY + 1, currentPieceBlocks)) {
            currentPieceY += 1
        }
        lockPiece()
    }

    fun togglePause() {
        isPaused = !isPaused
    }

    private fun checkCollision(posX: Int, posY: Int, blocks: List<Pair<Int, Int>>): Boolean {
        for ((bx, by) in blocks) {
            val targetX = posX + bx
            val targetY = posY + by

            if (targetX < 0 || targetX >= columns || targetY >= rows) {
                return true
            }
            if (targetY >= 0 && boardGrid[targetY][targetX] != null) {
                return true
            }
        }
        return false
    }

    private fun lockPiece() {
        for ((bx, by) in currentPieceBlocks) {
            val targetX = currentPieceX + bx
            val targetY = currentPieceY + by
            if (targetY in 0 until rows && targetX in 0 until columns) {
                boardGrid[targetY][targetX] = currentPieceType.color
            }
        }

        clearLines()
        spawnPiece()
    }

    private fun applyCascadeGravity(board: Array<Array<Color?>>) {
        var movedAny = true
        while (movedAny) {
            movedAny = false
            for (r in rows - 2 downTo 0) {
                for (c in 0 until columns) {
                    val color = board[r][c]
                    if (color != null && board[r + 1][c] == null) {
                        board[r + 1][c] = color
                        board[r][c] = null
                        movedAny = true
                    }
                }
            }
        }
    }

    private fun clearLines() {
        var totalCleared = 0
        var foundLineInPass = true

        while (foundLineInPass) {
            foundLineInPass = false
            var passCleared = 0
            val newBoard = Array(rows) { Array<Color?>(columns) { null } }
            var newRowIndex = rows - 1

            for (r in rows - 1 downTo 0) {
                val isFull = boardGrid[r].all { it != null }
                if (isFull) {
                    passCleared++
                } else {
                    newBoard[newRowIndex] = boardGrid[r].copyOf()
                    newRowIndex--
                }
            }

            if (passCleared > 0) {
                foundLineInPass = true
                totalCleared += passCleared
                // Aplicar gravedad en cascada a todos los bloques flotantes sobre espacios vacíos
                applyCascadeGravity(newBoard)
                boardGrid = newBoard
            }
        }

        if (totalCleared > 0) {
            linesCleared += totalCleared
            level = (linesCleared / 10) + 1
            val gainedScore = when (totalCleared) {
                1 -> 100
                2 -> 300
                3 -> 500
                4 -> 800
                else -> totalCleared * 200
            }
            score += gainedScore
        }
    }

    // Backend FastAPI API Integration
    fun cargarPuntajeUsuario(email: String) {
        if (email.isBlank()) return
        viewModelScope.launch {
            isBackendLoading = true
            try {
                val respuesta = withContext(Dispatchers.IO) {
                    RetrofitClient.tetrisApi.obtenerPuntajeUsuario(email)
                }
                if (respuesta.isSuccessful && respuesta.body() != null) {
                    val body = respuesta.body()!!
                    highScore = body.high_score
                    gamesPlayed = body.games_played
                    Log.d("TETRIS_API", "Puntaje máximo cargado de $email: $highScore")
                }
            } catch (e: Exception) {
                Log.e("TETRIS_API", "Error al cargar puntaje usuario: ${e.message}", e)
            } finally {
                isBackendLoading = false
            }
        }
    }

    fun enviarPuntajeAlTerminar(email: String, finalScore: Int, onComplete: ((TetrisScoreResponse?) -> Unit)? = null) {
        if (email.isBlank()) return
        viewModelScope.launch {
            try {
                val request = TetrisScoreRequest(email = email, score = finalScore)
                val respuesta = withContext(Dispatchers.IO) {
                    RetrofitClient.tetrisApi.guardarPuntaje(request)
                }
                if (respuesta.isSuccessful && respuesta.body() != null) {
                    val body = respuesta.body()!!
                    highScore = body.high_score
                    gamesPlayed = body.games_played
                    isNewHighScore = body.is_new_high_score
                    Log.d("TETRIS_API", "Puntaje guardado con éxito. Nuevo récord: ${body.is_new_high_score}")
                    onComplete?.invoke(body)
                } else {
                    onComplete?.invoke(null)
                }
            } catch (e: Exception) {
                Log.e("TETRIS_API", "Error al enviar puntaje: ${e.message}", e)
                onComplete?.invoke(null)
            }
        }
    }

    fun cargarLeaderboard() {
        viewModelScope.launch {
            try {
                val respuesta = withContext(Dispatchers.IO) {
                    RetrofitClient.tetrisApi.obtenerLeaderboard(limit = 10)
                }
                if (respuesta.isSuccessful && respuesta.body() != null) {
                    leaderboardList = respuesta.body()!!
                }
            } catch (e: Exception) {
                Log.e("TETRIS_API", "Error al cargar leaderboard: ${e.message}", e)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        gameJob?.cancel()
    }
}
