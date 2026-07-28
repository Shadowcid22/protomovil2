package com.example.desarrolloappmobili.models

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class Estudiante(
    @SerializedName("_id") val id_estudiante: String? = null,
    val nombre: String,
    val apellido: String,
    val correo: String, // Aunque no esté en tu esquema actual, es necesario para el login
    val telefono: String,
    val rut: String,
    val especialidad: String,
    val contrasena: String,
    val id_institucion: String? = null,
    val origen_registro: String = "AutoRegistro",
    val estado: String = "activo"
)

data class LoginRequest(
    val correo: String,
    val contrasena: String
)

data class LoginResponse(
    val mensaje: String,
    val usuario: UsuarioData?
)

data class UsuarioData(
    val id_estudiante: String,
    val nombre: String,
    val correo: String,
    val rut: String,
    val especialidad: String? = null,
    val id_institucion: String? = null
)
