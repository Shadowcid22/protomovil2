package com.example.desarrolloappmobili.ui.screens

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import com.example.desarrolloappmobili.ui.theme.Cielito

@Composable
fun StudentNotificationsPage(onBack: () -> Unit) {
    val context = LocalContext.current
    var notificationsEnabled by remember { mutableStateOf(false) }

    // Launcher para pedir permiso de notificaciones (Android 13+)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        notificationsEnabled = isGranted
        if (isGranted) {
            showTestNotification(context)
        }
    }

    // Efecto para verificar permiso inicial
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val status = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            notificationsEnabled = status == PackageManager.PERMISSION_GRANTED
        } else {
            notificationsEnabled = true
        }
    }

    BackgroundWrapper {
        // Barra superior con botón volver y título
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
            
            Spacer(modifier = Modifier.width(48.dp)) // Espaciador para centrar el título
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

            // Selector Si/No estilizado
            Row(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(50.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(Color.White)
                    .border(1.5.dp, Color.Black, RoundedCornerShape(25.dp)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                notificationsEnabled = true
                                showTestNotification(context)
                            }
                        }
                        .background(if (notificationsEnabled) Color(0xFFE8F5E9) else Color.Transparent),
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
                
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { notificationsEnabled = false }
                        .background(if (!notificationsEnabled) Color(0xFFFFEBEE) else Color.Transparent),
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

            // Simulación de lógica de lista vacía
            val hasNotifications = false // Cambiar a true para ver las notificaciones

            if (!hasNotifications) {
                EmptyNotificationsView()
            } else {
                // Notificación con Barra de Progreso (Etapas)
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
                    currentStage = 2, // 0-indexed: En "Revisión CV"
                    stages = stages
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Notificación FINALIZADA - ACEPTADO
                NotificationCard(
                    containerColor = Color(0xFFC8E6C9), // Verde suave para aceptado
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
                    currentStage = 4, // Finalizada
                    stages = stages,
                    isAccepted = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Notificación FINALIZADA - RECHAZADO
                NotificationCard(
                    containerColor = Color(0xFFFFCDD2), // Rojo suave para rechazado
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = Color(0xFFC62828),
                            modifier = Modifier.size(40.dp)
                        )
                    },
                    title = "Proceso Finalizado: Empresa Z",
                    text = "Gracias por participar. En esta ocasión hemos decidido no avanzar con tu perfil.",
                    currentStage = 4, // Finalizada
                    stages = stages,
                    isAccepted = false
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Notificación Simple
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

@Composable
fun EmptyNotificationsView() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Notifications,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.4f),
            modifier = Modifier.size(100.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Actualmente no hay notificaciones.",
            fontSize = 18.sp,
            color = Color.LightGray,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Te avisaremos cuando haya actualizaciones sobre tus postulaciones.",
            fontSize = 14.sp,
            color = Color.LightGray.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
    }
}

fun showTestNotification(context: Context) {
    val channelId = "notificaciones_estudiante"
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            channelId,
            "Notificaciones de Postulación",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Canal para notificaciones de la app de postulaciones"
        }
        notificationManager.createNotificationChannel(channel)
    }

    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("¡Notificaciones activadas!")
        .setContentText("Ahora recibirás actualizaciones sobre tus postulaciones directamente aquí.")
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)
        .build()

    notificationManager.notify(1, notification)
}

@Composable
fun NotificationCard(
    containerColor: Color,
    icon: @Composable () -> Unit,
    title: String,
    text: String,
    currentStage: Int? = null,
    stages: List<String>? = null,
    isAccepted: Boolean? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, Color.Black),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(50.dp), contentAlignment = Alignment.Center) {
                    icon()
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = text,
                        fontSize = 13.sp,
                        color = Color.Black.copy(alpha = 0.8f),
                        lineHeight = 16.sp
                    )
                }
            }

            if (currentStage != null && stages != null) {
                Spacer(modifier = Modifier.height(16.dp))
                
                // Si el proceso terminó, mostramos el resultado de forma destacada
                if (currentStage == stages.size - 1 && isAccepted != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isAccepted) Color(0xFF2E7D32) else Color(0xFFC62828))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isAccepted) "¡HAS QUEDADO!" else "NO HAS QUEDADO",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                
                HorizontalProgressBar(currentStage, stages, isAccepted)
            }
        }
    }
}

@Composable
fun HorizontalProgressBar(currentStageIndex: Int, stages: List<String>, isAccepted: Boolean? = null) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            stages.forEachIndexed { index, stage ->
                val isLast = index == stages.size - 1
                val circleColor = when {
                    index < currentStageIndex -> Color(0xFF2E7D32)
                    index == currentStageIndex -> {
                        if (isLast) {
                            if (isAccepted == true) Color(0xFF2E7D32) else if (isAccepted == false) Color(0xFFC62828) else Color(0xFF2E7D32)
                        } else {
                            Color(0xFF2E7D32)
                        }
                    }
                    else -> Color.White
                }

                // Círculo del paso
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(circleColor)
                        .border(1.dp, Color.Black, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (index < currentStageIndex) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    } else if (index == currentStageIndex) {
                        if (isLast && isAccepted == false) {
                            Text("X", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color.White, CircleShape)
                            )
                        }
                    }
                }

                // Línea conectora
                if (index < stages.size - 1) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(if (index < currentStageIndex) Color(0xFF2E7D32) else Color.Gray.copy(alpha = 0.5f))
                    )
                }
            }
        }
        
        // Etiquetas de las etapas
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            stages.forEachIndexed { index, stage ->
                Text(
                    text = stage,
                    fontSize = 9.sp,
                    fontWeight = if (index == currentStageIndex) FontWeight.Bold else FontWeight.Normal,
                    color = if (index <= currentStageIndex) Color.Black else Color.Gray,
                    modifier = Modifier.width(50.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
