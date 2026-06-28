package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.composelearn.models.Estudiante
import com.example.composelearn.models.RetrofitClient
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun StudentRegisterPage(onBack: () -> Unit, onRegisterSuccess: () -> Unit) {
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var rut by remember { mutableStateOf("") }
    var colegio by remember { mutableStateOf("") }
    var especialidad by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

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

        Text(
            "Registro Estudiante",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Amarriloo,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.Start
        ) {
            RegisterInputField("Nombre", nombre) { nombre = it }
            RegisterInputField("Apellido", apellido) { apellido = it }
            RegisterInputField("RUT", rut) { rut = it }
            RegisterInputField("Correo Electrónico", correo) { correo = it }
            RegisterInputField("Teléfono", telefono) { telefono = it }
            RegisterInputField("Colegio/Institución", colegio) { colegio = it }
            RegisterInputField("Especialidad", especialidad) { especialidad = it }
            
            Text("Contraseña", fontWeight = FontWeight.Bold, color = Amarriloo, modifier = Modifier.padding(top = 16.dp))
            OutlinedTextField(
                value = contrasena,
                onValueChange = { contrasena = it },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                placeholder = { Text("Mínimo 6 caracteres") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            if (mensajeError.isNotEmpty()) {
                Text(
                    text = mensajeError,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally), color = Amarriloo)
            } else {
                ButtonClass(
                    onClick = {
                        if (nombre.isBlank() || apellido.isBlank() || correo.isBlank() || 
                            rut.isBlank() || contrasena.isBlank()) {
                            mensajeError = "Por favor completa los campos obligatorios"
                            return@ButtonClass
                        }
                        
                        isLoading = true
                        mensajeError = ""
                        
                        scope.launch(Dispatchers.IO) {
                            try {
                                val nuevoEstudiante = Estudiante(
                                    nombre = nombre,
                                    apellido = apellido,
                                    correo = correo,
                                    telefono = telefono,
                                    rut = rut,
                                    colegio = colegio,
                                    especialidad = especialidad,
                                    contrasena = contrasena
                                )
                                
                                val response = RetrofitClient.apiService.registrarEstudiante(nuevoEstudiante)
                                
                                withContext(Dispatchers.Main) {
                                    isLoading = false
                                    if (response.isSuccessful) {
                                        onRegisterSuccess()
                                    } else {
                                        mensajeError = "Error al registrar: ${response.code()}"
                                    }
                                }
                            } catch (e: Exception) {
                                withContext(Dispatchers.Main) {
                                    isLoading = false
                                    mensajeError = "Error de conexión: Revisa el WiFi o la API"
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    Texto = "Registrarse"
                )
            }
            Spacer(modifier = Modifier.height(50.dp))
        }
    }
}

@Composable
fun RegisterInputField(label: String, value: String, onValueChange: (String) -> Unit) {
    Text(label, fontWeight = FontWeight.Bold, color = Amarriloo, modifier = Modifier.padding(top = 16.dp))
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Ingrese $label") },
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        )
    )
}
