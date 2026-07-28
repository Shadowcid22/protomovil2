package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desarrolloappmobili.data.InstitutionSession
import com.example.desarrolloappmobili.models.LoginInstitucionRequest
import com.example.desarrolloappmobili.models.RetrofitClient
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun InstitutionLoginPage(onBack: () -> Unit, onLoginsuccess: () -> Unit, onRegisterClick: () -> Unit) {
    val scope = rememberCoroutineScope()
    var rut by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }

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
            "Acceso Institución",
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
            Text("RUT Institucional", fontWeight = FontWeight.Bold, color = Amarriloo)
            OutlinedTextField(
                value = rut,
                onValueChange = { rut = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Ej: 76.123.456-K") },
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
                placeholder = { Text("********") },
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

            Spacer(modifier = Modifier.height(16.dp))

            Text("¿Has olvidado la contraseña?", color = Amarriloo, fontSize = 12.sp, textDecoration = TextDecoration.Underline, modifier = Modifier.clickable { })
            Text("¿No estás registrado? Crea una cuenta", color = Amarriloo, fontSize = 12.sp, textDecoration = TextDecoration.Underline, modifier = Modifier.clickable { onRegisterClick() })

            Spacer(modifier = Modifier.height(32.dp))

            ButtonClass(
                onClick = {
                    if (rut.isEmpty() || password.isEmpty()) {
                        mensajeError = "Por favor, completa todos los campos"
                        return@ButtonClass
                    }
                    mensajeError = ""
                    scope.launch(Dispatchers.IO) {
                        try {
                            val response = RetrofitClient.apiService.loginInstitucion(
                                LoginInstitucionRequest(rut, password)
                            )
                            withContext(Dispatchers.Main) {
                                if (response.isSuccessful) {
                                    val usuario = response.body()?.usuario
                                    if (usuario != null) {
                                        InstitutionSession.guardarSesion(
                                            id = usuario.id_institucion,
                                            nombre = usuario.nombre,
                                            rut = usuario.rut
                                        )
                                        onLoginsuccess()
                                    } else {
                                        mensajeError = "Error al procesar los datos de sesión."
                                    }
                                } else {
                                    mensajeError = when(response.code()) {
                                        404 -> "Institución no encontrada"
                                        401 -> "Contraseña incorrecta"
                                        else -> "Error: ${response.code()}"
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            withContext(Dispatchers.Main) {
                                mensajeError = "Error de conexión con el servidor."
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
