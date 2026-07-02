package com.example.desarrolloappmobili.models

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // --- ESTUDIANTE ---
    @POST("api/estudiantes")
    suspend fun registrarEstudiante(@Body estudiante: Estudiante): Response<RegisterResponse>

    @POST("api/estudiantes/login")
    suspend fun loginEstudiante(@Body credentials: LoginRequest): Response<LoginResponse>

    @GET("api/practicas")
    suspend fun getTodasLasPracticas(): Response<List<OfertaPractica>>

    @POST("api/postulaciones")
    suspend fun registrarPostulacion(@Body postulacion: Postulacion): Response<ResponseBody>

    @GET("api/postulaciones/estudiante/{id_estudiante}")
    suspend fun getPostulacionesPorEstudiante(
        @Path("id_estudiante") idEstudiante: String
    ): Response<List<Postulacion>>

    // --- EMPRESA ---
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

    @DELETE("api/practicas/{id}")
    suspend fun deleteOffer(
        @Path("id") idOferta: String
    ): Response<ResponseBody>

    @GET("api/postulaciones/empresa/{id_empresa}")
    suspend fun getPostulacionesPorEmpresa(
        @Path("id_empresa") idEmpresa: String
    ): Response<List<Postulacion>>
}

data class RegisterResponse(
    val mensaje: String,
    val data: Estudiante?
)
