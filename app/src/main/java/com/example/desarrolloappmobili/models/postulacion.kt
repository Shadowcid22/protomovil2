package com.example.desarrolloappmobili.models

import android.R
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.bson.types.ObjectId
import java.util.Date


@Serializable
    data class postulacion (
        @Contextual
        val id_postulacion: ObjectId? = null,
        //val estudiante: estudiante,
       val id_estudiante : String,
        val id_oferta_practica: String,
        @SerialName("fecha_postulacion")
        val fechaPostulacion: Date,
        val estado: String,
        val preguntas_postulacion: List<String>
    )

data class PostulacionRequest(
    val id_estudiante: String,
    val id_practica: String,
    val carta_presentacion: String,
    val estado: String = "pendiente"
)

// Lo que la API DEVUELVE
data class PostulacionResponse(
    @SerializedName("_id") val id_postulacion: String?,
    val id_estudiante: String,
    val id_practica: String,
    val carta_presentacion: String,
    val estado: String,
    val fecha_postulacion: String?
)