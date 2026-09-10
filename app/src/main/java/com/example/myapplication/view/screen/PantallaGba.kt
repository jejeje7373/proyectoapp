package com.example.myapplication.view.screen

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.util.Base64
import android.util.Log
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.myapplication.Mona12Font
import com.example.myapplication.view.components.BarraInferiorReproductor
import com.example.myapplication.viewmodel.SpotifyViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PantallaGba(
    viewModel: SpotifyViewModel,
    onBack: () -> Unit,
    onNavigateToPlayer: () -> Unit = {},
    onNavigateToConverter: () -> Unit = {},
    onNavigateToPlaylists: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var savedRomName by rememberSaveable { mutableStateOf<String?>(null) }
    var isLoadingRom by remember { mutableStateOf(false) }

    var mostrarMenuTop by remember { mutableStateOf(false) }
    var esVelocidadX2 by remember { mutableStateOf(false) }
    var mostrarConfirmacionSalir by remember { mutableStateOf(false) }

    // Interceptar botón atrás del sistema para pedir confirmación
    BackHandler(enabled = true) {
        mostrarConfirmacionSalir = true
    }

    // Selector mediante Intent Chooser
    val romIntentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.data
        if (uri != null) {
            isLoadingRom = true
            scope.launch {
                val fileName = obtenerNombreArchivo(context, uri)
                val ok = guardarRomLocalmente(context, uri)
                if (ok && webViewInstance != null) {
                    savedRomName = fileName
                    val jsCode = "window.startGbaGame('$fileName');"
                    webViewInstance?.evaluateJavascript(jsCode, null)
                    Log.d("GBA_EMULATOR", "ROM '$fileName' cargada en EmulatorJS.")
                } else {
                    Log.e("GBA_EMULATOR", "Error leyendo/copiando la ROM seleccionada.")
                }
                isLoadingRom = false
            }
        }
    }

    DisposableEffect(Unit) {
        val window = (context as? android.app.Activity)?.window
        window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED)
        onDispose {
            window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED)
            webViewInstance?.onPause()
            webViewInstance?.destroy()
        }
    }

    Scaffold(
        containerColor = Color.Black
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .statusBarsPadding()
                .navigationBarsPadding()
                .background(Color.Black)
                .padding(horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { mostrarConfirmacionSalir = true }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.Cyan)
                }

                Text(
                    text = savedRomName ?: "EMULADOR GBA",
                    color = Color.White,
                    fontFamily = Mona12Font,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1
                )

                // Menú de 3 puntos transparente arriba a la derecha
                Box {
                    IconButton(
                        onClick = { mostrarMenuTop = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Opciones",
                            tint = Color.Cyan
                        )
                    }

                    DropdownMenu(
                        expanded = mostrarMenuTop,
                        onDismissRequest = { mostrarMenuTop = false },
                        modifier = Modifier.background(Color(0xFF1E1E1E))
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (esVelocidadX2) "⚡ Velocidad: NORMAL (1x)" else "🚀 Velocidad: X2 (2x)",
                                    color = Color.Cyan,
                                    fontFamily = Mona12Font,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            onClick = {
                                esVelocidadX2 = !esVelocidadX2
                                val speedVal = if (esVelocidadX2) 2.0 else 1.0
                                webViewInstance?.evaluateJavascript("window.setGbaSpeed($speedVal);", null)
                                mostrarMenuTop = false
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "📁 Cambiar ROM (.gba)",
                                    color = Color.White,
                                    fontFamily = Mona12Font,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            onClick = {
                                mostrarMenuTop = false
                                val intent = android.content.Intent(android.content.Intent.ACTION_GET_CONTENT).apply {
                                    addCategory(android.content.Intent.CATEGORY_OPENABLE)
                                    type = "*/*"
                                    putExtra(android.content.Intent.EXTRA_LOCAL_ONLY, true)
                                }
                                val chooser = android.content.Intent.createChooser(intent, "Seleccionar explorador o archivo .GBA")
                                romIntentLauncher.launch(chooser)
                            }
                        )
                    }
                }
            }

            // GBA Screen Canvas WebView
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.Black),
                shape = RoundedCornerShape(12.dp)
            ) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            setLayerType(android.view.View.LAYER_TYPE_SOFTWARE, null)
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.databaseEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            settings.allowFileAccess = true
                            settings.allowContentAccess = true
                            settings.allowFileAccessFromFileURLs = true
                            settings.allowUniversalAccessFromFileURLs = true
                            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

                            webChromeClient = object : android.webkit.WebChromeClient() {
                                override fun onConsoleMessage(consoleMessage: android.webkit.ConsoleMessage?): Boolean {
                                    Log.d("GBA_WEBVIEW_LOG", "${consoleMessage?.message()} -- line ${consoleMessage?.lineNumber()}")
                                    return true
                                }
                            }

                            webViewClient = object : WebViewClient() {
                                override fun shouldInterceptRequest(
                                    view: WebView?,
                                    request: android.webkit.WebResourceRequest?
                                ): android.webkit.WebResourceResponse? {
                                    val url = request?.url?.toString() ?: ""

                                    if (url.contains("emulator.local/current_rom.gba")) {
                                        val romFile = java.io.File(context.cacheDir, "current_rom.gba")
                                        if (romFile.exists() && romFile.length() > 0) {
                                            val response = android.webkit.WebResourceResponse(
                                                "application/octet-stream",
                                                "UTF-8",
                                                java.io.FileInputStream(romFile)
                                            )
                                            response.responseHeaders = mapOf(
                                                "Access-Control-Allow-Origin" to "*",
                                                "Access-Control-Allow-Methods" to "GET, OPTIONS",
                                                "Access-Control-Allow-Headers" to "*"
                                            )
                                            return response
                                        }
                                    }

                                    if (url.contains("emulatorjs.org") && url.contains("/language/")) {
                                        val langFileName = url.substringAfterLast("/")
                                        val assetPath = "gba/data/language/$langFileName"
                                        try {
                                            val stream = context.assets.open(assetPath)
                                            return android.webkit.WebResourceResponse(
                                                "application/json",
                                                "UTF-8",
                                                stream
                                            )
                                        } catch (e: Exception) {
                                            try {
                                                val defaultStream = context.assets.open("gba/data/language/en-US.json")
                                                return android.webkit.WebResourceResponse(
                                                    "application/json",
                                                    "UTF-8",
                                                    defaultStream
                                                )
                                            } catch (ex: Exception) {
                                                Log.e("GBA_EMULATOR", "Aviso idioma local: ${ex.message}")
                                            }
                                        }
                                    }

                                    return super.shouldInterceptRequest(view, request)
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    if (!savedRomName.isNullOrEmpty()) {
                                        view?.evaluateJavascript("window.startGbaGame('$savedRomName');", null)
                                    }
                                }
                            }
                            loadUrl("file:///android_asset/gba/index.html")
                            webViewInstance = this
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Controles virtuales del GBA
            GbaTouchControls(
                onSendKey = { key, isPressed ->
                    webViewInstance?.evaluateJavascript("window.sendGbaKey('$key', $isPressed);", null)
                }
            )

            Spacer(modifier = Modifier.height(4.dp))
        }

        // Diálogo de Confirmación para Salir del Emulador
        if (mostrarConfirmacionSalir) {
            AlertDialog(
                onDismissRequest = { mostrarConfirmacionSalir = false },
                title = {
                    Text("¿Salir del Emulador?", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = Mona12Font)
                },
                text = {
                    Text(
                        "Saldrás del emulador GBA y volverás a la pantalla principal de música.",
                        color = Color.LightGray,
                        fontSize = 13.sp,
                        fontFamily = Mona12Font
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            mostrarConfirmacionSalir = false
                            onBack()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF1744))
                    ) {
                        Text("SALIR", color = Color.White, fontWeight = FontWeight.Bold, fontFamily = Mona12Font)
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { mostrarConfirmacionSalir = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                    ) {
                        Text("CONTINUAR JUGANDO", color = Color.LightGray, fontFamily = Mona12Font)
                    }
                },
                containerColor = Color(0xFF1E1E1E),
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

@Composable
fun GbaTouchControls(
    onSendKey: (String, Boolean) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Gatillos L y R
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            GbaTouchButton(text = "L", onClickKey = "L", onSendKey = onSendKey, modifier = Modifier.width(90.dp).height(38.dp), color = Color(0xFF2C2C2C))
            GbaTouchButton(text = "R", onClickKey = "R", onSendKey = onSendKey, modifier = Modifier.width(90.dp).height(38.dp), color = Color(0xFF2C2C2C))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Cruceta D-Pad
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                GbaTouchButton(icon = Icons.Default.ArrowUpward, onClickKey = "UP", onSendKey = onSendKey, modifier = Modifier.size(44.dp), color = Color(0xFF1F1F1F))
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    GbaTouchButton(icon = Icons.Default.ArrowBack, onClickKey = "LEFT", onSendKey = onSendKey, modifier = Modifier.size(44.dp), color = Color(0xFF1F1F1F))
                    Box(modifier = Modifier.size(44.dp).background(Color(0xFF121212)))
                    GbaTouchButton(icon = Icons.Default.ArrowForward, onClickKey = "RIGHT", onSendKey = onSendKey, modifier = Modifier.size(44.dp), color = Color(0xFF1F1F1F))
                }
                GbaTouchButton(icon = Icons.Default.ArrowDownward, onClickKey = "DOWN", onSendKey = onSendKey, modifier = Modifier.size(44.dp), color = Color(0xFF1F1F1F))
            }

            // Botones A y B
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GbaTouchButton(text = "B", onClickKey = "B", onSendKey = onSendKey, modifier = Modifier.size(52.dp), color = Color(0xFFFF1744))
                GbaTouchButton(text = "A", onClickKey = "A", onSendKey = onSendKey, modifier = Modifier.size(52.dp), color = Color(0xFF00E5FF), textColor = Color.Black)
            }
        }

        // Botones Start y Select
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GbaTouchButton(text = "SELECT", onClickKey = "SELECT", onSendKey = onSendKey, modifier = Modifier.width(80.dp).height(32.dp), color = Color(0xFF1A1A1A), fontSize = 10)
            Spacer(modifier = Modifier.width(20.dp))
            GbaTouchButton(text = "START", onClickKey = "START", onSendKey = onSendKey, modifier = Modifier.width(80.dp).height(32.dp), color = Color(0xFF1A1A1A), fontSize = 10)
        }
    }
}

