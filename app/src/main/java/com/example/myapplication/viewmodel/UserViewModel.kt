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

    fun loginConGoogle(context: Context, idToken: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = RetrofitClient.fastApiService.loginConGoogle(GoogleAuthRequest(idToken))
                if (response.isSuccessful && response.body() != null) {
                    val user = response.body()!!
                    currentUser = user
                    isLoggedIn = true
                    guardarSesion(context, user)
                    Log.d("USER_AUTH", "Login exitoso: ${user.email}")
                    onSuccess()
                } else {
                    val err = "Error ${response.code()}: ${response.errorBody()?.string()}"
                    errorMessage = "No se pudo iniciar sesión"
                    Log.e("USER_AUTH", err)
                    onError(err)
                }
            } catch (e: Exception) {
                errorMessage = "Error de conexión"
                Log.e("USER_AUTH", "Error en login: ${e.message}")
                onError(e.message ?: "Error desconocido")
            } finally {
                isLoading = false
            }
        }
    }

    fun continuarSinCuenta(context: Context) {
        // Modo invitado — funciones locales disponibles pero sin sincronización
        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("modo_invitado", true).apply()
        isLoggedIn = true // permitir pasar a la app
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
