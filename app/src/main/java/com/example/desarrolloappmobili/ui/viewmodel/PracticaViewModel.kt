package com.example.desarrolloappmobili.ui.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.desarrolloappmobili.models.OfertaPractica
import com.example.desarrolloappmobili.models.PostulacionRequest
import com.example.desarrolloappmobili.models.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PracticaViewModel : ViewModel() {
    // Lista reactiva para la UI
    val ofertasPractica = mutableStateListOf<OfertaPractica>()

    init {
        cargarOfertas()
    }

    fun cargarOfertas() {
        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    // Ahora usamos la ruta global para estudiantes
                    RetrofitClient.apiService.getTodasLasPracticas()
                }
                if (response.isSuccessful) {
                    val list = response.body() ?: emptyList()
                    ofertasPractica.clear()
                    ofertasPractica.addAll(list)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun registrarPostulacion(
        idEstudiante: String,
        idPractica: String,
        cartaPresentacion: String,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val body = PostulacionRequest(
                    id_estudiante = idEstudiante,
                    id_practica = idPractica,
                    carta_presentacion = cartaPresentacion
                )
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.registrarPostulacion(body)
                }
                onResult(response.isSuccessful)
            } catch (e: Exception) {
                e.printStackTrace()
                onResult(false)
            }
        }
    }
}
