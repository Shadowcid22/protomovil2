package com.example.desarrolloappmobili.models

import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.bson.types.ObjectId
import java.net.URL

@Serializable
data class  Empresa(

    @Contextual
    val id_empresa: ObjectId? = null,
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
    val mensaje: String,
    val usuario: UsuarioEmpresaData?,
    val id_empresa: String = ""

)

data class UsuarioEmpresaData(
    val nombre: String,
    val correo: String,
    val rut: String
)