package com.example.desarrolloappmobili.models

import com.google.gson.annotations.SerializedName

data class OfertaPractica(
    @SerializedName("_id")
    val id_practica: String? = null,
    val id_empresa: String,
    val titulo: String,
    val descripcion: String,
    val requisitos: String,
    val region: String,
    val comuna: String,
    val area: String,
    val duracion_dias: Int,
    val fecha_inicio: String,
    val fecha_fin: String,
    val modalidad: String,
    val cupos_disponibles: Int,
    val pago_o_beneficios: String,
    val estado: String = "abierta",
    val preguntas_postulacion: List<String>
)