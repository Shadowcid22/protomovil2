package com.example.desarrolloappmobili.models

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import org.bson.types.ObjectId

@Serializable
data class Empresa(
    @Contextual
    val id_empresa: ObjectId? = null,
    val nombre_empresa: String,
    val rut_empresa: String,
    val direccion: String,
    val telefono: String,
    val correo_contacto: String,
    val rubro: String,
    val sitio_web: String,
    val contrasena: String,
)

data class loginEmpresaRequest(
    @SerializedName("rut_empresa") val rut_empresa: String,
    @SerializedName("contrasena") val contrasena: String
)

data class LoginEmpresaResponse(
    @SerializedName("mensaje") val mensaje: String?,
    @SerializedName("usuario") val usuario: UsuarioDataEmpresa?
)

data class UsuarioDataEmpresa(
    @SerializedName("nombre") val nombre: String?, // Nombre de la empresa (Shadow Garden)
    @SerializedName("correo") val correo: String?, // Correo de contacto
    @SerializedName("rut_empresa") val rut_empresa: String?,
    @SerializedName("id_empresa") val id_empresa_api: String?,
    @SerializedName("_id") val _id: String?
) {
    fun obtenerId(): String? = id_empresa_api ?: _id
}
