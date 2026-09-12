package com.example.myapplication.viewmodel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.model.GoogleAuthRequest
import com.example.myapplication.model.RetrofitClient
import com.example.myapplication.model.UserProfileResponse
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import kotlinx.coroutines.launch

class UserViewModel : ViewModel() {

    var currentUser by mutableStateOf<UserProfileResponse?>(null)
        private set

    var isLoggedIn by mutableStateOf(false)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    // Email del usuario activo (Google o modo libre)
    val userEmail: String get() = currentUser?.email ?: ""
    val displayName: String get() = currentUser?.display_name ?: "Invitado"
    val pictureUrl: String get() = currentUser?.picture_url ?: ""

    fun cargarSesionGuardada(context: Context) {
        try {
            val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
            val email = prefs.getString("user_email", "") ?: ""
            val displayName = prefs.getString("user_display_name", "") ?: ""
            val pictureUrl = prefs.getString("user_picture_url", "") ?: ""
            val createdAt = prefs.getString("user_created_at", "") ?: ""
            val lastLogin = prefs.getString("user_last_login", "") ?: ""

            if (email.isNotEmpty()) {
                currentUser = UserProfileResponse(
                    email = email,
                    display_name = displayName,
                    picture_url = pictureUrl,
                    created_at = createdAt,
                    last_login = lastLogin
                )
                isLoggedIn = true
                Log.d("USER_AUTH", "Sesión restaurada para: $email")
            }
        } catch (e: Exception) {
            Log.e("USER_AUTH", "Error cargando sesión: ${e.message}")
        }
    }

    fun procesarCuentaGoogle(context: Context, account: GoogleSignInAccount, idToken: String?) {
        val email = account.email ?: ""
        val name = account.displayName ?: if (email.contains("@")) email.substringBefore("@") else "Usuario"
        val photo = account.photoUrl?.toString() ?: ""

        val localProfile = UserProfileResponse(
            email = email,
            display_name = name,
            picture_url = photo,
            created_at = "",
            last_login = ""
        )

        // 1. Inmediatamente actualizar estado de Compose para pasar al Paso 2 sin esperar al servidor
        currentUser = localProfile
        isLoggedIn = true
        guardarSesion(context, localProfile)
        Log.d("USER_AUTH", "Google Sign-In local exitoso para: $email")

        // 2. Sincronizar en segundo plano con el servidor FastAPI
        if (!idToken.isNullOrEmpty()) {
            viewModelScope.launch {
                try {
                    val response = RetrofitClient.fastApiService.loginConGoogle(GoogleAuthRequest(idToken))
                    if (response.isSuccessful && response.body() != null) {
                        val serverProfile = response.body()!!
                        currentUser = serverProfile
                        guardarSesion(context, serverProfile)
                        Log.d("USER_AUTH", "Usuario sincronizado con servidor: ${serverProfile.email}")
                    } else {
                        Log.w("USER_AUTH", "Aviso respuesta servidor: ${response.code()}")
                    }
                } catch (e: Exception) {
                    Log.w("USER_AUTH", "Error sincronizando con servidor (offline): ${e.message}")
                }
            }
        }
    }

    fun continuarSinCuenta(context: Context) {
        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("modo_invitado", true).apply()
        isLoggedIn = true
        currentUser = null
        Log.d("USER_AUTH", "Modo invitado activado")
    }

    fun logout(context: Context) {
        currentUser = null
        isLoggedIn = false
        try {
            val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
            prefs.edit().clear().apply()
        } catch (e: Exception) {
            Log.e("USER_AUTH", "Error en logout: ${e.message}")
        }
    }

    private fun guardarSesion(context: Context, user: UserProfileResponse) {
        try {
            val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
            prefs.edit()
                .putString("user_email", user.email)
                .putString("user_display_name", user.display_name)
                .putString("user_picture_url", user.picture_url ?: "")
                .putString("user_created_at", user.created_at)
                .putString("user_last_login", user.last_login)
                .putBoolean("modo_invitado", false)
                .apply()
        } catch (e: Exception) {
            Log.e("USER_AUTH", "Error guardando sesión: ${e.message}")
        }
    }
}
