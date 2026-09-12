package com.example.myapplication.view.screen

import android.app.Activity
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import coil.compose.AsyncImage
import com.example.myapplication.Mona12Font
import com.example.myapplication.viewmodel.SpotifyViewModel
import com.example.myapplication.viewmodel.UserViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

private const val WEB_CLIENT_ID = "909564657811-r1dourijqoml97s7v1d0u618hhbtq76r.apps.googleusercontent.com"

@Composable
fun PantallaLogin(
    userViewModel: UserViewModel,
    spotifyViewModel: SpotifyViewModel,
    onConectarSpotify: () -> Unit,
    onContinuarHome: () -> Unit
) {
    val context = LocalContext.current
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val tokenActual = spotifyViewModel.tokenActual
    val modoLibre = spotifyViewModel.modoLibreActivo

    // Si ya conectó Spotify o activó modo libre, navegar a Home automáticamente
    LaunchedEffect(tokenActual, modoLibre) {
        if (tokenActual.isNotEmpty() || modoLibre) {
            onContinuarHome()
        }
    }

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
                        onSuccess = {
                            errorMsg = null
                            Log.d("LOGIN", "Google Login OK: ${userViewModel.userEmail}")
                        },
                        onError = { err ->
                            errorMsg = "Error al verificar sesión: $err"
                            Log.e("LOGIN", err)
                        }
                    )
                } else {
                    errorMsg = "No se recibió token de Google"
                }
            } catch (e: ApiException) {
                errorMsg = "Error Google (${e.statusCode})"
                Log.e("LOGIN", "Google Sign-In failed: ${e.statusCode}")
            }
        }
    }

    fun iniciarGoogleSignIn() {
        errorMsg = null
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
                Brush.verticalGradient(
                    listOf(Color(0xFF070B14), Color(0xFF0F1A2E), Color(0xFF070B14))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
        ) {
            // PASO 1: PRIMERO INICIO DE SESIÓN CON GOOGLE
            if (!userViewModel.isLoggedIn) {
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00E5FF).copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🎮", fontSize = 40.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "MusicApp",
                    color = Color(0xFF00E5FF),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = Mona12Font
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Inicia sesión con tu cuenta de Google para sincronizar tus partidas de Tetris, GBA y listas.",
                    color = Color.LightGray,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    fontFamily = Mona12Font,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = { iniciarGoogleSignIn() },
                    enabled = !userViewModel.isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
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
                            color = Color(0xFF1F1F1F),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }
                }

                errorMsg?.let {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(it, color = Color(0xFFFF5252), fontSize = 12.sp, textAlign = TextAlign.Center, fontFamily = Mona12Font)
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = {
                    userViewModel.continuarSinCuenta(context)
                }) {
                    Text(
                        "Continuar como invitado",
                        color = Color.Gray,
                        fontSize = 13.sp,
                        fontFamily = Mona12Font
                    )
                }
            } else {
                // PASO 2: LUEGO DE GOOGLE, APARECEN BOTONES DE SPOTIFY O MODO LIBRE
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + slideInVertically()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val pictureUrl = userViewModel.pictureUrl
                        if (pictureUrl.isNotEmpty()) {
                            AsyncImage(
                                model = pictureUrl,
                                contentDescription = "Foto",
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF00E5FF).copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("👤", fontSize = 34.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "¡Hola, ${userViewModel.displayName}!",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = Mona12Font
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "¿Cómo deseas escuchar música?",
                            color = Color(0xFF00E5FF),
                            fontSize = 14.sp,
                            fontFamily = Mona12Font
                        )

                        Spacer(modifier = Modifier.height(26.dp))

                        // Botón Conectar con Spotify
                        Button(
                            onClick = {
                                spotifyViewModel.desactivarModoLibre(context)
                                onConectarSpotify()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text("🟢 Conectar con Spotify", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, fontFamily = Mona12Font)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Botón Modo Libre / Invitado
                        Button(
                            onClick = {
                                spotifyViewModel.activarModoLibre(context)
                                onContinuarHome()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F2A30)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text("🎵 Modo Libre (YouTube / Descargas)", color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = Mona12Font)
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        TextButton(onClick = {
                            userViewModel.logout(context)
                        }) {
                            Text(
                                "Cambiar de cuenta de Google",
                                color = Color.Gray,
                                fontSize = 12.sp,
                                fontFamily = Mona12Font
                            )
                        }
                    }
                }
            }
        }
    }
}
