package com.example.myapplication

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.model.RetrofitClient
import com.example.myapplication.view.screen.HomeScreen
import com.example.myapplication.view.screen.PantallaDetallePlaylist
import com.example.myapplication.view.screen.ReproductorScreen
import com.example.myapplication.view.screen.PantallaLogin
import com.example.myapplication.viewmodel.SpotifyViewModel
import com.example.myapplication.viewmodel.UserViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val spotifyViewModel: SpotifyViewModel by viewModels()
    private val userViewModel: UserViewModel by viewModels()

    private val CLIENT_ID = "131c4b536c5e4fb9ba630714c825fb9e"
    private val CLIENT_SECRET = "8bd786137dfe44d09904eed79e29c59d"
    private val REDIRECT_URI = "rototiporeproductor://callback"

    private var mostrarLoginDialog by mutableStateOf(false)
    private var onLoginSuccessCallback: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            androidx.core.app.ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    android.Manifest.permission.READ_MEDIA_AUDIO,
                    android.Manifest.permission.POST_NOTIFICATIONS,
                    android.Manifest.permission.RECORD_AUDIO
                ),
                101
            )
        } else {
            androidx.core.app.ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    android.Manifest.permission.READ_EXTERNAL_STORAGE,
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    android.Manifest.permission.RECORD_AUDIO
                ),
                101
            )
        }

        spotifyViewModel.cargarTokenGuardado(this)
        userViewModel.cargarSesionGuardada(this)
        if (spotifyViewModel.refreshTokenActual.isNotEmpty()) {
            spotifyViewModel.refrescarTokenConSpotify(this, CLIENT_ID, CLIENT_SECRET)
        }
        spotifyViewModel.verificarYDespertarServidor()

        try {
            val powerManager = getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                if (!powerManager.isIgnoringBatteryOptimizations(packageName)) {
                    val batteryIntent = Intent(android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                        data = Uri.parse("package:$packageName")
                    }
                    startActivity(batteryIntent)
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("SPOTIFY_DEBUG", "Aviso optimizacion bateria: ${e.message}")
        }

        window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.BLACK))

        setContent {
            val navController = rememberNavController()
            DisposableEffect(navController) {
                onLoginSuccessCallback = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
                onDispose { onLoginSuccessCallback = null }
            }

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Black
            ) {
                if (mostrarLoginDialog) {
                    val encodedRedirectUri = Uri.encode(REDIRECT_URI)
                    val scopes = "streaming user-read-recently-played user-library-read user-read-playback-state user-modify-playback-state user-read-currently-playing playlist-read-private playlist-read-collaborative user-read-private user-read-email"
                    val encodedScopes = Uri.encode(scopes)
                    val spotifyAuthUrl = "https://accounts.spotify.com/authorize?client_id=$CLIENT_ID&response_type=code&redirect_uri=$encodedRedirectUri&scope=$encodedScopes"

                    SpotifyLoginDialog(
                        authUrl = spotifyAuthUrl,
                        redirectUri = REDIRECT_URI,
                        onCodeReceived = { code ->
                            mostrarLoginDialog = false
                            intercambiarCodigoPorToken(code)
                        },
                        onDismiss = { mostrarLoginDialog = false }
                    )
                }

                NavHost(
                    navController = navController,
                    startDestination = if (userViewModel.isLoggedIn && (spotifyViewModel.tokenActual.isNotEmpty() || spotifyViewModel.modoLibreActivo)) "home" else "login",
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black),
                    enterTransition = {
                        slideInHorizontally(
                            initialOffsetX = { (it * 0.15f).toInt() },
                            animationSpec = tween(280, easing = LinearOutSlowInEasing)
                        ) + fadeIn(animationSpec = tween(280))
                    },
                    exitTransition = {
                        slideOutHorizontally(
                            targetOffsetX = { (-it * 0.15f).toInt() },
                            animationSpec = tween(280, easing = LinearOutSlowInEasing)
                        ) + fadeOut(animationSpec = tween(280))
                    },
                    popEnterTransition = {
                        slideInHorizontally(
                            initialOffsetX = { (-it * 0.15f).toInt() },
                            animationSpec = tween(280, easing = LinearOutSlowInEasing)
                        ) + fadeIn(animationSpec = tween(280))
                    },
                    popExitTransition = {
                        slideOutHorizontally(
                            targetOffsetX = { (it * 0.15f).toInt() },
                            animationSpec = tween(280, easing = LinearOutSlowInEasing)
                        ) + fadeOut(animationSpec = tween(280))
                    }
                ) {

                composable("login") {
                    PantallaLogin(
                        userViewModel = userViewModel,
                        spotifyViewModel = spotifyViewModel,
                        onConectarSpotify = {
                            autenticarConSpotify()
                        },
                        onContinuarHome = {
                            navController.navigate("home") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    )
                }

                composable("home") {
                    HomeScreen(
                        onNavigateToPlayer = { navController.navigate("player") },
                        onNavigateToPlaylistDetail = { playlistId ->
                            navController.navigate("detalle_playlist/$playlistId")
                        },
                        onNavigateToConverter = { navController.navigate("convertidor") },
                        onNavigateToPlaylists = { navController.navigate("mis_playlists") },
                        onNavigateToTetris = { navController.navigate("tetris") },
                        onNavigateToGba = { navController.navigate("gba_emulator") },
                        viewModel = spotifyViewModel,
                        onReautenticar = { autenticarConSpotify() },
                        userViewModel = userViewModel
                    )
                }

                composable("gba_emulator") {
                    com.example.myapplication.view.screen.PantallaGba(
                        viewModel = spotifyViewModel,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate("home") {
                                    popUpTo("home") { inclusive = true }
                                }
                            }
                        },
                        onNavigateToPlayer = { navController.navigate("player") },
                        onNavigateToConverter = { navController.navigate("convertidor") },
                        onNavigateToPlaylists = { navController.navigate("mis_playlists") }
                    )
                }

                composable("tetris") {
                    com.example.myapplication.view.screen.PantallaTetris(
                        viewModel = spotifyViewModel,
                        userViewModel = userViewModel,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate("home") {
                                    popUpTo("home") { inclusive = true }
                                }
                            }
                        },
                        onNavigateToPlayer = { navController.navigate("player") },
                        onNavigateToConverter = { navController.navigate("convertidor") },
                        onNavigateToPlaylists = { navController.navigate("mis_playlists") }
                    )
                }

                composable("detalle_playlist/{playlistId}") { backStackEntry ->
                    val playlistId = backStackEntry.arguments?.getString("playlistId") ?: ""

                    PantallaDetallePlaylist(
                        playlistId = playlistId,
                        viewModel = spotifyViewModel,
                        onBack = { navController.popBackStack() },
                        onNavigateToPlayer = { navController.navigate("player") },
                        onNavigateToConverter = { navController.navigate("convertidor") },
                        onNavigateToPlaylists = { navController.navigate("mis_playlists") },
                        onReautenticar = { autenticarConSpotify() }
                    )
                }

                composable("player") {
                    ReproductorScreen(
                        viewModel = spotifyViewModel,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate("home") {
                                    popUpTo("home") { inclusive = true }
                                }
                            }
                        }
                    )
                }

                composable("convertidor") {
                    com.example.myapplication.view.screen.PantallaConvertidor(
                        viewModel = spotifyViewModel,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate("home") {
                                    popUpTo("home") { inclusive = true }
                                }
                            }
                        }
                    )
                }

                composable("mis_playlists") {
                    com.example.myapplication.view.screen.PantallaMisPlaylists(
                        viewModel = spotifyViewModel,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate("home") {
                                    popUpTo("home") { inclusive = true }
                                }
                            }
                        },
                        onNavigateToPlaylistDetail = { playlistId ->
                            navController.navigate("detalle_playlist/$playlistId")
                        }
                    )
                }
            }
        }
    }

        procesarIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        procesarIntent(intent)
    }

    private fun procesarIntent(intent: Intent?) {
        val uri = intent?.data
        if (uri != null && uri.toString().startsWith(REDIRECT_URI)) {
            val code = uri.getQueryParameter("code")
            android.util.Log.d("SPOTIFY_DEBUG", "Código recibido: $code")
            if (code != null) {
                intercambiarCodigoPorToken(code)
            }
            this.intent = null
        }
    }

    private fun autenticarConSpotify() {
        val encodedRedirectUri = Uri.encode(REDIRECT_URI)
        val scopes = "streaming user-read-recently-played user-library-read user-read-playback-state user-modify-playback-state user-read-currently-playing playlist-read-private playlist-read-collaborative user-read-private user-read-email"
        val encodedScopes = Uri.encode(scopes)
        val spotifyAuthUrl = "https://accounts.spotify.com/authorize?client_id=$CLIENT_ID&response_type=code&redirect_uri=$encodedRedirectUri&scope=$encodedScopes"

        try {
            val customTabsIntent = CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()
            customTabsIntent.intent.setPackage("com.android.chrome")
            customTabsIntent.launchUrl(this, Uri.parse(spotifyAuthUrl))
        } catch (e: Exception) {
            try {
                val fallbackIntent = Intent(Intent.ACTION_VIEW, Uri.parse(spotifyAuthUrl))
                startActivity(fallbackIntent)
            } catch (ex: Exception) {
                mostrarLoginDialog = true
            }
        }
    }

    private var ultimoCodigoProcesado: String? = null

    private fun intercambiarCodigoPorToken(code: String) {
        if (code == ultimoCodigoProcesado) {
            android.util.Log.d("SPOTIFY_DEBUG", "Codigo $code ya procesado anteriormente. Omitiendo duplicado.")
            return
        }
        ultimoCodigoProcesado = code

        lifecycleScope.launch {
            try {
                spotifyViewModel.setError("Iniciando sesión...")

                val credentials = "$CLIENT_ID:$CLIENT_SECRET"
                val basicAuth = "Basic " + android.util.Base64.encodeToString(
                    credentials.toByteArray(),
                    android.util.Base64.NO_WRAP
                )

                val response = RetrofitClient.spotifyAuthApi.obtenerToken(
                    headerAuth = basicAuth,
                    code = code,
                    redirectUri = REDIRECT_URI
                )
                if (response.isSuccessful) {
                    val token = response.body()?.access_token ?: ""
                    val refreshToken = response.body()?.refresh_token
                    android.util.Log.d("SPOTIFY_DEBUG", "Token de Spotify obtenido con éxito")
                    spotifyViewModel.setError(null)
                    spotifyViewModel.guardarTokensEnPreferences(this@MainActivity, token, refreshToken)
                    spotifyViewModel.cargarPlaylists(token)
                    onLoginSuccessCallback?.invoke()
                } else {
                    val errorBody = response.errorBody()?.string() ?: ""
                    android.util.Log.e("SPOTIFY_DEBUG", "Aviso token Spotify (${response.code()}): $errorBody")
                    spotifyViewModel.setError(null)
                    Toast.makeText(
                        this@MainActivity,
                        "Sesión iniciada. ¡Puedes escuchar y convertir música libremente!",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                spotifyViewModel.setError(null)
            }
        }
    }
}

@Composable
fun SpotifyLoginDialog(
    authUrl: String,
    redirectUri: String,
    onCodeReceived: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var webViewError by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(600.dp)
                .clip(RoundedCornerShape(16.dp)),
            color = Color(0xFF121212)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header Bar con Botón X de Cierre
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E1E1E))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Iniciar Sesión en Spotify",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        fontFamily = Mona12Font
                    )

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = Color.Cyan
                        )
                    }
                }

                if (webViewError != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "📶 Sin Conexión a Internet",
                            color = Color.Red,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            fontFamily = Mona12Font
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No se pudo cargar la página de inicio de sesión de Spotify. Por favor, verifica tu conexión a Wi-Fi o datos móviles.",
                            color = Color.LightGray,
                            fontSize = 12.sp,
                            fontFamily = Mona12Font,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { webViewError = null },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("REINTENTAR", color = Color.White, fontWeight = FontWeight.Bold, fontFamily = Mona12Font)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("USAR APP SIN SPOTIFY", color = Color.LightGray, fontFamily = Mona12Font)
                        }
                    }
                } else {
                    AndroidView(
                        factory = { context ->
                            android.webkit.WebView(context).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.databaseEnabled = true
                                settings.javaScriptCanOpenWindowsAutomatically = true
                                settings.userAgentString = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"

                                webChromeClient = android.webkit.WebChromeClient()
                                webViewClient = object : android.webkit.WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: android.webkit.WebView?,
                                        request: android.webkit.WebResourceRequest?
                                    ): Boolean {
                                        val url = request?.url?.toString() ?: ""
                                        if (url.startsWith(redirectUri)) {
                                            val uri = Uri.parse(url)
                                            val code = uri.getQueryParameter("code")
                                            if (code != null) {
                                                onCodeReceived(code)
                                            }
                                            return true
                                        }
                                        return false
                                    }

                                    override fun onReceivedError(
                                        view: android.webkit.WebView?,
                                        request: android.webkit.WebResourceRequest?,
                                        error: android.webkit.WebResourceError?
                                    ) {
                                        super.onReceivedError(view, request, error)
                                        if (request?.isForMainFrame == true) {
                                            webViewError = "ERR_NAME_NOT_RESOLVED"
                                        }
                                    }
                                }
                                loadUrl(authUrl)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

val Mona12Font = FontFamily(Font(R.font.mona12))

val ColorCyan = Color(0xFF00E5FF)
val ColorBarraInferior = Color(0xFF1A262C)
val ColorMorado = Color(0xFFB388FF)
