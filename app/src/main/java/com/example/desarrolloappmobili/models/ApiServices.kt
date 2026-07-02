package com.example.desarrolloappmobili.models

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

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

    @POST("/api/practicas/{_id}")
    suspend fun publicarPractica(@Body oferta: OfertaPractica): Response<RegisterResponse>
    // Vinculado con el punto 3 (Obtener las ofertas de la sesión activa)
    @GET("api/practicas/empresa/{id_empresa}")
    suspend fun getPracticasPorEmpresa(
        @Path("id_empresa") idEmpresa: String
    ): Response<List<OfertaPractica>>

    // Vinculado con el punto 4 (Modificar los cambios del formulario)
    @PUT("api/practicas/{id}")
    suspend fun updateOffer(
        @Path("id") idOferta: String,
        @Body oferta: OfertaPractica
    ): Response<ResponseBody>

}
data class RegisterResponse(
    val mensaje: String,
    val data: Estudiante?
)
