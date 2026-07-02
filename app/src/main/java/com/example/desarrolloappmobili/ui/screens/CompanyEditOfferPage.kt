package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desarrolloappmobili.data.LocationData
import com.example.desarrolloappmobili.data.UserSession
import com.example.desarrolloappmobili.models.RetrofitClient
import com.example.desarrolloappmobili.models.OfertaPractica
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyEditOfferPage(onBack: () -> Unit, onEditSuccess: () -> Unit) {
    val scope = rememberCoroutineScope()
    var currentOffer by remember { mutableStateOf<OfertaPractica?>(null) }
    var isLoadingOffer by remember { mutableStateOf(true) }

    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var requisitos by remember { mutableStateOf("") }
    var pagoOBeneficios by remember { mutableStateOf("") }
    var fechaInicio by remember { mutableStateOf("") }
    var fechaFin by remember { mutableStateOf("") }

    var selectedCountry by remember { mutableStateOf("Chile") }
    var region by remember { mutableStateOf("") }
    var comuna by remember { mutableStateOf("") }

    var area by remember { mutableStateOf("") }
    var modalidadState by remember { mutableStateOf("presencial") }
    var duracionDias by remember { mutableStateOf("") }
    var cuposDisponibles by remember { mutableStateOf("") }

    var deleteSelection by remember { mutableStateOf(false) } // false = No, true = Si
    var mensajeError by remember { mutableStateOf("") }

    var sectorExpanded by remember { mutableStateOf(false) }
    var showStateDialog by remember { mutableStateOf(false) }
    var showCityDialog by remember { mutableStateOf(false) }
    var locationSearchQuery by remember { mutableStateOf("") }
    
    var showSuccessDialog by remember { mutableStateOf(false) }

    val sectors = listOf(
        "Gastronomía", "Programación", "Electricidad", "Construcción",
        "Forestal", "Electrónica", "Telecomunicaciones", "Minería",
        "Química industrial", "Gráfica", "Contabilidad", "Enfermería"
    )

    var states by remember { mutableStateOf<List<String>>(emptyList()) }
    var cities by remember { mutableStateOf<List<String>>(emptyList()) }
    var isLoadingStates by remember { mutableStateOf(false) }
    var isLoadingCities by remember { mutableStateOf(false) }

    if (showSuccessDialog) {
        SuccessActionDialog(
            title = "¡Cambios Guardados!",
            message = "La información de la práctica ha sido actualizada correctamente.",
            onDismiss = {
                showSuccessDialog = false
                onEditSuccess()
            }
        )
    }

    // Cargar datos de la oferta al iniciar
    LaunchedEffect(Unit) {
        val idEmpresa = UserSession.id_empresa
        println("DEBUG_EDIT: Intentando cargar oferta para empresa: '$idEmpresa'")
        
        if (idEmpresa != null) {
            try {
                val response = RetrofitClient.apiService.getPracticasPorEmpresa(idEmpresa)
                if (response.isSuccessful && response.body()?.isNotEmpty() == true) {
                    val offer = response.body()!!.first() 
                    println("DEBUG_EDIT: Oferta cargada: ${offer.titulo} (ID: ${offer.id_oferta_practica})")
                    currentOffer = offer
                    titulo = offer.titulo
                    descripcion = offer.descripcion
                    requisitos = offer.requisitos
                    pagoOBeneficios = offer.pago_o_beneficios
                    fechaInicio = offer.fecha_inicio
                    fechaFin = offer.fecha_fin
                    area = offer.area
                    duracionDias = offer.duracion_dias.toString()
                    cuposDisponibles = offer.cupos_disponibles.toString()
                    comuna = offer.comuna ?: ""
                    region = offer.region ?: ""
                    modalidadState = offer.modalidad
                } else {
                    println("DEBUG_EDIT: No se encontraron ofertas o error ${response.code()}")
                }
            } catch (e: Exception) {
                println("DEBUG_EDIT: Excepción: ${e.message}")
                mensajeError = "Error al cargar datos"
            } finally {
                isLoadingOffer = false
            }
        } else {
            println("DEBUG_EDIT: id_empresa es NULL")
            isLoadingOffer = false
        }
    }

    LaunchedEffect(selectedCountry) {
        states = emptyList()
        if (selectedCountry.length >= 3) {
            isLoadingStates = true
            delay(800)
            states = LocationData.getStatesByCountry(selectedCountry.trim())
            isLoadingStates = false
        }
    }

    LaunchedEffect(region) {
        cities = emptyList()
        if (region.isNotEmpty()) {
            isLoadingCities = true
            cities = LocationData.getCitiesByState(selectedCountry.trim(), region)
            isLoadingCities = false
        }
    }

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
            Text(text = "Ingrese los cambios", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Amarriloo, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.width(48.dp))
        }

        if (isLoadingOffer) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Amarriloo)
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.Start
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                PublishInputFieldDesign("Título de la Práctica", titulo) { titulo = it }
                PublishInputFieldDesign("Descripción de tareas", descripcion) { descripcion = it }
                PublishInputFieldDesign("Requisitos", requisitos) { requisitos = it }
                PublishInputFieldDesign("Pago o Beneficios", pagoOBeneficios) { pagoOBeneficios = it }

                // Ciudad / Región
                LocationSelectorField(
                    label = "Región",
                    value = if (region.isEmpty()) "Seleccionar..." else region,
                    isLoading = isLoadingStates,
                    isEnabled = true,
                    onClick = {
                        locationSearchQuery = ""
                        showStateDialog = true
                    }
                )

                // Comuna / Localidad
                LocationSelectorField(
                    label = "Comuna",
                    value = if (comuna.isEmpty()) "Seleccionar..." else comuna,
                    isLoading = isLoadingCities,
                    isEnabled = true,
                    onClick = {
                        locationSearchQuery = ""
                        showCityDialog = true
                    }
                )

                // Sector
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

                // MODALIDAD
                Text("Modalidad", color = Amarriloo, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
                DropdownModalidad(
                    opcionSeleccionada = modalidadState,
                    onOpcionSeleccionada = { nuevaOpcion -> modalidadState = nuevaOpcion }
                )

                PublishInputFieldDesign("Fecha Inicio", fechaInicio, placeholder = "YYYY-MM-DD") { fechaInicio = it }
                PublishInputFieldDesign("Fecha Término", fechaFin, placeholder = "YYYY-MM-DD") { fechaFin = it }

                PublishInputFieldDesign("Cupos disponibles", cuposDisponibles, keyboardType = KeyboardType.Number) { if (it.all { c -> c.isDigit() }) cuposDisponibles = it }
                PublishInputFieldDesign("Duración de práctica (en días)", duracionDias, keyboardType = KeyboardType.Number) { if (it.all { c -> c.isDigit() }) duracionDias = it }

                Spacer(modifier = Modifier.height(24.dp))

                // Pregunta de eliminación
                Text("¿Deseas eliminar esta oferta?", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, Color.Gray, RoundedCornerShape(12.dp)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight().clickable { deleteSelection = true }.background(if (deleteSelection) Color(0xFFFFEBEE) else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Si", color = if (deleteSelection) Color.Red else Color.Gray, fontWeight = FontWeight.Bold)
                    }
                    Box(modifier = Modifier.fillMaxHeight().width(1.dp).background(Color.Gray))
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight().clickable { deleteSelection = false }.background(if (!deleteSelection) Color(0xFFE8F5E9) else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No", color = if (!deleteSelection) Color(0xFF2E7D32) else Color.Gray, fontWeight = FontWeight.Bold)
                    }
                }

                if (mensajeError.isNotEmpty()) {
                    Text(text = mensajeError, color = Color.Red, modifier = Modifier.padding(top = 8.dp))
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Botón Modificar
                ButtonClass(
                    modifier = Modifier.fillMaxWidth(),
                    Texto = "Modificar",
                    onClick = {
                        val offerId = currentOffer?.id_oferta_practica?.toString()
                        if (offerId != null) {
                            scope.launch(Dispatchers.IO) {
                                try {
                                    val updatedOffer = currentOffer!!.copy(
                                        titulo = titulo,
                                        descripcion = descripcion,
                                        requisitos = requisitos,
                                        area = area,
                                        cupos_disponibles = cuposDisponibles.toIntOrNull() ?: 0,
                                        duracion_dias = duracionDias.toIntOrNull() ?: 0,
                                        region = region,
                                        comuna = comuna,
                                        modalidad = modalidadState,
                                        fecha_inicio = fechaInicio,
                                        fecha_fin = fechaFin,
                                        pago_o_beneficios = pagoOBeneficios
                                    )
                                    val response = RetrofitClient.apiService.updateOffer(offerId, updatedOffer)
                                    withContext(Dispatchers.Main) {
                                        if (response.isSuccessful) {
                                            showSuccessDialog = true
                                        } else {
                                            mensajeError = "Error al actualizar"
                                        }
                                    }
                                } catch (e: Exception) {
                                    withContext(Dispatchers.Main) {
                                        mensajeError = "Error de conexión"
                                    }
                                }
                            }
                        }
                    }
                )
                Spacer(modifier = Modifier.height(40.dp))
            }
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
