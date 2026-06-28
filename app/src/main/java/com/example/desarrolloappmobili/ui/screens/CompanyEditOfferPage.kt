package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyEditOfferPage(onBack: () -> Unit, onEditSuccess: () -> Unit) {
    var nombreComercial by remember { mutableStateOf("<Datos ingresados anteriormente>") }
    var rut by remember { mutableStateOf("<Datos ingresados anteriormente>") }
    var razonSocial by remember { mutableStateOf("<Datos ingresados anteriormente>") }
    
    var selectedCountry by remember { mutableStateOf("Chile") }
    var selectedState by remember { mutableStateOf("") } 
    var selectedCity by remember { mutableStateOf("") }  
    
    var sector by remember { mutableStateOf("") }
    var numTrabajadores by remember { mutableStateOf("") }
    var numVacantes by remember { mutableStateOf("") }
    var tiempoActivo by remember { mutableStateOf("Mín. 15 días habiles") }

    var deleteSelection by remember { mutableStateOf(false) } // false = No, true = Si

    var sectorExpanded by remember { mutableStateOf(false) }
    var showStateDialog by remember { mutableStateOf(false) }
    var showCityDialog by remember { mutableStateOf(false) }
    var locationSearchQuery by remember { mutableStateOf("") }
    
    val sectors = listOf(
        "Gastronomía", "Programación", "Electricidad", "Construcción",
        "Forestal", "Electrónica", "Telecomunicaciones", "Minería",
        "Química industrial", "Gráfica", "Contabilidad", "Enfermería"
    )
    
    var states by remember { mutableStateOf<List<String>>(emptyList()) }
    var cities by remember { mutableStateOf<List<String>>(emptyList()) }
    var isLoadingStates by remember { mutableStateOf(false) }
    var isLoadingCities by remember { mutableStateOf(false) }

    LaunchedEffect(selectedCountry) {
        states = emptyList()
        if (selectedCountry.length >= 3) {
            isLoadingStates = true
            delay(800)
            states = LocationData.getStatesByCountry(selectedCountry.trim())
            isLoadingStates = false
        }
    }

    LaunchedEffect(selectedState) {
        cities = emptyList()
        if (selectedState.isNotEmpty()) {
            isLoadingCities = true
            cities = LocationData.getCitiesByState(selectedCountry.trim(), selectedState)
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

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            PublishInputFieldDesign("Nombre comercial de la empresa", nombreComercial) { nombreComercial = it }
            PublishInputFieldDesign("RUT", rut) { rut = it }
            PublishInputFieldDesign("Razón social registrada", razonSocial) { razonSocial = it }
            
            // Ciudad / Región (Usando componente común)
            LocationSelectorField(
                label = "Ciudad / Región",
                value = if (selectedState.isEmpty()) "<Dato seleccionado anteriormente>" else selectedState,
                isLoading = isLoadingStates,
                isEnabled = true,
                onClick = { 
                    locationSearchQuery = ""
                    showStateDialog = true 
                }
            )

            // Comuna / Localidad (Usando componente común)
            LocationSelectorField(
                label = "Comuna / Localidad",
                value = if (selectedCity.isEmpty()) "<Dato seleccionado anteriormente>" else selectedCity,
                isLoading = isLoadingCities,
                isEnabled = true,
                onClick = { 
                    locationSearchQuery = ""
                    showCityDialog = true 
                }
            )

            // Sector
            Text("Selecciona el sector", color = Amarriloo, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
            ExposedDropdownMenuBox(
                expanded = sectorExpanded,
                onExpandedChange = { sectorExpanded = !sectorExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = if(sector.isEmpty()) "<Dato seleccionado anteriormente>" else sector,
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

            PublishInputFieldDesign("N° de trabajadores", numTrabajadores, placeholder = "<Dato seleccionado anteriormente>", keyboardType = KeyboardType.Number) { numTrabajadores = it }
            PublishInputFieldDesign("N° de vacantes anuales", numVacantes, placeholder = "<Dato seleccionado anteriormente>", keyboardType = KeyboardType.Number) { numVacantes = it }

            Text("Activo por:", color = Amarriloo, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
            OutlinedTextField(
                value = tiempoActivo,
                onValueChange = { tiempoActivo = it },
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                trailingIcon = { Icon(Icons.Default.ArrowDropDown, null, tint = Amarriloo) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Amarriloo,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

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

            Spacer(modifier = Modifier.height(32.dp))

            // Botón Modificar Naranja
            ButtonClass(
                modifier = Modifier.fillMaxWidth(),
                Texto = "Modificar",
                onClick = onEditSuccess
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
