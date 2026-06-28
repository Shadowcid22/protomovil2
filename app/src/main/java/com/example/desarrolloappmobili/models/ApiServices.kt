package com.example.desarrolloappmobili.models

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("/api/estudiantes")
    suspend fun registrarEstudiante(@Body estudiante: Estudiante): Response<RegisterResponse>

    @POST("/api/login")
    suspend fun loginEstudiante(@Body credentials: LoginRequest): Response<LoginResponse>
}

data class RegisterResponse(
    val mensaje: String,
    val data: Estudiante?
)
