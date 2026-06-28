package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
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

@Composable
fun CompanyHomePage(
    onLogout: () -> Unit,
    onSettingsClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onPublishOfferClick: () -> Unit,
    onEditOfferClick: () -> Unit,
    onViewOffersClick: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showNoOffersDialog by remember { mutableStateOf(false) }
    
    // Simulación de si hay ofertas publicadas (puedes cambiarlo a true para probar)
    val hasPublishedOffers = false 

    BackgroundWrapper {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // 1. Header (Perfil Empresa, Configuración, Notificaciones)
                CompanyTopHeader(
                    onLogoutClick = { showLogoutDialog = true },
                    onSettingsClick = onSettingsClick,
                    onNotificationsClick = onNotificationsClick
                )

                Spacer(modifier = Modifier.height(40.dp))

                // 2. Pregunta central
                Text(
                    text = "¿Que deseas realizar?",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(40.dp))

                // 3. Botones de acción principales
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ButtonClass(
                        Texto = "Publicar oferta",
                        onClick = onPublishOfferClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                    ButtonClass(
                        Texto = "Modificar",
                        onClick = {
                            if (hasPublishedOffers) onEditOfferClick()
                            else showNoOffersDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    ButtonClass(
                        Texto = "Ver ofertas publicadas",
                        onClick = onViewOffersClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Diálogo de Cerrar Sesión
            if (showLogoutDialog) {
                LogoutConfirmationDialog(
                    onConfirm = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    onDismiss = { showLogoutDialog = false }
                )
            }

            // Diálogo de Información (No hay ofertas)
            if (showNoOffersDialog) {
                InformationDialog(
                    title = "Información",
                    message = "Primero debes publicar una oferta.",
                    onDismiss = { showNoOffersDialog = false }
                )
            }
        }
    }
}

@Composable
fun CompanyTopHeader(
    onLogoutClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onNotificationsClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Información de la Empresa
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .background(Color.White, RoundedCornerShape(50.dp))
                .padding(end = 16.dp)
                .height(60.dp)) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(Color.DarkGray)
                    .border(2.dp, Color.Black, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Business,
                    contentDescription = "Avatar Empresa",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "<Nombre Usuario Empresa>",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "<Nombre Empresa>",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }

        // Botones de Acción
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onSettingsClick) {
                Icon(Icons.Default.Settings, contentDescription = "Configuración", tint = Amarriloo, modifier = Modifier.size(32.dp))
            }
            IconButton(onClick = onNotificationsClick) {
                Icon(Icons.Default.Notifications, contentDescription = "Notificaciones", tint = Amarriloo, modifier = Modifier.size(32.dp))
            }
            IconButton(onClick = onLogoutClick) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar Sesión", tint = Amarriloo, modifier = Modifier.size(32.dp))
            }
        }
    }
}