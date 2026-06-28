package com.example.desarrolloappmobili.models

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
       val id_estudiante : ObjectId,

        val id_oferta_practica: ObjectId,
        @SerialName("fecha_postulacion")
        val fechaPostulacion: Date,
        val estado: Boolean,




    )