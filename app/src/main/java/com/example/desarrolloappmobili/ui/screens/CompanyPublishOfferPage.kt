package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desarrolloappmobili.data.LocationData
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyPublishOfferPage(onBack: () -> Unit, onPublishSuccess: () -> Unit) {
    var nombreComercial by remember { mutableStateOf("") }
    var rut by remember { mutableStateOf("") }
    var razonSocial by remember { mutableStateOf("") }
    
    // Jerarquía de Ubicación
    var selectedCountry by remember { mutableStateOf("Chile") }
    var selectedState by remember { mutableStateOf("") } 
    var selectedCity by remember { mutableStateOf("") }  
    
    var sector by remember { mutableStateOf("") }
    var numTrabajadores by remember { mutableStateOf("") }
    var numVacantes by remember { mutableStateOf("") }
    var tiempoActivo by remember { mutableStateOf("") }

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

    LaunchedEffect(selectedCountry) {
        states = emptyList()
        selectedState = ""
        selectedCity = ""
        if (selectedCountry.length >= 3) {
            isLoadingStates = true
            delay(800)
            states = LocationData.getStatesByCountry(selectedCountry.trim())
            isLoadingStates = false
        }
    }

    LaunchedEffect(selectedState) {
        cities = emptyList()
        selectedCity = ""
        if (selectedState.isNotEmpty()) {
            isLoadingCities = true
            cities = LocationData.getCitiesByState(selectedCountry.trim(), selectedState)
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
            Text(text = "Ingresa los datos", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Amarriloo, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.width(48.dp))
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            PublishInputFieldDesign("Nombre comercial de la empresa", nombreComercial) { nombreComercial = it }
            
            PublishInputFieldDesign("RUT", rut, placeholder = "12.345.678-K") { newValue ->
                if (newValue.all { it.isDigit() || it.uppercaseChar() == 'K' || it == '-' || it == '.' }) rut = newValue
            }

            PublishInputFieldDesign("Razón social registrada", razonSocial) { razonSocial = it }

            PublishInputFieldDesign("País", selectedCountry, placeholder = "Ej: Chile") { 
                selectedCountry = it
            }

            // Ciudad / Región (Usando componente común)
            LocationSelectorField(
                label = "Ciudad / Región",
                value = if (isLoadingStates) "Cargando..." else selectedState,
                isLoading = isLoadingStates,
                isEnabled = states.isNotEmpty() || isLoadingStates,
                onClick = { 
                    locationSearchQuery = ""
                    showStateDialog = true 
                }
            )

            // Comuna / Localidad (Usando componente común)
            LocationSelectorField(
                label = "Comuna / Localidad",
                value = if (isLoadingCities) "Cargando..." else selectedCity,
                isLoading = isLoadingCities,
                isEnabled = selectedState.isNotEmpty(),
                onClick = { 
                    locationSearchQuery = ""
                    showCityDialog = true 
                }
            )

            // SECTOR
            Text("Selecciona el sector", color = Amarriloo, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
            ExposedDropdownMenuBox(
                expanded = sectorExpanded,
                onExpandedChange = { sectorExpanded = !sectorExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = sector,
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
                        DropdownMenuItem(text = { Text(s, color = Color.Black) }, onClick = { sector = s; sectorExpanded = false })
                    }
                }
            }

            PublishInputFieldDesign("N° de trabajadores", numTrabajadores, keyboardType = KeyboardType.Number) { if (it.all { c -> c.isDigit() }) numTrabajadores = it }
            PublishInputFieldDesign("N° de vacantes", numVacantes, keyboardType = KeyboardType.Number) { if (it.all { c -> c.isDigit() }) numVacantes = it }
            PublishInputFieldDesign("Activo por (en días):", tiempoActivo, keyboardType = KeyboardType.Number) { if (it.all { c -> c.isDigit() }) tiempoActivo = it }

            Spacer(modifier = Modifier.height(32.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(16.dp))
            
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
                onClick = onPublishSuccess
            )
            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    if (showStateDialog) {
        LocationSearchDialog(
            title = "Seleccionar Ciudad/Región",
            list = states,
            query = locationSearchQuery,
            onQueryChange = { locationSearchQuery = it },
            onSelect = { selectedState = it; showStateDialog = false },
            onDismiss = { showStateDialog = false }
        )
    }
    
    if (showCityDialog) {
        LocationSearchDialog(
            title = "Seleccionar Comuna/Localidad",
            list = cities,
            query = locationSearchQuery,
            onQueryChange = { locationSearchQuery = it },
            onSelect = { selectedCity = it; showCityDialog = false },
            onDismiss = { showCityDialog = false }
        )
    }
}
