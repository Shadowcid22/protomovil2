package com.example.composelearn.ui.theme.Screens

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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import com.example.composelearn.models.LoginRequest
import com.example.composelearn.models.RetrofitClient
import com.example.desarrolloappmobili.ui.screens.AppLogo
import com.example.desarrolloappmobili.ui.screens.BackgroundWrapper
import com.example.desarrolloappmobili.ui.screens.ButtonClass
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
// CORRECCIÓN 1: Cambiamos 'onLoginsuccess' a 'onLoginSuccess' (S mayúscula)
fun StudentLoginPage(onBack: () -> Unit, onLoginSuccess: () -> Unit) {
    // 1. El "scope" para poder lanzar la petición en segundo plano
    val scope = rememberCoroutineScope()

    // 2. Estados para controlar el texto que escribe el usuario
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }
    var showAgeWarning by remember { mutableStateOf(true) }

    if (showAgeWarning) {
        val textColor = if (isSystemInDarkTheme()) Color.White else Color.Black
        AlertDialog(
            onDismissRequest = { showAgeWarning = false },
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

            Text("Correo Electronico ", fontWeight = FontWeight.Bold, color = Amarriloo)
            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Ingrese su correo") }, // Ojo: Aquí decía "RUT" en tu código original
                textStyle = TextStyle(
                    color = Amarriloo, fontSize = 16.sp
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Contraseña", fontWeight = FontWeight.Bold, color = Amarriloo)
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                placeholder = { Text("Ingrese su contraseña") },
                textStyle = TextStyle(
                    color = Amarriloo, fontSize = 16.sp
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Mostrar mensaje de error si existe
            if (mensajeError.isNotEmpty()) {
                Text(
                    text = mensajeError,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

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
                onClick = {
                    // Validación básica antes de gastar internet
                    if (correo.isEmpty() || password.isEmpty()) {
                        mensajeError = "Por favor, completa todos los campos"
                        // CORRECCIÓN 2: Cambiamos a return@ButtonClass
                        return@ButtonClass
                    }
                    mensajeError = "" // Limpiamos errores anteriores

                    // Ejecutamos la petición asíncrona
                    scope.launch(Dispatchers.IO) {
                        try {
                            // Creamos el paquete de credenciales
                            val credentials = LoginRequest(correo = correo, contrasena = password)

                            // Enviamos a la API en Kali
                            val response = RetrofitClient.apiService.loginEstudiante(credentials)

                            // Volvemos al hilo principal de la interfaz para actualizar la pantalla
                            withContext(Dispatchers.Main) {
                                if (response.isSuccessful) {
                                    val loginResponse = response.body()
                                    println("¡Login exitoso! Bienvenido: ${loginResponse?.usuario?.nombre}")
                                    onLoginSuccess()


                                    // Ejecutamos la navegación a la pantalla principal
                                    onLoginSuccess()
                                } else {
                                    // Evaluamos los códigos de error que programamos en Node.js (404 o 401)
                                    when (response.code()) {
                                        404 -> mensajeError = "El correo no está registrado"
                                        401 -> mensajeError = "Contraseña incorrecta"
                                        else -> mensajeError = "Error en el servidor: ${response.code()}"
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            withContext(Dispatchers.Main) {
                                mensajeError = "Error de conexión: Revisa el WiFi o si la API está encendida."
                                println("Detalle del error: ${e.message}")
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                Texto = "Ingresar"
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StudentRegisterPreview() {
    StudentLoginPage(onBack = {},onLoginSuccess ={})
}