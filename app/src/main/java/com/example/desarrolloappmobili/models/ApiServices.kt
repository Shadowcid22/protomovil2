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
    @POST("api/estudiantes")
    suspend fun registrarEstudiante(@Body estudiante: Estudiante): Response<RegisterResponse>

    @POST("api/estudiantes/login")
    suspend fun loginEstudiante(@Body credentials: LoginRequest): Response<LoginResponse>

    @GET("api/practicas")
    suspend fun getTodasLasPracticas(): Response<List<OfertaPractica>>


    // --- RUTAS DE EMPRESA ---
    @POST("api/empresas")
    suspend fun registrarEmpresa(@Body empresa: Empresa): Response<RegisterResponse>

    @POST("api/empresas/login")
    suspend fun loginEmpresa(@Body credentials: loginEmpresaRequest): Response<LoginEmpresaResponse>

    @POST("api/practicas")
    suspend fun publicarPractica(@Body oferta: OfertaPractica): Response<RegisterResponse>

    @GET("api/practicas/empresa/{id_empresa}")
    suspend fun getPracticasPorEmpresa(
        @Path("id_empresa") idEmpresa: String
    ): Response<List<OfertaPractica>>

    @PUT("api/practicas/{id}")
    suspend fun updateOffer(
        @Path("id") idOferta: String,
        @Body oferta: OfertaPractica
    ): Response<ResponseBody>
    @POST("api/postulaciones")
    suspend fun registrarPostulacion(@Body postulacion: PostulacionRequest): Response<PostulacionResponse>

    @GET("api/postulaciones/estudiante/{id_estudiante}")
    suspend fun getPostulacionesPorEstudiante(
        @Path("id_estudiante") idEstudiante: String
    ): Response<List<PostulacionResponse>>
}

data class RegisterResponse(
    val mensaje: String,
    val data: Estudiante?
)
