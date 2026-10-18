package com.example.desarrolloappmobili.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.desarrolloappmobili.data.SessionManager
import com.example.desarrolloappmobili.models.Postulacion
import com.example.desarrolloappmobili.models.RetrofitClient
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun StudentNotificationsPage(onBack: () -> Unit) {
    val context = LocalContext.current
    var notificationsEnabled by remember { mutableStateOf(false) }
    
    val postulaciones = remember { mutableStateListOf<Postulacion>() }
    var isLoading by remember { mutableStateOf(true) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        notificationsEnabled = isGranted
        if (isGranted) {
            Toast.makeText(context, "Permiso concedido", Toast.LENGTH_SHORT).show()
            showTestNotification(context)
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val status = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            notificationsEnabled = (status == PackageManager.PERMISSION_GRANTED)
        }
        
        // Cargar postulaciones reales
        val idEstudiante = SessionManager.idEstudiante
        if (idEstudiante != null) {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.getPostulacionesPorEstudiante(idEstudiante)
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
        } else {
            isLoading = false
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
            Text("Notificaciones", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.width(48.dp))
        }

        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(24.dp))

            // Switch de notificaciones simplificado
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Activar avisos", color = Color.White, modifier = Modifier.weight(1f))
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { 
                            if (it && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                notificationsEnabled = it
                            }
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Amarriloo)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                CircularProgressIndicator(color = Amarriloo)
            } else if (postulaciones.isEmpty()) {
                EmptyNotificationsView(message = "Aún no tienes postulaciones.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(postulaciones) { post ->
                        val stages = listOf("Enviada", "Validación", "Selección", "Entrevista", "Resultado")
                        
                        val currentStage = when(post.estado.lowercase()) {
                            "pendiente" -> 1
                            "en selección" -> 2
                            "entrevista" -> 3
                            "aceptada", "rechazada" -> 4
                            else -> 0
                        }

                        val titleText = when(post.estado.lowercase()) {
                            "aceptada" -> "¡PRÁCTICA ASIGNADA!"
                            "rechazada" -> "POSTULACIÓN RECHAZADA"
                            else -> "ESTADO: ${post.estado.uppercase()}"
                        }

                        val supportText = when(post.estado.lowercase()) {
                            "aceptada" -> "Felicidades, tu práctica ha sido asignada correctamente."
                            "rechazada" -> "Lo sentimos, no has sido seleccionado. Debes buscar y postular a una nueva oferta."
                            else -> "Tu solicitud para la práctica #${post.id_practica.takeLast(4)} está en proceso."
                        }
                        
                        NotificationCard(
                            containerColor = when(post.estado.lowercase()) {
                                "aceptada" -> Color(0xFFC8E6C9)
                                "rechazada" -> Color(0xFFFFCDD2)
                                else -> Amarriloo
                            },
                            icon = {
                                Icon(
                                    imageVector = when(post.estado.lowercase()) {
                                        "aceptada" -> Icons.Default.Check
                                        "rechazada" -> Icons.Default.Info
                                        else -> Icons.Default.Notifications
                                    },
                                    contentDescription = null,
                                    tint = Color.Black
                                )
                            },
                            title = titleText,
                            text = supportText,
                            currentStage = currentStage,
                            stages = stages,
                            isAccepted = if (post.estado == "aceptada") true else if (post.estado == "rechazada") false else null
                        )
                    }
                }
            }
        }
    }
}
