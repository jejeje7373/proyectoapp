package com.example.myapplication.view.screen

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

class GbaActivity : ComponentActivity() {

    private lateinit var webViewGba: WebView
    private lateinit var txtTitleGba: TextView
    private lateinit var btnSpeedGba: Button
    private var esVelocidadX2 = false

    private val romPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.data
        if (uri != null) {
            lifecycleScope.launch {
                val fileName = obtenerNombreArchivo(uri)
                txtTitleGba.text = fileName
                val ok = guardarRomLocalmente(uri)
                if (ok) {
                    webViewGba.evaluateJavascript("window.startGbaGame('$fileName');", null)
                    Log.d("GBA_ACTIVITY", "ROM '$fileName' cargada exitosamente.")
                }
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gba)

        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)

        val rootLayout: View? = findViewById(R.id.rootGbaLayout)
        if (rootLayout != null) {
            ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { v, insets ->
                val statusBarInset = insets.getInsets(WindowInsetsCompat.Type.statusBars())
                val navBarInset = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
                val imeInset = insets.getInsets(WindowInsetsCompat.Type.ime())
                val bottomPadding = maxOf(navBarInset.bottom, imeInset.bottom)
                v.setPadding(
                    v.paddingLeft,
                    statusBarInset.top,
                    v.paddingRight,
                    bottomPadding
                )
                insets
            }
        }

        webViewGba = findViewById(R.id.webViewGba)
        txtTitleGba = findViewById(R.id.txtTitleGba)
        btnSpeedGba = findViewById(R.id.btnSpeedGba)

        val btnBackGba: ImageButton = findViewById(R.id.btnBackGba)
        val btnLoadRom: Button = findViewById(R.id.btnLoadRom)

