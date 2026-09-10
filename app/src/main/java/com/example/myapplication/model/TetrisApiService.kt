package com.example.myapplication.model

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface TetrisApiService {

    @GET("tetris/score/{email}")
    suspend fun obtenerPuntajeUsuario(
        @Path("email") email: String
    ): Response<TetrisScoreResponse>

    @POST("tetris/score")
    suspend fun guardarPuntaje(
        @Body request: TetrisScoreRequest
    ): Response<TetrisScoreResponse>

    @GET("tetris/leaderboard")
    suspend fun obtenerLeaderboard(
        @Query("limit") limit: Int = 10
    ): Response<List<TetrisLeaderboardItem>>
}
