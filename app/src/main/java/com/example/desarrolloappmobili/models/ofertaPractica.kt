package com.example.desarrolloappmobili.models

import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.bson.types.ObjectId
import java.util.Date

@Serializable
data class ofertaPractica (

    @Contextual
    val id_oferta_practica: ObjectId? =null,
    val id_empresa: ObjectId,
    val titulo: String,
    val descripcion: String,
    val area: String,
    @SerialName("duracion_dias")
    val duracionDias: Int,
    val modalidad: String,
    @SerialName("fecha_inicial")
    val fechaInicial: Date,
    @SerialName("fecha_final")
    val fechaFin: Date,
    @SerialName("cupos_disponibles")
    val cuposDisponibles: Int,
    val estado: Boolean,
    val pago: String,




)