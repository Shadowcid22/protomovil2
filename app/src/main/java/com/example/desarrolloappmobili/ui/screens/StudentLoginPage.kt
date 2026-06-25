package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import com.example.desarrolloappmobili.ui.screens.BackgroundWrapper
import com.example.desarrolloappmobili.ui.screens.AppLogo
import com.example.desarrolloappmobili.ui.screens.ButtonClass
import com.example.desarrolloappmobili.ui.theme.Amarriloo
@Composable
fun StudentLoginPage(onBack: () -> Unit, onLoginsuccess: () -> Unit) {
    var rut by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showAgeWarning by remember { mutableStateOf(true) }

    if (showAgeWarning) {
        val textColor = if (isSystemInDarkTheme()) Color.White else Color.Black
        AlertDialog(
            onDismissRequest = { showAgeWarning = false }, // Se cierra el warning si tocan fuera
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Aviso de Edad",
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            },
            text = {
                Text(
                    text = "Para utilizar esta aplicación y postular a prácticas, debe ser mayor de edad",
                    color = textColor
                )
            },
            confirmButton = {
                Button(
                    onClick = { showAgeWarning = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "Entendido",
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                }
            }
        )
    }

    BackgroundWrapper {
        Box(modifier = Modifier.fillMaxWidth().padding(top = 40.dp, start = 16.dp)) {
            IconButton(onClick = onBack) {
                Icon(
                    tint = Amarriloo,
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Regresar",
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        AppLogo(modifier = Modifier.size(120.dp))
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            "Bienvenido/a",
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium,
            color = Amarriloo
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text("RUT", fontWeight = FontWeight.Bold, color = Amarriloo)
            OutlinedTextField(
                value = rut,
                onValueChange = { rut = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Ingrese su RUT")}
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Contraseña", fontWeight = FontWeight.Bold, color = Amarriloo)
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                placeholder = { Text("Ingrese su contraseña") }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "¿Has olvidado la contraseña?",
                color = Amarriloo,
                fontSize = 12.sp,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable { /* Handle recovery */ }
            )

            Text(
                "Registrarse",
                color = Amarriloo,
                fontSize = 12.sp,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable { /* Handle register */ }
            )

            Spacer(modifier = Modifier.height(32.dp))

            ButtonClass(
                onClick = {onLoginsuccess()},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                Texto ="Ingresar")

        }
    }
}
