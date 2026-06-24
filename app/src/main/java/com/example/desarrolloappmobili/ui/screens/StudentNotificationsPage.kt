package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import com.example.desarrolloappmobili.ui.theme.Cielito

@Composable
fun StudentNotificationsPage(onBack: () -> Unit) {
    var notificationsEnabled by remember { mutableStateOf(true) }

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
                    .fillMaxWidth(0.8f) // Un poco más estrecho para mayor elegancia
                    .height(50.dp)
                    .clip(RoundedCornerShape(25.dp)) // Más redondeado
                    .background(Color.White)
                    .border(1.5.dp, Color.Black, RoundedCornerShape(25.dp)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { notificationsEnabled = true }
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
                
                // Línea divisoria sutil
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

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Actualmente no hay notificaciones.",
                fontSize = 16.sp,
                color = Color.LightGray,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Notificación de Alerta (Amarilla)
            NotificationCard(
                containerColor = Amarriloo,
                icon = {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "!!!",
                            color = Color(0xFFD32F2F),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.offset(y = (-20).dp)
                        )
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(50.dp)
                        )
                    }
                },
                text = "¡La postulación a <Nombre de postulación> ha sido aceptada! Presiona esta notificación para ver más detalles"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Notificación de Información (Azul)
            NotificationCard(
                containerColor = Color(0xFFBBDEFB),
                icon = {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(50.dp)
                    )
                },
                text = "Recuerda que puedes cambiar tu CV en cualquier momento en caso de algún cambio"
            )
        }
    }
}

@Composable
fun NotificationCard(containerColor: Color, icon: @Composable () -> Unit, text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, Color.Black),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(60.dp), contentAlignment = Alignment.Center) {
                icon()
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = text,
                fontSize = 14.sp,
                color = Color.Black,
                fontWeight = FontWeight.Medium,
                lineHeight = 18.sp
            )
        }
    }
}
