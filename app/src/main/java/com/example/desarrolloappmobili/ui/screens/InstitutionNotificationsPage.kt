package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desarrolloappmobili.ui.theme.Amarriloo

import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.desarrolloappmobili.data.InstitutionSession
import com.example.desarrolloappmobili.models.Postulacion
import com.example.desarrolloappmobili.models.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun InstitutionNotificationsPage(onBack: () -> Unit) {
    val postulaciones = remember { mutableStateListOf<Postulacion>() }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val idInst = InstitutionSession.idInstitucion
        if (idInst != null) {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.getPostulacionesPorInstitucion(idInst)
                }
                if (response.isSuccessful) {
                    postulaciones.clear()
                    postulaciones.addAll(response.body() ?: emptyList())
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    BackgroundWrapper {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp, start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Regresar",
                    tint = Amarriloo,
                    modifier = Modifier.size(32.dp)
                )
            }
            
            Text(
                text = "Actividad de Alumnos",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.width(48.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                CircularProgressIndicator(color = Amarriloo)
            } else if (postulaciones.isEmpty()) {
                EmptyNotificationsView(message = "No hay actividad reciente de alumnos.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(postulaciones) { post ->
                        val titulo = when(post.estado) {
                            "aceptada" -> "¡Práctica Obtenida!"
                            "rechazada" -> "Postulación Rechazada"
                            else -> "Nueva Postulación"
                        }
                        
                        val desc = when(post.estado) {
                            "aceptada" -> "El alumno ${post.id_estudiante.takeLast(4)} ha sido aceptado en una práctica."
                            "rechazada" -> "La postulación del alumno ${post.id_estudiante.takeLast(4)} no fue seleccionada."
                            else -> "El alumno ${post.id_estudiante.takeLast(4)} ha postulado a una nueva oferta."
                        }

                        NotificationCard(
                            containerColor = when(post.estado) {
                                "aceptada" -> Color(0xFFC8E6C9)
                                "rechazada" -> Color(0xFFFFCDD2)
                                else -> Amarriloo
                            },
                            icon = {
                                Icon(
                                    imageVector = if (post.estado == "aceptada") Icons.Default.CheckCircle else Icons.Default.Info,
                                    contentDescription = null,
                                    tint = Color.Black
                                )
                            },
                            title = titulo,
                            text = desc
                        )
                    }
                }
            }
        }
    }
}
