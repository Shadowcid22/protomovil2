package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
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
import com.example.desarrolloappmobili.data.InstitutionSession
import com.example.desarrolloappmobili.ui.theme.Amarriloo

@Composable
fun InstitutionHomePage(
    onLogout: () -> Unit,
    onSettingsClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onManageStudentsClick: () -> Unit,
    onValidatePracticesClick: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    BackgroundWrapper {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                InstitutionTopHeader(
                    onLogoutClick = { showLogoutDialog = true },
                    onSettingsClick = onSettingsClick,
                    onNotificationsClick = onNotificationsClick
                )

                Spacer(modifier = Modifier.height(40.dp))

                Text(
                    text = "¿Qué deseas realizar?",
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
                        Texto = "Ver Alumnos",
                        onClick = onManageStudentsClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                    ButtonClass(
                        Texto = "Validar Prácticas",
                        onClick = onValidatePracticesClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                    ButtonClass(
                        Texto = "Convenios Activos",
                        onClick = { /* TODO: Lógica convenios */ },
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
        }
    }
}

@Composable
fun InstitutionTopHeader(
    onLogoutClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onNotificationsClick: () -> Unit
) {
    val nombre = InstitutionSession.nombreInstitucion ?: "Institución"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f) // Esto permite que el banner se adapte y no use más espacio del necesario
                .padding(end = 8.dp)
                .background(Color.White, RoundedCornerShape(50.dp))
                .height(60.dp)
                .padding(vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(Color.DarkGray)
                    .border(2.dp, Color.Black, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalance,
                    contentDescription = "Avatar Institución",
                    tint = Color.White,
                    modifier = Modifier.size(35.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.padding(end = 12.dp).weight(1f)) {
                Text(
                    text = nombre,
                    fontSize = 11.sp, 
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    lineHeight = 12.sp // Hace que el nombre no se separe tanto verticalmente
                )
                Text(
                    text = "Gestión Académica",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
        }

        // Botones de Acción
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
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
