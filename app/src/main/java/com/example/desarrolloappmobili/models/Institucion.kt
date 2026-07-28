package com.example.desarrolloappmobili.models

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class Institucion(
    val id_institucion: String? = null,
    val nombre: String,
    val direccion: String,
    val rut: String,
    val telefono: String,
    val correo: String,
    val contrasena: String
)

data class LoginInstitucionRequest(
    val rut: String,
    val contrasena: String
)

data class LoginInstitucionResponse(
    val mensaje: String,
    val usuario: UsuarioDataInstitucion?
)

data class UsuarioDataInstitucion(
    // Quitamos el SerializedName porque tu Node.js ya lo envía con este nombre exacto
    val id_institucion: String,
    val nombre: String,
    val rut: String,
    val correo: String
)
