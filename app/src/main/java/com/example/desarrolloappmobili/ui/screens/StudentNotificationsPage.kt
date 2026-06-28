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
import com.example.desarrolloappmobili.ui.theme.Amarriloo

@Composable
fun StudentNotificationsPage(onBack: () -> Unit) {
    val context = LocalContext.current
    var notificationsEnabled by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        notificationsEnabled = isGranted
        if (isGranted) {
            Toast.makeText(context, "Permiso concedido", Toast.LENGTH_SHORT).show()
            showTestNotification(context)
        } else {
            Toast.makeText(context, "Permiso denegado", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val status = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            notificationsEnabled = (status == PackageManager.PERMISSION_GRANTED)
        } else {
            notificationsEnabled = false 
        }
    }

    BackgroundWrapper {
        // Barra superior
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp, start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .border(2.dp, Color.Black, CircleShape)
                    .background(Color.White)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Regresar",
                    tint = Color.Black
                )
            }
            
            Text(
                text = "Notificaciones",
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
            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "¿Deseas activar las notificaciones?",
                fontSize = 18.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Selector Si/No
            Row(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(50.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(Color.White)
                    .border(1.5.dp, Color.Black, RoundedCornerShape(25.dp)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Opción SI
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(if (notificationsEnabled) Color(0xFFE8F5E9) else Color.Transparent)
                        .clickable {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val status = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                                if (status != PackageManager.PERMISSION_GRANTED) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    notificationsEnabled = true
                                    showTestNotification(context)
                                }
                            } else {
                                notificationsEnabled = true
                                showTestNotification(context)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Si",
                        color = if (notificationsEnabled) Color(0xFF2E7D32) else Color.Gray,
                        fontWeight = if (notificationsEnabled) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 18.sp
                    )
                }
                
                Box(modifier = Modifier.fillMaxHeight().width(1.dp).background(Color.Black.copy(alpha = 0.5f)))
                
                // Opción NO
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(if (!notificationsEnabled) Color(0xFFFFEBEE) else Color.Transparent)
                        .clickable { 
                            notificationsEnabled = false 
                            Toast.makeText(context, "Notificaciones desactivadas", Toast.LENGTH_SHORT).show()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No",
                        color = if (!notificationsEnabled) Color(0xFFC62828) else Color.Gray,
                        fontWeight = if (!notificationsEnabled) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            val hasNotifications = false

            if (!hasNotifications) {
                EmptyNotificationsView()
            } else {
                val stages = listOf("Enviada", "Recibida", "Revisión CV", "Entrevista", "Finalizada")
                NotificationCard(
                    containerColor = Amarriloo,
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(40.dp)
                        )
                    },
                    title = "Estado de postulación: Empresa X",
                    text = "Tu proceso ha avanzado. ¡Revisa los detalles!",
                    currentStage = 2,
                    stages = stages
                )

                Spacer(modifier = Modifier.height(16.dp))

                NotificationCard(
                    containerColor = Color(0xFFC8E6C9),
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(40.dp)
                        )
                    },
                    title = "¡Felicidades! Empresa Y",
                    text = "Has sido seleccionado para la práctica. ¡Bienvenido al equipo!",
                    currentStage = 4,
                    stages = stages,
                    isAccepted = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                NotificationCard(
                    containerColor = Color(0xFFBBDEFB),
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(40.dp)
                        )
                    },
                    title = "Recordatorio de CV",
                    text = "Recuerda actualizar tu CV si has obtenido nuevas certificaciones."
                )
            }
        }
    }
}
