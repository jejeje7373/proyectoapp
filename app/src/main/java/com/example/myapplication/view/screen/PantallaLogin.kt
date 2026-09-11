package com.example.myapplication.view.screen

import android.app.Activity
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.viewmodel.UserViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

// IMPORTANTE: Reemplaza este valor con tu WEB Client ID de Google Console
private const val WEB_CLIENT_ID = "909564657811-r1dourijqoml97s7v1d0u618hhbtq76r.apps.googleusercontent.com"

@Composable
fun PantallaLogin(
    userViewModel: UserViewModel,
    onLoginExitoso: () -> Unit
) {
    val context = LocalContext.current
    var errorMsg by remember { mutableStateOf<String?>(null) }

    // Launcher para el Intent de Google Sign-In
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            try {
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                val account = task.getResult(ApiException::class.java)
                val idToken = account?.idToken
                if (idToken != null) {
                    userViewModel.loginConGoogle(
                        context = context,
                        idToken = idToken,
                        onSuccess = { onLoginExitoso() },
                        onError = { err ->
                            errorMsg = "Error al iniciar sesión: $err"
                            Log.e("LOGIN", err)
                        }
                    )
                } else {
                    errorMsg = "No se recibió token de Google"
                }
            } catch (e: ApiException) {
                errorMsg = "Error Google: ${e.statusCode}"
                Log.e("LOGIN", "Google Sign-In failed: ${e.statusCode}")
            }
        }
    }

    fun iniciarGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(WEB_CLIENT_ID)
            .requestEmail()
            .requestProfile()
            .build()
        val client = GoogleSignIn.getClient(context, gso)
        client.signOut().addOnCompleteListener {
            googleSignInLauncher.launch(client.signInIntent)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0A0A0F), Color(0xFF101830), Color(0xFF0A0A0F)))
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            // Logo / Título
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF00E5FF).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text("🎮", fontSize = 42.sp)
            }

            Text(
                text = "MusicApp",
                color = Color(0xFF00E5FF),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Inicia sesión para sincronizar
tus partidas y lista de música",
                color = Color.LightGray,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Botón Google
            Button(
                onClick = { iniciarGoogleSignIn() },
                enabled = !userViewModel.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (userViewModel.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color(0xFF4285F4),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("G", color = Color(0xFF4285F4), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        "Continuar con Google",
                        color = Color(0xFF1A1A1A),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                }
            }

            // Mensaje de error
            errorMsg?.let {
                Text(it, color = Color.Red, fontSize = 12.sp, textAlign = TextAlign.Center)
            }

            // Botón modo invitado
            TextButton(onClick = {
                userViewModel.continuarSinCuenta(context)
                onLoginExitoso()
            }) {
                Text(
                    "Continuar sin cuenta",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        }
    }
}
