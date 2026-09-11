package com.example.myapplication.view.screen

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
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

        val rootLayout: View? = findViewById(R.id.rootGbaLayout)
        if (rootLayout != null) {
            ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { v, insets ->
                val statusBarInset = insets.getInsets(WindowInsetsCompat.Type.statusBars())
                val navBarInset = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
                v.setPadding(
                    v.paddingLeft,
                    statusBarInset.top + 4,
                    v.paddingRight,
                    navBarInset.bottom + 4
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
            webViewGba.evaluateJavascript("window.setGbaSpeed($speedVal);", null)
        }



        // Configuración de WebView NATIVO e independiente fuera de Compose
        webViewGba.apply {
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            settings.allowFileAccessFromFileURLs = true
            settings.allowUniversalAccessFromFileURLs = true
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    val lastRom = getSharedPreferences("gba_prefs", MODE_PRIVATE).getString("last_rom_name", null)
                    val romFile = File(cacheDir, "current_rom.gba")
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
                        val romFile = File(cacheDir, "current_rom.gba")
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

    private suspend fun guardarRomLocalmente(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val inputStream = contentResolver.openInputStream(uri) ?: return@withContext false
            val destFile = File(cacheDir, "current_rom.gba")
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
            Log.e("GBA_ACTIVITY", "Error obteniendo nombre de archivo: ${e.message}")
        }
        return name
    }

    override fun onPause() {
        super.onPause()
        webViewGba.onPause()
    }

    override fun onResume() {
        super.onResume()
        webViewGba.onResume()
    }

    override fun onDestroy() {
        webViewGba.destroy()
        super.onDestroy()
    }
}
