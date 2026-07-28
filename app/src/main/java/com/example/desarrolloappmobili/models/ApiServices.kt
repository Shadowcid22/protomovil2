package com.example.desarrolloappmobili.models

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // --- ESTUDIANTE ---
    @POST("api/estudiantes")
    suspend fun registrarEstudiante(@Body estudiante: Estudiante): Response<ResponseBody>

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

    @PUT("api/estudiantes/{id}")
    suspend fun updateEstudiante(
        @Path("id") id: String,
        @Body estudiante: Estudiante
    ): Response<ResponseBody>

    @DELETE("api/estudiantes/{id}")
    suspend fun deleteEstudiante(
        @Path("id") id: String
    ): Response<ResponseBody>

    @GET("api/estudiantes/institucion/{id_institucion}")
    suspend fun getEstudiantesPorInstitucion(
        @Path("id_institucion") idInstitucion: String
    ): Response<List<Estudiante>>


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


    // --- INSTITUCIÓN ---
    @POST("api/instituciones")
    suspend fun registrarInstitucion(@Body institucion: Institucion): Response<ResponseBody>

    @POST("api/instituciones/login")
    suspend fun loginInstitucion(@Body credentials: LoginInstitucionRequest): Response<LoginInstitucionResponse>

    @GET("api/postulaciones/institucion/{id_institucion}")
    suspend fun getPostulacionesPorInstitucion(
        @Path("id_institucion") idInstitucion: String
    ): Response<List<Postulacion>>
}

data class RegisterResponse(
    val mensaje: String,
    val data: Estudiante?
)
