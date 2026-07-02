package com.example.desarrolloappmobili.ui.screens

import android.util.Log.e
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import com.example.desarrolloappmobili.data.SessionManager
import com.example.desarrolloappmobili.models.LoginRequest
import com.example.desarrolloappmobili.models.RetrofitClient
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun StudentLoginPage(onBack: () -> Unit, onLoginSuccess: () -> Unit, onRegisterClick: () -> Unit) {
    val scope = rememberCoroutineScope()

    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }
    var showAgeWarning by remember { mutableStateOf(true) }

    if (showAgeWarning) {
        val textColor = if (isSystemInDarkTheme()) Color.White else Color.Black
        AlertDialog(
            onDismissRequest = { showAgeWarning = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(text = "Aviso de Edad", fontWeight = FontWeight.Bold, color = textColor) },
            text = { Text(text = "Para utilizar esta aplicación y postular a prácticas, debe ser mayor de edad", color = textColor) },
            confirmButton = {
                Button(
                    onClick = { showAgeWarning = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Entendido", fontWeight = FontWeight.Bold, color = textColor) }
            }
        )
    }

    BackgroundWrapper {
        Box(modifier = Modifier.fillMaxWidth().padding(top = 40.dp, start = 16.dp)) {
            IconButton(onClick = onBack) {
                Icon(tint = Amarriloo, imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar", modifier = Modifier.size(32.dp))
            }
        }
        AppLogo(modifier = Modifier.size(120.dp))
        Spacer(modifier = Modifier.height(10.dp))
        Text("Bienvenido/a", fontSize = 24.sp, fontWeight = FontWeight.Medium, color = Amarriloo)

        Column(modifier = Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.Start) {
            Text("Correo Electrónico", fontWeight = FontWeight.Bold, color = Amarriloo)
            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Ingrese su correo") },
                textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Amarriloo,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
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
                textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Amarriloo,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            if (mensajeError.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = mensajeError, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))
            //Text("¿Has olvidado la contraseña?", color = Amarriloo, fontSize = 12.sp, textDecoration = TextDecoration.Underline, modifier = Modifier.clickable { })
            Text("Registrarse", color = Amarriloo, fontSize = 12.sp, textDecoration = TextDecoration.Underline, modifier = Modifier.clickable { onRegisterClick() })

            Spacer(modifier = Modifier.height(32.dp))

            ButtonClass(
                onClick = {
                    if (correo.isEmpty() || password.isEmpty()) {
                        mensajeError = "Por favor, completa todos los campos"
                        return@ButtonClass
                    }
                    mensajeError = ""
                    scope.launch(Dispatchers.IO) {
                        try {
                            val response = RetrofitClient.apiService.loginEstudiante(LoginRequest(correo = correo, contrasena = password))
                            withContext(Dispatchers.Main) {
                                if (response.isSuccessful) {
                                    onLoginSuccess()
                                    response.body()?.usuario?.let { usuario ->
                                        SessionManager.guardarSesionEstudiante(
                                            id = usuario.id_estudiante,
                                            nombre = usuario.nombre,
                                            correo = usuario.correo,
                                            especialidad = usuario.especialidad ?: "Estudiante",
                                            rut = usuario.rut,
                                            telefono = "No registrado", // Si el backend no envía teléfono, usa un placeholder
                                            colegio = "No registrado"
                                        )
                                    }
                                } else {
                                    mensajeError = when(response.code()) {
                                        404 -> "Correo no registrado"
                                        401 -> "Contraseña incorrecta"
                                        else -> "Error: ${response.code()}"
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            withContext(Dispatchers.Main) {
                                mensajeError = "Error de conexión. Verifica la IP del servidor."
                                println("ERROR: ${e.localizedMessage}")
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
