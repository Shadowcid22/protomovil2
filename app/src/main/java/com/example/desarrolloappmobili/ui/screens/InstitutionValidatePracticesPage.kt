package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.desarrolloappmobili.data.InstitutionSession
import com.example.desarrolloappmobili.models.Postulacion
import com.example.desarrolloappmobili.models.RetrofitClient
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun InstitutionValidatePracticesPage(onBack: () -> Unit) {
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
            modifier = Modifier.fillMaxWidth().padding(top = 40.dp, start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar", tint = Amarriloo, modifier = Modifier.size(32.dp))
            }
            Text("Validación de Prácticas", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.width(48.dp))
        }

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Amarriloo)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (postulaciones.isEmpty()) {
                    item {
                        Text("No hay registros de prácticas por validar.", color = Color.Gray, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    }
                } else {
                    items(postulaciones) { post ->
                        PracticeValidationCard(post)
                    }
                }
            }
        }
    }
}

@Composable
fun PracticeValidationCard(post: Postulacion) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Alumno ID: ${post.id_estudiante.takeLast(6)}", color = Color.White, fontWeight = FontWeight.Bold)
            Text("Práctica ID: ${post.id_practica.takeLast(6)}", color = Color.Gray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Estado: ", color = Color.White, fontSize = 14.sp)
                Text(
                    text = post.estado.uppercase(),
                    color = when(post.estado) {
                        "aceptada" -> Color.Green
                        "rechazada" -> Color.Red
                        else -> Amarriloo
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
