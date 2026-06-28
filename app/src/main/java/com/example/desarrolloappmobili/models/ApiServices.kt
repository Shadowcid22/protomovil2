package com.example.composelearn.models

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    // La que ya tenías:
    @POST("/api/estudiantes")
    suspend fun registrarEstudiante(@Body estudiante: Estudiante): Response<Unit>

    // LA NUEVA para el login:
    @POST("/api/login")
    suspend fun loginEstudiante(@Body credentials: LoginRequest): Response<LoginResponse>
}