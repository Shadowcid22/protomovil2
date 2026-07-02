package com.example.desarrolloappmobili.data

object UserSession {
    // Aquí se guardará el ID de la empresa de forma global
    var id_empresa: String? = null

    // Función para limpiar la sesión cuando hagan Logout
    fun cerrarSesion() {
        id_empresa = null
    }
}
