package com.example.desarrolloappmobili.models

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.bson.types.ObjectId
import java.net.URL

@Serializable
data class  Empresa(

    @Contextual
    @SerializedName("_id")
    val id_empresa: String,
    val nombre_empresa: String,
    val rut_empresa: String,
    val direccion: String,
    //val razonSocial: String,
    val telefono: String,
    val correo_contacto: String,
    val rubro: String,
    val sitio_web: String,
    val contrasena: String,
)

data class  loginEmpresaRequest(
    val rut_empresa: String,
    val contrasena: String,

)

data class LoginEmpresaResponse(
    @SerializedName("mensaje") val mensaje: String?,
    @SerializedName("usuario") val usuario: UsuarioDataEmpresa?
)

data class UsuarioDataEmpresa(
    @SerializedName("nombre") val nombre: String?,
    @SerializedName("correo") val correo: String?,
    @SerializedName("rut_empresa") val rut_empresa: String?,
    // Este nombre DEBE coincidir exactamente con el del backend:
    @SerializedName("id_empresa") val id_empresa: String?
)