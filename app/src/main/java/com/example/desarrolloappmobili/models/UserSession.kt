package com.example.desarrolloappmobili.data

object UserSession {
    // Aquí se guardará el ID de la empresa de forma global
    var id_empresa: String? = null

    // Función para limpiar la sesión cuando hagan Logout
    fun cerrarSesion() {
        id_empresa = null
    }
}

object SessionManager {
    var idEstudiante: String? = null
    var nombreEstudiante: String? = null
    var correoEstudiante: String? = null

    fun guardarSesionEstudiante(id: String, nombre: String, correo: String) {
        idEstudiante = id
        nombreEstudiante = nombre
        correoEstudiante = correo
    }

    fun cerrarSesion() {
        idEstudiante = null
        nombreEstudiante = null
        correoEstudiante = null
    }
}
