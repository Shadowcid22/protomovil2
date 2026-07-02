package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desarrolloappmobili.data.LocationData
import com.example.desarrolloappmobili.data.UserSession
import com.example.desarrolloappmobili.models.OfertaPractica
import com.example.desarrolloappmobili.models.RetrofitClient
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyPublishOfferPage(onBack: () -> Unit, onPublishSuccess: () -> Unit) {

    // --- ESTADOS ALINEADOS CON Node.js (OfertaPracticaRequest) ---
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var requisitos by remember { mutableStateOf("") }
    var pagoOBeneficios by remember { mutableStateOf("") }
    var fechaInicio by remember { mutableStateOf("") }
    var fechaFin by remember { mutableStateOf("") }

    // Jerarquía de Ubicación
    var selectedCountry by remember { mutableStateOf("Chile") }
    var region by remember { mutableStateOf("") } // Equivale a 'Region'
    var comuna by remember { mutableStateOf("") } // Equivale a 'comuna'

    var area by remember { mutableStateOf("") } // Equivale a 'sector'
    var modalidadState by remember { mutableStateOf("presencial") }
    var duracionDias by remember { mutableStateOf("") }
    var cuposDisponibles by remember { mutableStateOf("") }

    var mensajeError by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()



    // Estados para los menús y diálogos
    var sectorExpanded by remember { mutableStateOf(false) }
    var showStateDialog by remember { mutableStateOf(false) }
    var showCityDialog by remember { mutableStateOf(false) }
    var locationSearchQuery by remember { mutableStateOf("") }

    val sectors = listOf(
        "Gastronomía", "Programación", "Electricidad", "Construcción",
        "Forestal", "Electrónica", "Telecomunicaciones", "Minería",
        "Química industrial", "Gráfica", "Contabilidad", "Enfermería"
    )

    // Carga de Datos Geográficos
    var states by remember { mutableStateOf<List<String>>(emptyList()) }
    var cities by remember { mutableStateOf<List<String>>(emptyList()) }
    var isLoadingStates by remember { mutableStateOf(false) }
    var isLoadingCities by remember { mutableStateOf(false) }

    var showSuccessDialog by remember { mutableStateOf(false) }


    if (showSuccessDialog) {
        SuccessActionDialog(
            title = "¡Publicación Exitosa!",
            message = "Tu oferta de práctica ha sido publicada correctamente.",
            onDismiss = {
                showSuccessDialog = false
                onPublishSuccess()
            }
        )
    }

    LaunchedEffect(selectedCountry) {
        states = emptyList()
        region = ""
        comuna = ""
        if (selectedCountry.length >= 3) {
            isLoadingStates = true
            delay(800)
            states = LocationData.getStatesByCountry(selectedCountry.trim())
            isLoadingStates = false
        }
    }

    LaunchedEffect(region) {
        cities = emptyList()
        comuna = ""
        if (region.isNotEmpty()) {
            isLoadingCities = true
            cities = LocationData.getCitiesByState(selectedCountry.trim(), region)
            isLoadingCities = false
        }
    }

    val questions = remember { mutableStateListOf<String>() }

    BackgroundWrapper {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 40.dp, start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Regresar",
                    tint = Amarriloo,
                    modifier = Modifier.size(32.dp)
                )
            }
            Text(text = "Publicar Práctica", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Amarriloo, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.width(48.dp))
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // --- NUEVOS CAMPOS DE LA OFERTA ---
            PublishInputFieldDesign("Título de la Práctica", titulo, placeholder = "Ej: Desarrollador Junior") { titulo = it }
            PublishInputFieldDesign("Descripción de tareas", descripcion, placeholder = "¿Qué hará el estudiante?") { descripcion = it }
            PublishInputFieldDesign("Requisitos", requisitos, placeholder = "Ej: Conocimiento en Kotlin") { requisitos = it }
            PublishInputFieldDesign("Pago o Beneficios", pagoOBeneficios, placeholder = "Ej: Bono locomoción $50.000") { pagoOBeneficios = it }

            // SECTOR / ÁREA
            Text("Área de la Práctica", color = Amarriloo, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
            ExposedDropdownMenuBox(
                expanded = sectorExpanded,
                onExpandedChange = { sectorExpanded = !sectorExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = area,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                    trailingIcon = { Icon(if (sectorExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown, null, tint = Amarriloo) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Amarriloo,
                        unfocusedBorderColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                ExposedDropdownMenu(expanded = sectorExpanded, onDismissRequest = { sectorExpanded = false }, modifier = Modifier.background(Color.White)) {
                    sectors.forEach { s ->
                        DropdownMenuItem(text = { Text(s, color = Color.Black) }, onClick = { area = s; sectorExpanded = false })
                    }
                }
            }

            // UBICACIÓN (Adaptado a tus variables region y comuna)
            LocationSelectorField(
                label = "Región",
                value = if (isLoadingStates) "Cargando..." else region,
                isLoading = isLoadingStates,
                isEnabled = states.isNotEmpty() || isLoadingStates,
                onClick = {
                    locationSearchQuery = ""
                    showStateDialog = true
                }
            )

            LocationSelectorField(
                label = "Comuna",
                value = if (isLoadingCities) "Cargando..." else comuna,
                isLoading = isLoadingCities,
                isEnabled = region.isNotEmpty(),
                onClick = {
                    locationSearchQuery = ""
                    showCityDialog = true
                }
            )

            // MODALIDAD (Usando el componente que creamos antes)
            Text("Modalidad", color = Amarriloo, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
            DropdownModalidad(
                opcionSeleccionada = modalidadState,
                onOpcionSeleccionada = { nuevaOpcion -> modalidadState = nuevaOpcion }
            )

            // FECHAS (Idealmente después podrías usar un DatePicker de Compose, por ahora como texto)
            PublishInputFieldDesign("Fecha Inicio", fechaInicio, placeholder = "YYYY-MM-DD (Ej: 2024-07-01)") { fechaInicio = it }
            PublishInputFieldDesign("Fecha Término", fechaFin, placeholder = "YYYY-MM-DD (Ej: 2024-10-01)") { fechaFin = it }

            // NÚMEROS (Duración y Cupos)
            PublishInputFieldDesign("Cupos disponibles", cuposDisponibles, keyboardType = KeyboardType.Number) { if (it.all { c -> c.isDigit() }) cuposDisponibles = it }
            PublishInputFieldDesign("Duración de práctica (en días)", duracionDias, keyboardType = KeyboardType.Number) { if (it.all { c -> c.isDigit() }) duracionDias = it }

            Spacer(modifier = Modifier.height(32.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(16.dp))

            // PREGUNTAS (Se mantiene igual)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Preguntas de postulación (Opcional)", color = Amarriloo, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = { questions.add("") }) { Icon(Icons.Default.Add, null, tint = Amarriloo) }
            }

            questions.forEachIndexed { i, q ->
                Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = q, onValueChange = { questions[i] = it }, modifier = Modifier.weight(1f), textStyle = TextStyle(color = Color.White, fontSize = 16.sp))
                    IconButton(onClick = { questions.removeAt(i) }) { Icon(Icons.Default.Delete, null, tint = Color.Red) }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            ButtonClass(
                modifier = Modifier.fillMaxWidth(),
                Texto = "Crear nueva oferta",
                onClick = {
                    println("DEBUG_MONGO: [CHECKPOINT 1] Se presionó el botón 'Crear nueva oferta'")

                    // 1. Verificar la sesión
                    val idEmpresaSesion = UserSession.id_empresa
                    println("DEBUG_MONGO: [CHECKPOINT 2] ID recuperado de la sesión: $idEmpresaSesion")

                    if (idEmpresaSesion.isNullOrEmpty()) {
                        println("DEBUG_MONGO: [BLOQUEO] La sesión está vacía. No se continuará.")
                        mensajeError = "Sesión expirada o inválida."
                        return@ButtonClass
                    }

                    // 2. Verificar campos obligatorios
                    println("DEBUG_MONGO: [CHECKPOINT 3] Validando campos de texto. Titulo: '$titulo', Descripcion: '$descripcion'")
                    if (titulo.isEmpty() || descripcion.isEmpty()) {
                        println("DEBUG_MONGO: [BLOQUEO] Campos obligatorios vacíos.")
                        mensajeError = "Por favor, completa los campos obligatorios."
                        return@ButtonClass
                    }

                    mensajeError = ""

                    // 3. Crear el Objeto
                    println("DEBUG_MONGO: [CHECKPOINT 4] Intentando construir el objeto OfertaPractica")
                    val nuevaOferta = OfertaPractica(
                        id_empresa = idEmpresaSesion,
                        titulo = titulo,
                        descripcion = descripcion,
                        requisitos = requisitos,
                        region = region,
                        comuna = comuna,
                        area = area,
                        duracion_dias = duracionDias.toIntOrNull() ?: 0,
                        fecha_inicio = fechaInicio,
                        fecha_fin = fechaFin,
                        modalidad = modalidadState,
                        cupos_disponibles = cuposDisponibles.toIntOrNull() ?: 1,
                        pago_o_beneficios = pagoOBeneficios,
                        preguntas_postulacion = questions.toList()
                    )
                    println("DEBUG_MONGO: [CHECKPOINT 5] Objeto creado con éxito: $nuevaOferta")

                    // 4. Disparar Corrutina
                    println("DEBUG_MONGO: [CHECKPOINT 6] Lanzando el Scope Asíncrono (Dispatchers.IO)")
                    scope.launch(Dispatchers.IO) {
                        try {
                            println("DEBUG_MONGO: [CHECKPOINT 7] Entrando al bloque try. Ejecutando llamada HTTP con Retrofit...")

                            val response = RetrofitClient.apiService.publicarPractica(nuevaOferta)

                            println("DEBUG_MONGO: [CHECKPOINT 8] Petición finalizada. Código HTTP recibido: ${response.code()}")

                            withContext(Dispatchers.Main) {
                                if (response.isSuccessful) {
                                    println("DEBUG_MONGO: [ÉXITO TOTAL] Guardado en MongoDB.")
                                    showSuccessDialog = true
                                } else {
                                    val errorBody = response.errorBody()?.string()
                                    println("DEBUG_MONGO: [RECHAZADO POR BACKEND] Código: ${response.code()} | Detalle: $errorBody")
                                    mensajeError = "Error del servidor: $errorBody"
                                }
                            }
                        } catch (e: Exception) {
                            withContext(Dispatchers.Main) {
                                println("DEBUG_MONGO: [FALLO CRÍTICO DE RED] No se pudo conectar al servidor.")
                                println("DEBUG_MONGO: [DETALLE EXCEPCIÓN]: ${e.localizedMessage}")
                                e.printStackTrace()
                                mensajeError = "Error de conexión."
                            }
                        }
                    }
                })
            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    if (showStateDialog) {
        LocationSearchDialog(
            title = "Seleccionar Región",
            list = states,
            query = locationSearchQuery,
            onQueryChange = { locationSearchQuery = it },
            onSelect = { region = it; showStateDialog = false },
            onDismiss = { showStateDialog = false }
        )
    }

    if (showCityDialog) {
        LocationSearchDialog(
            title = "Seleccionar Comuna",
            list = cities,
            query = locationSearchQuery,
            onQueryChange = { locationSearchQuery = it },
            onSelect = { comuna = it; showCityDialog = false },
            onDismiss = { showCityDialog = false }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CompanyPublishOfferPagePreview() {
    CompanyPublishOfferPage(onBack = {}, onPublishSuccess = {})
}