package com.example.desarrolloappmobili.models

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    // --- RUTAS DE ESTUDIANTE ---
    @POST("/api/estudiantes")
    suspend fun registrarEstudiante(@Body estudiante: Estudiante): Response<RegisterResponse>

    @POST("/api/estudiantes/login") // <-- CORREGIDO
    suspend fun loginEstudiante(@Body credentials: LoginRequest): Response<LoginResponse>


    // --- RUTAS DE EMPRESA ---
    @POST("/api/empresas")
    suspend fun registrarEmpresa(@Body empresa: Empresa): Response<RegisterResponse>

    @POST("/api/empresas/login") // <-- CORREGIDO
    suspend fun loginEmpresa(@Body credentials: loginEmpresaRequest): Response<LoginEmpresaResponse>

    @POST("/api/practicas")
    suspend fun publicarPractica(@Body oferta: OfertaPractica): Response<RegisterResponse>

}
data class RegisterResponse(
    val mensaje: String,
    val data: Estudiante?
)