@Composable
fun GbaTouchButton(
    text: String? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClickKey: String,
    onSendKey: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Color.DarkGray,
    textColor: Color = Color.White,
    fontSize: Int = 14
) {
    val interactionSource = remember { MutableInteractionSource() }

    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> onSendKey(onClickKey, true)
                is PressInteraction.Release -> onSendKey(onClickKey, false)
                is PressInteraction.Cancel -> onSendKey(onClickKey, false)
            }
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color)
            .clickable(interactionSource = interactionSource, indication = null) {},
        contentAlignment = Alignment.Center
    ) {
        if (text != null) {
            Text(text = text, color = textColor, fontWeight = FontWeight.Bold, fontSize = fontSize.sp, fontFamily = Mona12Font)
        } else if (icon != null) {
            Icon(imageVector = icon, contentDescription = onClickKey, tint = Color.Cyan)
        }
    }
}

private suspend fun guardarRomLocalmente(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
    try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return@withContext false
        val destFile = java.io.File(context.cacheDir, "current_rom.gba")
        val outputStream = java.io.FileOutputStream(destFile)
        inputStream.copyTo(outputStream)
        outputStream.flush()
        outputStream.close()
        inputStream.close()
        Log.d("GBA_EMULATOR", "ROM guardada en caché local (${destFile.length()} bytes)")
        true
    } catch (e: Exception) {
        Log.e("GBA_EMULATOR", "Error copiando ROM a caché local: ${e.message}", e)
        false
    }
}

private fun obtenerNombreArchivo(context: Context, uri: Uri): String {
    var name = "Juego_GBA.gba"
    try {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val idx = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) name = it.getString(idx)
            }
        }
    } catch (e: Exception) {
        Log.e("GBA_EMULATOR", "Error obteniendo nombre de archivo: ${e.message}")
    }
    return name
}
