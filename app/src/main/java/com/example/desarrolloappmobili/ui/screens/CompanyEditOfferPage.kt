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
    
    val companyOffers = remember { mutableStateListOf<OfertaPractica>() }
    var currentOffer by remember { mutableStateOf<OfertaPractica?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var mensajeError by remember { mutableStateOf("") }

    // Estados del formulario
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var requisitos by remember { mutableStateOf("") }
    var pagoOBeneficios by remember { mutableStateOf("") }
    var fechaInicio by remember { mutableStateOf("") }
    var fechaFin by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("") }
    var comuna by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var modalidadState by remember { mutableStateOf("presencial") }
    var duracionDias by remember { mutableStateOf("") }
    var cuposDisponibles by remember { mutableStateOf("") }

    var deleteSelection by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    // Diálogos y Menús
    var sectorExpanded by remember { mutableStateOf(false) }
    var showStateDialog by remember { mutableStateOf(false) }
    var showCityDialog by remember { mutableStateOf(false) }
    var locationSearchQuery by remember { mutableStateOf("") }
    val sectors = listOf("Gastronomía", "Programación", "Electricidad", "Construcción", "Forestal", "Electrónica", "Telecomunicaciones", "Minería", "Química industrial", "Gráfica", "Contabilidad", "Enfermería")
    var states by remember { mutableStateOf<List<String>>(emptyList()) }
    var cities by remember { mutableStateOf<List<String>>(emptyList()) }
    var isLoadingStates by remember { mutableStateOf(false) }
    var isLoadingCities by remember { mutableStateOf(false) }

    // Sincronizar estados cuando se selecciona una oferta
    LaunchedEffect(currentOffer) {
        currentOffer?.let { offer ->
            titulo = offer.titulo
            descripcion = offer.descripcion
            requisitos = offer.requisitos
            pagoOBeneficios = offer.pago_o_beneficios
            fechaInicio = offer.fecha_inicio
            fechaFin = offer.fecha_fin
            region = offer.region
            comuna = offer.comuna
            area = offer.area
            modalidadState = offer.modalidad
            duracionDias = offer.duracion_dias.toString()
            cuposDisponibles = offer.cupos_disponibles.toString()
            deleteSelection = false
        }
    }

    // Función para refrescar lista
    val refreshOffers: suspend () -> Unit = {
        val idEmpresa = UserSession.id_empresa
        if (idEmpresa != null) {
            try {
                val response = RetrofitClient.apiService.getPracticasPorEmpresa(idEmpresa)
                if (response.isSuccessful) {
                    companyOffers.clear()
                    companyOffers.addAll(response.body() ?: emptyList())
                }
            } catch (e: Exception) {
                mensajeError = "Error al conectar con servidor"
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshOffers()
        // Cargar regiones iniciales
        isLoadingStates = true
        states = LocationData.getStatesByCountry("Chile")
        isLoadingStates = false
    }

    // Cargar ciudades cuando cambia la región
    LaunchedEffect(region) {
        if (region.isNotEmpty()) {
            isLoadingCities = true
            cities = LocationData.getCitiesByState("Chile", region)
            isLoadingCities = false
        }
    }

    if (showSuccessDialog) {
        SuccessActionDialog(
            title = "¡Éxito!",
            message = "La oferta ha sido actualizada correctamente.",
            onDismiss = {
                showSuccessDialog = false
                currentOffer = null // Volver a la lista
                scope.launch { refreshOffers() }
            }
        )
    }

    if (showDeleteConfirmDialog) {
        StyledAlertDialog(
            title = "Eliminar Oferta",
            message = "¿Deseas eliminar permanentemente esta publicación?",
            confirmText = "Eliminar",
            onConfirm = {
                showDeleteConfirmDialog = false
                currentOffer?.id_practica?.let { id ->
                    scope.launch(Dispatchers.IO) {
                        try {
                            val response = RetrofitClient.apiService.deleteOffer(id)
                            withContext(Dispatchers.Main) {
                                if (response.isSuccessful) showSuccessDialog = true
                                else mensajeError = "Error al eliminar"
                            }
                        } catch (e: Exception) {
                            withContext(Dispatchers.Main) { mensajeError = "Error de conexión" }
                        }
                    }
                }
            },
            onDismissRequest = { showDeleteConfirmDialog = false },
            dismissText = "Cancelar",
            onDismiss = { showDeleteConfirmDialog = false }
        )
    }

    BackgroundWrapper {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 40.dp, start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                if (currentOffer == null) onBack()
                else currentOffer = null
            }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar", tint = Amarriloo, modifier = Modifier.size(32.dp))
            }
            Text(
                text = if (currentOffer == null) "Selecciona Oferta" else "Editar Práctica",
                fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Amarriloo,
                modifier = Modifier.weight(1f), textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.width(48.dp))
        }

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Amarriloo)
            }
        } else if (currentOffer == null) {
            // MOSTRAR LISTA DE SELECCIÓN
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.Start
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                if (companyOffers.isEmpty()) {
                    Text("No tienes ofertas registradas.", color = Color.White, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                } else {
                    companyOffers.forEach { offer ->
                        OfferPlaceholderCard(offer.titulo, onClick = { currentOffer = offer })
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        } else {
            // MOSTRAR FORMULARIO
            Column(Modifier.fillMaxSize().padding(horizontal = 32.dp).verticalScroll(rememberScrollState())) {
                Spacer(Modifier.height(24.dp))
                PublishInputFieldDesign("Título", titulo) { titulo = it }
                PublishInputFieldDesign("Descripción", descripcion) { descripcion = it }
                PublishInputFieldDesign("Requisitos", requisitos) { requisitos = it }
                PublishInputFieldDesign("Pago o Beneficios", pagoOBeneficios) { pagoOBeneficios = it }

                LocationSelectorField("Región", if (region.isEmpty()) "Seleccionar..." else region, isLoadingStates, true) { 
                    locationSearchQuery = ""
                    showStateDialog = true 
                }
                LocationSelectorField("Comuna", if (comuna.isEmpty()) "Seleccionar..." else comuna, isLoadingCities, true) { 
                    locationSearchQuery = ""
                    showCityDialog = true 
                }

                Text("Área", color = Amarriloo, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
                ExposedDropdownMenuBox(sectorExpanded, { sectorExpanded = !sectorExpanded }, Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = if(area.isEmpty()) "Seleccionar sector" else area,
                        onValueChange = {}, readOnly = true,
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        textStyle = TextStyle(Color.White, 16.sp),
                        trailingIcon = { Icon(if (sectorExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown, null, tint = Amarriloo) },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Amarriloo, unfocusedBorderColor = Color.Gray)
                    )
                    ExposedDropdownMenu(sectorExpanded, { sectorExpanded = false }, Modifier.background(Color.White)) {
                        sectors.forEach { s ->
                            DropdownMenuItem(text = { Text(s, color = Color.Black) }, onClick = { area = s; sectorExpanded = false })
                        }
                    }
                }

                Text("Modalidad", color = Amarriloo, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
                DropdownModalidad(modalidadState) { modalidadState = it }

                PublishInputFieldDesign("Fecha Inicio", fechaInicio, "YYYY-MM-DD") { fechaInicio = it }
                PublishInputFieldDesign("Fecha Término", fechaFin, "YYYY-MM-DD") { fechaFin = it }
                PublishInputFieldDesign("Cupos", cuposDisponibles, keyboardType = KeyboardType.Number) { if (it.all { c -> c.isDigit() }) cuposDisponibles = it }
                PublishInputFieldDesign("Duración (días)", duracionDias, keyboardType = KeyboardType.Number) { if (it.all { c -> c.isDigit() }) duracionDias = it }

                Spacer(Modifier.height(32.dp))
                
                Text("¿Deseas eliminar esta oferta?", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(12.dp)).background(Color.White).border(1.dp, Color.Gray, RoundedCornerShape(12.dp)), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f).fillMaxHeight().clickable { deleteSelection = true }.background(if (deleteSelection) Color(0xFFFFEBEE) else Color.Transparent), contentAlignment = Alignment.Center) { Text("Si", color = if (deleteSelection) Color.Red else Color.Gray, fontWeight = FontWeight.Bold) }
                    Box(Modifier.fillMaxHeight().width(1.dp).background(Color.Gray))
                    Box(Modifier.weight(1f).fillMaxHeight().clickable { deleteSelection = false }.background(if (!deleteSelection) Color(0xFFE8F5E9) else Color.Transparent), contentAlignment = Alignment.Center) { Text("No", color = if (!deleteSelection) Color(0xFF2E7D32) else Color.Gray, fontWeight = FontWeight.Bold) }
                }

                if (mensajeError.isNotEmpty()) Text(mensajeError, color = Color.Red, modifier = Modifier.padding(top = 8.dp))

                Spacer(Modifier.height(32.dp))

                ButtonClass(Modifier.fillMaxWidth(), if (deleteSelection) "ELIMINAR PUBLICACIÓN" else "GUARDAR CAMBIOS") {
                    if (deleteSelection) {
                        showDeleteConfirmDialog = true
                    } else {
                        currentOffer?.id_practica?.let { id ->
                            scope.launch(Dispatchers.IO) {
                                try {
                                    val updated = currentOffer!!.copy(
                                        titulo = titulo, descripcion = descripcion, requisitos = requisitos,
                                        area = area, cupos_disponibles = cuposDisponibles.toIntOrNull() ?: 1,
                                        duracion_dias = duracionDias.toIntOrNull() ?: 0, region = region,
                                        comuna = comuna, modalidad = modalidadState,
                                        fecha_inicio = fechaInicio, fecha_fin = fechaFin,
                                        pago_o_beneficios = pagoOBeneficios
                                    )
                                    val response = RetrofitClient.apiService.updateOffer(id, updated)
                                    withContext(Dispatchers.Main) {
                                        if (response.isSuccessful) showSuccessDialog = true
                                        else mensajeError = "Error al actualizar la oferta"
                                    }
                                } catch (e: Exception) {
                                    withContext(Dispatchers.Main) { mensajeError = "Error de conexión" }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(40.dp))
            }
        }
    }

    if (showStateDialog) {
        LocationSearchDialog("Seleccionar Región", states, locationSearchQuery, { locationSearchQuery = it }, { region = it; showStateDialog = false }, { showStateDialog = false })
    }
    if (showCityDialog) {
        LocationSearchDialog("Seleccionar Comuna", cities, locationSearchQuery, { locationSearchQuery = it }, { comuna = it; showCityDialog = false }, { showCityDialog = false })
    }
}
