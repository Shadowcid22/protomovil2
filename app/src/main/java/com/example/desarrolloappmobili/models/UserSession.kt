package com.example.desarrolloappmobili.data

import com.example.desarrolloappmobili.models.OfertaPractica

object UserSession {
    // Datos de la empresa conectada
    var id_empresa: String? = null
    var nombre_empresa: String? = null
    var nombre_usuario_empresa: String? = null
    var rut_empresa: String? = null
    var correo_empresa: String? = null
    
    // Oferta seleccionada para editar
    var ofertaParaEditar: OfertaPractica? = null

    fun guardarSesionEmpresa(id: String, nombreEmpresa: String, nombreUsuario: String, rut: String, correo: String) {
        id_empresa = id
        nombre_empresa = nombreEmpresa
        nombre_usuario_empresa = nombreUsuario
        rut_empresa = rut
        correo_empresa = correo
    }

    // Función para limpiar la sesión cuando hagan Logout
    fun cerrarSesion() {
        id_empresa = null
        nombre_empresa = null
        nombre_usuario_empresa = null
        rut_empresa = null
        correo_empresa = null
        ofertaParaEditar = null
    }
}

object InstitutionSession {
    var idInstitucion: String? = null
    var nombreInstitucion: String? = null
    var rutInstitucion: String? = null

    fun guardarSesion(id: String, nombre: String, rut: String) {
        idInstitucion = id
        nombreInstitucion = nombre
        rutInstitucion = rut
    }

    fun cerrarSesion() {
        idInstitucion = null
        nombreInstitucion = null
        rutInstitucion = null
    }
}

object SessionManager {
    var idEstudiante: String? = null
    var nombreEstudiante: String? = null
    var correoEstudiante: String? = null
    var especialidadEstudiante: String? = null
    var rutEstudiante: String? = null
    var telefonoEstudiante: String? = null
    var colegioEstudiante: String? = null

    fun guardarSesionEstudiante(id: String, nombre: String, correo: String, especialidad: String, rut: String, telefono: String, colegio: String) {
        idEstudiante = id
        nombreEstudiante = nombre
        correoEstudiante = correo
        especialidadEstudiante = especialidad
        rutEstudiante = rut
        telefonoEstudiante = telefono
        colegioEstudiante = colegio
    }

    fun cerrarSesion() {
        idEstudiante = null
        nombreEstudiante = null
        correoEstudiante = null
        especialidadEstudiante = null
        rutEstudiante = null
        telefonoEstudiante = null
        colegioEstudiante = null
    }
}
