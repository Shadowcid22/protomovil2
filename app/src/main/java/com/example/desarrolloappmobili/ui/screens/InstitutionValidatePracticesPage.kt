package com.example.desarrolloappmobili.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desarrolloappmobili.data.InstitutionSession
import com.example.desarrolloappmobili.models.Estudiante
import com.example.desarrolloappmobili.models.Postulacion
import com.example.desarrolloappmobili.models.RetrofitClient
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun InstitutionValidatePracticesPage(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val postulaciones = remember { mutableStateListOf<Postulacion>() }
    val estudiantes = remember { mutableStateListOf<Estudiante>() }
    val practicas = remember { mutableStateMapOf<String, String>() } // ID -> Titulo
    var isLoading by remember { mutableStateOf(true) }
    var mensajeError by remember { mutableStateOf("") }

    val refreshData = suspend {
        val idInst = InstitutionSession.idInstitucion
        if (idInst != null) {
            isLoading = true
            mensajeError = ""
            try {
                Log.d("API_DEBUG", "Cargando datos para institución: $idInst")
                val resPosts = withContext(Dispatchers.IO) { RetrofitClient.apiService.getPostulacionesPorInstitucion(idInst) }
                val resEsts = withContext(Dispatchers.IO) { RetrofitClient.apiService.getEstudiantesPorInstitucion(idInst) }
                val resPracs = withContext(Dispatchers.IO) { RetrofitClient.apiService.getTodasLasPracticas() }

                if (resPosts.isSuccessful) {
                    val body = resPosts.body() ?: emptyList()
                    Log.d("API_DEBUG", "Postulaciones recibidas: ${body.size}")
                    postulaciones.clear()
                    postulaciones.addAll(body)
                } else {
                    Log.e("API_DEBUG", "Error en postulaciones: ${resPosts.code()}")
                }

                if (resEsts.isSuccessful) {
                    val body = resEsts.body() ?: emptyList()
                    Log.d("API_DEBUG", "Estudiantes recibidos: ${body.size}")
                    estudiantes.clear()
                    estudiantes.addAll(body)
                }

                if (resPracs.isSuccessful) {
                    resPracs.body()?.forEach { prac ->
                        prac.id_practica?.let { practicas[it] = prac.titulo }
                    }
                }
                
                if (!resPosts.isSuccessful || !resEsts.isSuccessful) {
                    mensajeError = "Error al sincronizar con el servidor"
                }
            } catch (e: Exception) {
                Log.e("API_DEBUG", "Error de red: ${e.message}")
                mensajeError = "Sin conexión al servidor"
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshData()
    }

    BackgroundWrapper {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 40.dp, start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar", tint = Amarriloo, modifier = Modifier.size(32.dp))
            }
            Text("Estado de Alumnos", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            IconButton(onClick = { 
                scope.launch { refreshData() }
            }) {
                Icon(Icons.Default.Refresh, "Refrescar", tint = Amarriloo, modifier = Modifier.size(32.dp))
            }
        }

        if (mensajeError.isNotEmpty()) {
            Text(
                text = mensajeError,
                color = Color.Red,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                textAlign = TextAlign.Center
            )
        }

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Amarriloo)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Primero mostramos alumnos CON postulaciones
                val idsConPostulacion = postulaciones.mapNotNull { it.id_estudiante.trim().lowercase() }.toSet()
                
                item {
                    Text("Seguimiento de Postulaciones", color = Amarriloo, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }

                if (postulaciones.isEmpty()) {
                    item {
                        Text(
                            if (mensajeError.isEmpty()) "No hay postulaciones registradas en el servidor." 
                            else "Error al cargar postulaciones.", 
                            color = Color.Gray, 
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                } else {
                    items(postulaciones) { post ->
                        val estudiante = estudiantes.find { 
                            val estId = it.id_estudiante?.trim()?.lowercase()
                            val postEstId = post.id_estudiante.trim().lowercase()
                            estId == postEstId 
                        }
                        val tituloPractica = practicas[post.id_practica] ?: "Práctica #${post.id_practica.takeLast(4)}"
                        
                        PracticeStatusCard(
                            post = post,
                            estudianteNombre = estudiante?.let { "${it.nombre} ${it.apellido}" } ?: "Alumno #${post.id_estudiante.takeLast(4)}",
                            tituloPractica = tituloPractica
                        )
                    }
                }

                // Luego alumnos SIN postulaciones
                val alumnosSinPostulacion = estudiantes.filter { est -> 
                    val id = est.id_estudiante?.trim()?.lowercase()
                    id != null && id !in idsConPostulacion
                }
                
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Alumnos sin Postulación (Pendientes)", color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }

                if (alumnosSinPostulacion.isEmpty()) {
                    item {
                        Text("Todos los alumnos han postulado.", color = Color.Gray, modifier = Modifier.padding(vertical = 8.dp))
                    }
                } else {
                    items(alumnosSinPostulacion) { est ->
                        StudentPendingCard(est)
                    }
                }
            }
        }
    }
}

@Composable
fun PracticeStatusCard(post: Postulacion, estudianteNombre: String, tituloPractica: String) {
    val stages = listOf("Enviada", "Validación", "Selección", "Entrevista", "Resultado")
    
    // Mapeo dinámico según el estado del backend
    val currentStage = when(post.estado.lowercase()) {
        "pendiente" -> 1 // Validación Académica
        "en selección" -> 2
        "entrevista" -> 3
        "aceptada", "rechazada" -> 4 // Resultado
        else -> 0 // Enviada
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(estudianteNombre, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(tituloPractica, color = Amarriloo, fontSize = 14.sp)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            HorizontalProgressBar(
                currentStageIndex = currentStage,
                stages = stages,
                isAccepted = if (post.estado == "aceptada") true else if (post.estado == "rechazada") false else null
            )

            Spacer(modifier = Modifier.height(12.dp))
            
            val statusText = when(post.estado.lowercase()) {
                "aceptada" -> "ASIGNADA ✅"
                "rechazada" -> "RECHAZADA ❌ (Debe re-postular)"
                else -> "ESTADO: ${post.estado.uppercase()}"
            }

            Text(
                text = statusText,
                color = when(post.estado.lowercase()) {
                    "aceptada" -> Color.Green
                    "rechazada" -> Color.Red
                    else -> Amarriloo
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
fun StudentPendingCard(estudiante: Estudiante) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Red.copy(alpha = 0.1f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${estudiante.nombre} ${estudiante.apellido}", color = Color.White, fontWeight = FontWeight.Bold)
                Text(estudiante.especialidad, color = Color.Gray, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Red, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Requiere contacto inmediato", color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            
            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = { /* TODO: Intent llamar */ }) {
                    Icon(Icons.Default.Call, "Llamar", tint = Amarriloo)
                }
                IconButton(onClick = { /* TODO: Intent email */ }) {
                    Icon(Icons.Default.Email, "Email", tint = Amarriloo)
                }
            }
        }
    }
}

