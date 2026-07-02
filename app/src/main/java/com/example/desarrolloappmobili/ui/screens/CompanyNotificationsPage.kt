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
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Group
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
import com.example.desarrolloappmobili.data.UserSession
import com.example.desarrolloappmobili.models.Postulacion
import com.example.desarrolloappmobili.models.RetrofitClient
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun CompanyNotificationsPage(onBack: () -> Unit) {
    val context = LocalContext.current
    var notificationsEnabled by remember { mutableStateOf(false) }
    
    val postulacionesRecibidas = remember { mutableStateListOf<Postulacion>() }
    var isLoading by remember { mutableStateOf(true) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        notificationsEnabled = isGranted
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val status = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            notificationsEnabled = (status == PackageManager.PERMISSION_GRANTED)
        }
        
        val idEmpresa = UserSession.id_empresa
        if (idEmpresa != null) {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.getPostulacionesPorEmpresa(idEmpresa)
                }
                if (response.isSuccessful) {
                    postulacionesRecibidas.clear()
                    postulacionesRecibidas.addAll(response.body() ?: emptyList())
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
            Text("Centro de Notificaciones", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.width(48.dp))
        }

        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Recibir avisos de postulantes", color = Color.White, modifier = Modifier.weight(1f))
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
            } else if (postulacionesRecibidas.isEmpty()) {
                EmptyNotificationsView(message = "No hay nuevas postulaciones para tus ofertas.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(postulacionesRecibidas) { post ->
                        NotificationCard(
                            containerColor = Color(0xFFBBDEFB),
                            icon = {
                                Icon(Icons.Default.Group, null, tint = Color.Black)
                            },
                            title = "Nuevo Postulante",
                            text = "Un estudiante ha postulado a tu oferta de práctica #${post.id_practica.takeLast(4)}."
                        )
                    }
                }
            }
        }
    }
}
