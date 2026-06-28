package com.example.desarrolloappmobili.models

import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import org.bson.types.ObjectId

@Serializable
data class Estudiante(
    @Contextual
    val idEstudiante: ObjectId? = null,
    val nombre: String,
    val apellido: String,
    val correo: String,
    val telefono: String,
    val rut: String,
    val colegio: String,
    val especialidad: String,
    val contrasena: String,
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
    val nombre: String,
    val correo: String,
    val rut: String
)
