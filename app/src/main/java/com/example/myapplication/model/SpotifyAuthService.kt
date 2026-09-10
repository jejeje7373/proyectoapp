package com.example.myapplication.model

import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Header
import retrofit2.http.POST

data class SpotifyTokenResponse(
    val access_token: String,
    val refresh_token: String? = null,
    val expires_in: Int? = 3600
)

interface SpotifyAuthService {
    @FormUrlEncoded
    @POST("api/token")
    suspend fun obtenerToken(
        @Header("Authorization") headerAuth: String,
        @Field("grant_type") grantType: String = "authorization_code",
        @Field("code") code: String,
        @Field("redirect_uri") redirectUri: String
    ): Response<SpotifyTokenResponse>

    @FormUrlEncoded
    @POST("api/token")
    suspend fun refrescarToken(
        @Header("Authorization") headerAuth: String,
        @Field("grant_type") grantType: String = "refresh_token",
        @Field("refresh_token") refreshToken: String
    ): Response<SpotifyTokenResponse>
}
