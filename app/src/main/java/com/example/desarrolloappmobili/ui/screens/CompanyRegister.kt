package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desarrolloappmobili.models.Empresa
import com.example.desarrolloappmobili.models.Estudiante
import com.example.desarrolloappmobili.models.RetrofitClient
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import org.bson.types.ObjectId
import java.net.URL

@Composable
fun CompanyRegister(onBack: () -> Unit, onRegisterSuccess: () -> Unit) {
    val scope = rememberCoroutineScope()

    var nombreEmpresa by remember { mutableStateOf("") }
    var rutEmpresa by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var correoContacto by remember { mutableStateOf("") }
    var rubro by remember { mutableStateOf("") }
    var sitioWeb by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    //var razonSocial by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }
    var showSuccessDialog by remember { mutableStateOf(false) }

    if (showSuccessDialog) {
        SuccessRegistrationDialog(onDismiss = {
            showSuccessDialog = false
            onRegisterSuccess()
        })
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
            "Regístrate",
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium,
            color = Amarriloo
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.Start
        ) {
            Textos(modifier = Modifier, Texto = "Nombre de Empresa")
            OutlinedTextField(
                value = nombreEmpresa,
                onValueChange = { nombreEmpresa = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Amarriloo,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Textos(modifier = Modifier, Texto = "Rut de la Empresa")

            OutlinedTextField(
                value = rutEmpresa,
                onValueChange = { rutEmpresa = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Amarriloo,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Textos(modifier = Modifier, Texto = "Correo Electrónico de Contacto")
            OutlinedTextField(
                value = correoContacto,
                onValueChange = { correoContacto = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Amarriloo,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Textos(modifier = Modifier, Texto = "Dirección")
            OutlinedTextField(
                value = direccion,
                onValueChange = { direccion = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Amarriloo,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Textos(modifier = Modifier, Texto = "Teléfono")
            OutlinedTextField(
                value = telefono,
                onValueChange = { telefono = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Amarriloo,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Textos(modifier = Modifier, Texto = "Rubro Perteneciente")
            OutlinedTextField(
                value = rubro,
                onValueChange = { rubro = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Amarriloo,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(16.dp))
            /*
                        Textos(modifier = Modifier, Texto = "Razon Social")
                        OutlinedTextField(
                            value = razonSocial,
                            onValueChange = { razonSocial = it },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Amarriloo,
                                unfocusedBorderColor = Color.Gray,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.height(16.dp))*/

            Textos(modifier = Modifier, Texto = "Enlace de Sitio Web")
            OutlinedTextField(
                value = sitioWeb,
                onValueChange = { sitioWeb = it },
                modifier = Modifier.fillMaxWidth(),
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

            Spacer(modifier = Modifier.height(32.dp))

            ButtonClass(modifier = Modifier.fillMaxWidth(), Texto = "Registrar", onClick = {
                if (nombreEmpresa.isEmpty() || rutEmpresa.isEmpty() || correoContacto.isEmpty() || password.isEmpty()) {
                    mensajeError = "Por favor, completa los campos obligatorios"
                    return@ButtonClass
                }
                var urlFinal = sitioWeb
                if (urlFinal.isNotEmpty() && !urlFinal.startsWith("http://") && !urlFinal.startsWith("https://")) {
                    urlFinal = "https://$urlFinal"
                }

                val nuevoEmpresa = Empresa(
                    nombre_empresa = nombreEmpresa,
                    rut_empresa = rutEmpresa,
                    direccion = direccion,
                    //razonSocial = razonSocial,
                    telefono = telefono,
                    correo_contacto = correoContacto,
                    rubro = rubro, sitio_web = urlFinal,
                    contrasena = password,
                )

                scope.launch(Dispatchers.IO) {
                    try {
                        val response = RetrofitClient.apiService.registrarEmpresa(nuevoEmpresa)

                        withContext(Dispatchers.Main) {
                            if (response.isSuccessful) {
                                showSuccessDialog = true
                            } else {
                                mensajeError = "Error en el registro: ${response.code()}"
                            }
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            mensajeError = "Error de conexión. Verifica la IP del servidor."
                        }
                    }
                }
            })
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CompanyRegisterPreview() {
    CompanyRegister(onBack = {}, onRegisterSuccess = {})
}