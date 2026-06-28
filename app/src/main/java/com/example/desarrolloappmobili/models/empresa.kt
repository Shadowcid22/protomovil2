package com.example.desarrolloappmobili.models

import androidx.compose.ui.text.LinkAnnotation
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.bson.types.ObjectId
import java.net.URL

@Serializable
data class  empresa(

    @Contextual
    val id_empresa: ObjectId? = null,
    val nombre_empresa: String,
    val rutEmpresa: String,
    val direccion: String,
    val razonSocial: String,
    val telefono: Int,
    val email_contacto: String,
    val sector: String,
    @SerialName("sitio_web")
    val sitioWeb: URL,
    val Contresena: String,
)
