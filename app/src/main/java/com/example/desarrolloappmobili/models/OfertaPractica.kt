package com.example.desarrolloappmobili.models

data class OfertaPractica(
    val id_empresa: String,
    val titulo: String,
    val descripcion: String,
    val requisitos: String,

    // --- LOS NUEVOS CAMPOS DE UBICACIÓN ---
    val region: String, // ¡Ojo! Mantenemos la 'R' mayúscula igual que en Node.js
    val comuna: String,
    // --------------------------------------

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