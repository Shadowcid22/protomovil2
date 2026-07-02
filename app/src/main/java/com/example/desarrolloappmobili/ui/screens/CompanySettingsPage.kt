package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desarrolloappmobili.data.UserSession
import com.example.desarrolloappmobili.ui.theme.Amarriloo

@Composable
fun CompanySettingsPage(onBack: () -> Unit) {
    var showVerificationDialog by remember { mutableStateOf(false) }
    var verificationStatus by remember { mutableStateOf("No definido") }
    val textColor = if (isSystemInDarkTheme()) Color.White else Color.Black
    
    val nombreEmpresa = UserSession.nombre_empresa ?: "Empresa"
    val nombreUsuario = UserSession.nombre_usuario_empresa ?: "Usuario"
    val rutEmpresa = UserSession.rut_empresa ?: "RUT No registrado"
    val correoEmpresa = UserSession.correo_empresa ?: "Correo No registrado"

    BackgroundWrapper {
        // Barra superior con botón volver
        Box(modifier = Modifier.fillMaxWidth().padding(top = 40.dp, start = 16.dp)) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Regresar",
                    tint = Amarriloo,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar del usuario empresa
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color.DarkGray)
                    .border(3.dp, Color.Black, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Business,
                    contentDescription = "Perfil Empresa",
                    tint = Color.White,
                    modifier = Modifier.size(80.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "¡Hola $nombreUsuario!",
                fontSize = 26.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Botones de configuración
            SettingsButton(
                icon = Icons.Default.VerifiedUser,
                text = "Verificación institucional",
                onClick = { showVerificationDialog = true }
            )

            Spacer(modifier = Modifier.height(16.dp))

            SettingsButton(
                icon = Icons.Default.Email,
                text = correoEmpresa,
                onClick = { }
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            SettingsButton(
                icon = Icons.Default.Info,
                text = "Más información",
                onClick = { /* TODO: Lógica info */ }
            )

            Spacer(modifier = Modifier.weight(1f))

            // Información inferior
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 40.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "RUT:", color = Color.White, fontSize = 14.sp)
                    Text(text = rutEmpresa, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Empresa:", color = Color.White, fontSize = 14.sp)
                    Text(text = nombreEmpresa, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Verificación:", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                    Text(text = verificationStatus, color = if (verificationStatus == "Verificado") Color.Green else Color.Cyan, fontSize = 12.sp)
                }
            }
        }
    }

    if (showVerificationDialog) {
        AlertDialog(
            onDismissRequest = { showVerificationDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Verificación Institucional",
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            },
            text = {
                Column {
                    Text(
                        text = "Para validar que la empresa cumple con la normativa local de protección de menores y convenios educativos, debe enviar su documentación legal.",
                        color = textColor
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "¿Desea iniciar el proceso de verificación?",
                        fontWeight = FontWeight.SemiBold,
                        color = textColor
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        verificationStatus = "Pendiente" // Cambia a pendiente tras enviar
                        showVerificationDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Enviar Solicitud", fontWeight = FontWeight.Bold, color = textColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showVerificationDialog = false }) {
                    Text("Cancelar", color = textColor)
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}
