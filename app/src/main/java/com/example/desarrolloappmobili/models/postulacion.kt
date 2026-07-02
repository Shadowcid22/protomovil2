package com.example.desarrolloappmobili.models

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class Postulacion(
    @SerializedName("_id") val id_postulacion: String? = null,
    val id_estudiante: String,
    val id_practica: String,
    val id_empresa: String, // Agregamos id_empresa para facilitar la búsqueda
    val carta_presentacion: String,
    val estado: String = "pendiente",
    val fecha_postulacion: String? = null
)
