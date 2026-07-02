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
import com.example.desarrolloappmobili.data.UserSession
import com.example.desarrolloappmobili.models.RetrofitClient
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import kotlinx.coroutines.launch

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
    var hasPublishedOffers by remember { mutableStateOf(true) } // Por defecto true para no bloquear mientras carga
    
    // Verificar si la empresa tiene ofertas cada vez que se entra al Home
    LaunchedEffect(Unit) {
        val idEmpresa = UserSession.id_empresa
        println("DEBUG_HOME: Verificando ofertas para empresa ID: '$idEmpresa'")
        
        if (idEmpresa != null) {
            try {
                val response = RetrofitClient.apiService.getPracticasPorEmpresa(idEmpresa)
                if (response.isSuccessful) {
                    val lista = response.body()
                    hasPublishedOffers = lista?.isNotEmpty() == true
                    println("DEBUG_HOME: Ofertas encontradas: ${lista?.size ?: 0}")
                } else {
                    println("DEBUG_HOME: Error API: ${response.code()}")
                    hasPublishedOffers = false
                }
            } catch (e: Exception) {
                println("DEBUG_HOME: Excepción: ${e.message}")
                hasPublishedOffers = false
            }
        } else {
            println("DEBUG_HOME: ID Empresa es NULL")
            hasPublishedOffers = false
        }
    }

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
                    text = UserSession.nombre_usuario_empresa ?: "Usuario",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = UserSession.nombre_empresa ?: "Empresa",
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