        btnBackGba.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        btnLoadRom.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
                putExtra(Intent.EXTRA_LOCAL_ONLY, true)
            }
            val chooser = Intent.createChooser(intent, "Seleccionar archivo .GBA")
            romPickerLauncher.launch(chooser)
        }

        btnSpeedGba.setOnClickListener {
            esVelocidadX2 = !esVelocidadX2
            val speedVal = if (esVelocidadX2) 2.0 else 1.0
            btnSpeedGba.text = if (esVelocidadX2) "2X" else "1X"
            webViewGba.evaluateJavascript("window.setGbaSpeed();", null)
        }

        // Configuración de WebView NATIVO con soporte para teclado virtual (cheats) y adaptabilidad
        webViewGba.apply {
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            isFocusable = true
            isFocusableInTouchMode = true
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            settings.allowFileAccessFromFileURLs = true
            settings.allowUniversalAccessFromFileURLs = true
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

            webChromeClient = object : android.webkit.WebChromeClient() {
                override fun onJsAlert(view: WebView?, url: String?, message: String?, result: android.webkit.JsResult?): Boolean {
                    android.app.AlertDialog.Builder(this@GbaActivity)
                        .setMessage(message ?: "")
                        .setPositiveButton("OK") { _, _ -> result?.confirm() }
                        .setOnCancelListener { result?.cancel() }
                        .show()
                    return true
                }
                override fun onJsPrompt(
                    view: WebView?,
                    url: String?,
                    message: String?,
                    defaultValue: String?,
                    result: android.webkit.JsPromptResult?
                ): Boolean {
                    val input = android.widget.EditText(this@GbaActivity).apply {
                        setText(defaultValue ?: "")
                        selectAll()
                        inputType = android.text.InputType.TYPE_CLASS_TEXT
                    }
                    android.app.AlertDialog.Builder(this@GbaActivity)
                        .setTitle("Ingresar truco")
                        .setMessage(message ?: "Código del truco:")
                        .setView(input)
                        .setPositiveButton("Confirmar") { _, _ -> result?.confirm(input.text.toString()) }
                        .setNegativeButton("Cancelar") { _, _ -> result?.cancel() }
                        .setOnCancelListener { result?.cancel() }
                        .show()
                    return true
                }
            }

            setOnTouchListener { v, event ->
                if (event.action == android.view.MotionEvent.ACTION_DOWN) {
                    if (!v.hasFocus()) {
                        v.requestFocus()
                    }
                }
                false
            }

            addJavascriptInterface(GbaBridge(this@GbaActivity), "GbaBridge")

            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    val lastRom = getSharedPreferences("gba_prefs", MODE_PRIVATE).getString("last_rom_name", null)
                    val romFile = File(filesDir, "current_rom.gba")
                    if (!lastRom.isNullOrEmpty() && romFile.exists() && romFile.length() > 0) {
                        txtTitleGba.text = lastRom
                        view?.evaluateJavascript("window.startGbaGame('$lastRom');", null)
                        Log.d("GBA_ACTIVITY", "Auto-reanudando ROM: $lastRom")
                    }
                }

                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?
                ): WebResourceResponse? {
                    val url = request?.url?.toString() ?: ""

                    if (url.contains("emulator.local/roms/") || url.contains("emulator.local/current_rom.gba")) {
                        val romFile = File(filesDir, "current_rom.gba")
                        if (romFile.exists() && romFile.length() > 0) {
                            val response = WebResourceResponse(
                                "application/octet-stream",
                                "UTF-8",
                                FileInputStream(romFile)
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
                            val stream = assets.open(assetPath)
                            return WebResourceResponse("application/json", "UTF-8", stream)
                        } catch (e: Exception) {
                            try {
                                val defaultStream = assets.open("gba/data/language/en-US.json")
                                return WebResourceResponse("application/json", "UTF-8", defaultStream)
                            } catch (ex: Exception) {
                                Log.e("GBA_ACTIVITY", "Aviso idioma local: ${ex.message}")
                            }
                        }
                    }

                    return super.shouldInterceptRequest(view, request)
                }
            }

            loadUrl("file:///android_asset/gba/index.html")
        }
    }

    override fun onPause() {
        super.onPause()
        try {
            // Solo sincronizar la batería (.sav) — NO guardar partida automáticamente al salir
            // ya que saveGbaState() al salir puede generar un estado corrupto
            webViewGba.evaluateJavascript("window.syncBatterySave();", null)
        } catch (e: Exception) {
            Log.e("GBA_ACTIVITY", "Error en sync batería: ${e.message}")
        }
    }

    private suspend fun guardarRomLocalmente(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val inputStream = contentResolver.openInputStream(uri) ?: return@withContext false
            val destFile = File(filesDir, "current_rom.gba")
            val outputStream = FileOutputStream(destFile)
            inputStream.copyTo(outputStream)
            outputStream.flush()
            outputStream.close()
            inputStream.close()
            val fileName = obtenerNombreArchivo(uri)
            getSharedPreferences("gba_prefs", MODE_PRIVATE).edit().putString("last_rom_name", fileName).apply()
            Log.d("GBA_ACTIVITY", "ROM (${destFile.length()} bytes) guardada en caché local.")
            true
        } catch (e: Exception) {
            Log.e("GBA_ACTIVITY", "Error copiando ROM a caché: ${e.message}", e)
            false
        }
    }

    private fun obtenerNombreArchivo(uri: Uri): String {
        var name = "Juego_GBA.gba"
        try {
            val cursor = contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val idx = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) name = it.getString(idx)
                }
            }
        } catch (e: Exception) {
            Log.e("GBA_ACTIVITY", "Aviso leyendo nombre ROM: ${e.message}")
        }
        return name
    }

    // Bridge nativo que persiste los save states y batería (.sav) en el disco interno permanente
    class GbaBridge(private val context: Context) {
        @JavascriptInterface
        fun saveBatteryFile(romName: String, base64Sav: String) {
            try {
                val savesDir = File(context.filesDir, "gba_saves").apply { mkdirs() }
                val cleanName = romName.replace("[^a-zA-Z0-9_-]".toRegex(), "_")
                val saveFile = File(savesDir, "$cleanName.sav")
                saveFile.writeText(base64Sav)
                Log.d("GBA_BRIDGE", "Batería (.sav) guardada en disco: ${saveFile.absolutePath} (${saveFile.length()} bytes)")
            } catch (e: Exception) {
                Log.e("GBA_BRIDGE", "Error guardando batería: ${e.message}", e)
            }
        }

        @JavascriptInterface
        fun getBatteryFile(romName: String): String {
            return try {
                val cleanName = romName.replace("[^a-zA-Z0-9_-]".toRegex(), "_")
                val saveFile = File(File(context.filesDir, "gba_saves"), "$cleanName.sav")
                if (saveFile.exists()) saveFile.readText() else ""
            } catch (e: Exception) {
                Log.e("GBA_BRIDGE", "Error leyendo batería: ${e.message}", e)
                ""
            }
        }

        @JavascriptInterface
        fun hasBatteryFile(romName: String): Boolean {
            val cleanName = romName.replace("[^a-zA-Z0-9_-]".toRegex(), "_")
            val saveFile = File(File(context.filesDir, "gba_saves"), "$cleanName.sav")
            return saveFile.exists() && saveFile.length() > 0
        }

        @JavascriptInterface
        fun saveStateToDisk(romName: String, base64State: String) {
            try {
                val savesDir = File(context.filesDir, "gba_saves").apply { mkdirs() }
                val cleanName = romName.replace("[^a-zA-Z0-9_-]".toRegex(), "_")
                val saveFile = File(savesDir, "$cleanName.state")
                saveFile.writeText(base64State)
                Log.d("GBA_BRIDGE", "Partida guardada en disco: ${saveFile.absolutePath} (${saveFile.length()} bytes)")
                (context as? Activity)?.runOnUiThread {
                    Toast.makeText(context, "💾 Partida guardada con éxito", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("GBA_BRIDGE", "Error guardando en disco: ${e.message}", e)
            }
        }

        @JavascriptInterface
        fun getSavedStateFromDisk(romName: String): String {
            return try {
                val cleanName = romName.replace("[^a-zA-Z0-9_-]".toRegex(), "_")
                val saveFile = File(File(context.filesDir, "gba_saves"), "$cleanName.state")
                if (saveFile.exists()) saveFile.readText() else ""
            } catch (e: Exception) {
                Log.e("GBA_BRIDGE", "Error leyendo de disco: ${e.message}", e)
                ""
            }
        }

        @JavascriptInterface
        fun hasSavedState(romName: String): Boolean {
            val cleanName = romName.replace("[^a-zA-Z0-9_-]".toRegex(), "_")
            val saveFile = File(File(context.filesDir, "gba_saves"), "$cleanName.state")
            return saveFile.exists() && saveFile.length() > 0
        }

        @JavascriptInterface
        fun showToast(message: String) {
            (context as? Activity)?.runOnUiThread {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
