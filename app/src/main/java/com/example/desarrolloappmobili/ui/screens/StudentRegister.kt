package com.example.composelearn.ui.theme.screens // Nota: Cambié 'Screens' a 'screens' con minúscula por convención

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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Asegúrate de que estos imports coincidan con tu proyecto real
import com.example.composelearn.models.Estudiante
import com.example.composelearn.models.RetrofitClient
import com.example.desarrolloappmobili.ui.screens.AppLogo
import com.example.desarrolloappmobili.ui.screens.BackgroundWrapper
import com.example.desarrolloappmobili.ui.screens.ButtonClass
import com.example.desarrolloappmobili.ui.screens.Textos
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun StudentRegister(onBack: () -> Unit) {
    // Aquí definimos el 'scope' correctamente
    val scope = rememberCoroutineScope()

    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var rut by remember { mutableStateOf("") }
    var colegio by remember { mutableStateOf("") }
    var especialidad by remember { mutableStateOf("") }
    var fechaNacimiento by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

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
            "Registrate",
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
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Textos(modifier = Modifier, "Nombre") },
                textStyle = TextStyle(color = Amarriloo, fontSize = 16.sp)
            )

            OutlinedTextField(
                value = apellido,
                onValueChange = { apellido = it },
                label = { Textos(modifier = Modifier, "Apellidos") },
                textStyle = TextStyle(color = Amarriloo, fontSize = 16.sp)
            )

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Textos(modifier = Modifier, "Correo") },
                textStyle = TextStyle(color = Amarriloo, fontSize = 16.sp)
            )

            OutlinedTextField(
                value = telefono,
                onValueChange = { telefono = it },
                label = { Textos(modifier = Modifier, "Telefono") },
                textStyle = TextStyle(color = Amarriloo, fontSize = 16.sp)
            )

            OutlinedTextField(
                value = rut,
                onValueChange = { rut = it },
                label = { Textos(modifier = Modifier, "Rut") },
                textStyle = TextStyle(color = Amarriloo, fontSize = 16.sp)
            )

            OutlinedTextField(
                value = colegio,
                onValueChange = { colegio = it },
                label = { Textos(modifier = Modifier, "Colegio") },
                textStyle = TextStyle(color = Amarriloo, fontSize = 16.sp)
            )

            OutlinedTextField(
                value = especialidad,
                onValueChange = { especialidad = it },
                label = { Textos(modifier = Modifier, "Especialidad") },
                textStyle = TextStyle(color = Amarriloo, fontSize = 16.sp)
            )

            OutlinedTextField(
                value = fechaNacimiento,
                onValueChange = { fechaNacimiento = it },
                label = { Textos(modifier = Modifier, "Fecha de Nacimiento") },
                textStyle = TextStyle(color = Amarriloo, fontSize = 16.sp)
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Textos(modifier = Modifier, "Crea una Contrasena") },
                textStyle = TextStyle(color = Amarriloo, fontSize = 16.sp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            ButtonClass(modifier = Modifier, Texto = "Registrar", onClick = {
                // 1. Variable en minúscula y correctamente referenciada
                val nuevoEstudiante = Estudiante(
                    nombre = nombre,
                    apellido = apellido,
                    correo = correo,
                    telefono = telefono,
                    rut = rut,
                    colegio = colegio,
                    especialidad = especialidad,
                    contrasena = password
                )

                // 2. Usamos el 'scope' que creamos arriba
                scope.launch(Dispatchers.IO) {
                    try {
                        val response = RetrofitClient.apiService.registrarEstudiante(nuevoEstudiante)

                        withContext(Dispatchers.Main) {
                            if (response.isSuccessful) {
                                println("¡Estudiante registrado correctamente!")
                            } else {
                                println("Error en el registro: ${response.code()}")
                            }
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            println("Error de conexión: Verifica que ambos estén en el mismo WiFi. Detalle: ${e.message}")
                        }

                    }
                    onBack()
                }
            })
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StudentRegisterPreview() { // Corregido el typo del nombre de la preview
    StudentRegister(onBack = {})
}