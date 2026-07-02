package com.example.desarrolloappmobili.data

object UserSession {
    // Datos de la empresa conectada
    var id_empresa: String? = null
    var nombre_empresa: String? = null
    var nombre_usuario_empresa: String? = null

    fun guardarSesionEmpresa(id: String, nombreEmpresa: String, nombreUsuario: String) {
        id_empresa = id
        nombre_empresa = nombreEmpresa
        nombre_usuario_empresa = nombreUsuario
    }

    // Función para limpiar la sesión cuando hagan Logout
    fun cerrarSesion() {
        id_empresa = null
        nombre_empresa = null
        nombre_usuario_empresa = null
    }
}

object SessionManager {
    var idEstudiante: String? = null
    var nombreEstudiante: String? = null
    var correoEstudiante: String? = null
    var especialidadEstudiante: String? = null

    fun guardarSesionEstudiante(id: String, nombre: String, correo: String, especialidad: String) {
        idEstudiante = id
        nombreEstudiante = nombre
        correoEstudiante = correo
        especialidadEstudiante = especialidad
    }

    fun cerrarSesion() {
        idEstudiante = null
        nombreEstudiante = null
        correoEstudiante = null
        especialidadEstudiante = null
    }
}
