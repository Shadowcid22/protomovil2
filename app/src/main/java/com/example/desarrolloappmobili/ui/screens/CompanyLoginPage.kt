package com.example.desarrolloappmobili.ui.screens

import android.content.Intent
import android.util.Log.e
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desarrolloappmobili.data.UserSession
import com.example.desarrolloappmobili.models.LoginRequest
import com.example.desarrolloappmobili.models.loginEmpresaRequest

import com.example.desarrolloappmobili.models.RetrofitClient
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun CompanyLoginPage(onBack: () -> Unit, onLoginsuccess: () -> Unit,onRegisterClick: () -> Unit) {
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
            Text("Rut de Empresa", fontWeight = FontWeight.Bold, color = Amarriloo)
            OutlinedTextField(
                value = rut,
                onValueChange = { rut = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Ingrese el Rut de Empresa") },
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

            Spacer(modifier = Modifier.height(8.dp))
            if (mensajeError.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = mensajeError, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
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
                modifier = Modifier.clickable { onRegisterClick() }
            )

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
                            val response = RetrofitClient.apiService.loginEmpresa(
                                loginEmpresaRequest(rut_empresa = rut, contrasena = password)
                            )
                            withContext(Dispatchers.Main) {
                                if (response.isSuccessful) {
                                    val cuerpoRespuesta = response.body()
                                    val idRecuperado = cuerpoRespuesta?.usuario?.obtenerId()

                                    if (idRecuperado != null && idRecuperado.isNotBlank()) {
                                        UserSession.id_empresa = idRecuperado
                                        println("DEBUG_LOGIN: ID capturado -> $idRecuperado")
                                        onLoginsuccess()
                                    } else {
                                        mensajeError = "ID de empresa no encontrado en la respuesta."
                                    }
                                } else {
                                    mensajeError = when(response.code()) {
                                        404 -> "RUT no encontrado"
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
