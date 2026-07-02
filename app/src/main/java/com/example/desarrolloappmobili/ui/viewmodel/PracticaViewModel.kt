package com.example.desarrolloappmobili.ui.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.desarrolloappmobili.models.OfertaPractica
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

    fun registrarPostulacion(oferta: OfertaPractica, respuestas: Map<Int, String>) {
        viewModelScope.launch {
            // Lógica para postular a través de la API
        }
    }
}
