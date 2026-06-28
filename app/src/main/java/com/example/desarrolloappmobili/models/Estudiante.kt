package com.example.composelearn.models

import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import org.bson.types.ObjectId


    @Serializable
    data class  Estudiante(

        @Contextual
        val idEstudiante: ObjectId? = null,
        val nombre: String,
        val apellido: String,
        val correo: String,
        val telefono: String,
        val rut: String,
        val colegio: String,
        val especialidad: String,
        /* @SerialName("cv_url")
         val cvUrl: String,*/
        val contrasena: String,
    )
// Lo que enviamos al servidor
data class LoginRequest(
    val correo: String,
    val contrasena: String
)

// Lo que el servidor nos responde
data class LoginResponse(
    val mensaje: String,
    val usuario: UsuarioData? // Puede ser nulo si hay error
)

data class UsuarioData(
    val nombre: String,
    val correo: String,
    val rut: String
)

