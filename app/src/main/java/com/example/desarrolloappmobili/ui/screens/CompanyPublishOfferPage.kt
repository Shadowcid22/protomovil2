package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.desarrolloappmobili.data.LocationData
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import com.example.desarrolloappmobili.ui.theme.AzulLogo
import kotlinx.coroutines.delay
import java.text.Normalizer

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

    // Función auxiliar para normalizar texto (quitar tildes para búsqueda)
    fun String.normalizeForSearch(): String {
        return Normalizer.normalize(this, Normalizer.Form.NFD)
            .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
            .lowercase()
            .trim()
    }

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

    val isFormValid = nombreComercial.isNotBlank() && 
                      rut.isNotBlank() && 
                      razonSocial.isNotBlank() && 
                      selectedCountry.isNotBlank() &&
                      selectedState.isNotBlank() &&
                      selectedCity.isNotBlank() &&
                      sector.isNotBlank() && 
                      numTrabajadores.isNotBlank() && 
                      numVacantes.isNotBlank() &&
                      tiempoActivo.isNotBlank()

    BackgroundWrapper {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 40.dp, start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp).clip(CircleShape).border(2.dp, Color.Black, CircleShape).background(Color.White)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar", tint = Color.Black)
            }
            Text(text = "Ingresa los datos", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.width(48.dp))
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            PublishInputField("Nombre comercial de la empresa", nombreComercial) { nombreComercial = it }
            
            PublishInputField("RUT", rut, placeholder = "12.345.678-K") { newValue ->
                if (newValue.all { it.isDigit() || it.uppercaseChar() == 'K' || it == '-' || it == '.' }) rut = newValue
            }

            PublishInputField("Razón social registrada", razonSocial) { razonSocial = it }

            PublishInputField("País", selectedCountry, placeholder = "Ej: Chile") { 
                selectedCountry = it
            }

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

            Text("Selecciona el sector", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
            Spacer(modifier = Modifier.height(4.dp))
            ExposedDropdownMenuBox(
                expanded = sectorExpanded,
                onExpandedChange = { sectorExpanded = !sectorExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = sector,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().menuAnchor().background(Color.White, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = { Icon(if (sectorExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown, null, tint = Color.Black) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.Black, unfocusedTextColor = Color.Black)
                )
                ExposedDropdownMenu(expanded = sectorExpanded, onDismissRequest = { sectorExpanded = false }, modifier = Modifier.background(Color.White)) {
                    sectors.forEach { s ->
                        DropdownMenuItem(text = { Text(s, color = Color.Black) }, onClick = { sector = s; sectorExpanded = false })
                    }
                }
            }

            PublishInputField("N° de trabajadores", numTrabajadores, keyboardType = KeyboardType.Number) { if (it.all { c -> c.isDigit() }) numTrabajadores = it }
            PublishInputField("N° de vacantes", numVacantes, keyboardType = KeyboardType.Number) { if (it.all { c -> c.isDigit() }) numVacantes = it }
            PublishInputField("Activo por (en días):", tiempoActivo, keyboardType = KeyboardType.Number) { if (it.all { c -> c.isDigit() }) tiempoActivo = it }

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
                    OutlinedTextField(value = q, onValueChange = { questions[i] = it }, modifier = Modifier.weight(1f).background(Color.White, RoundedCornerShape(8.dp)), shape = RoundedCornerShape(8.dp), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.Black, unfocusedTextColor = Color.Black))
                    IconButton(onClick = { questions.removeAt(i) }) { Icon(Icons.Default.Delete, null, tint = Color.Red) }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "Al hacer clic aceptas las Condiciones Legales y la Política de Privacidad, Condiciones de contratación, Solicitud de Ayuda.", fontSize = 10.sp, color = Color.LightGray, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onPublishSuccess,
                enabled = isFormValid,
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzulLogo, contentColor = Amarriloo, disabledContainerColor = Color.Gray.copy(alpha = 0.6f)),
                border = BorderStroke(1.5.dp, if (isFormValid) Amarriloo else Color.Transparent),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Text("Crear nueva oferta", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Text(text = "Si te equivocas en algún dato o quieres modificar puedes hacerlo después sin problemas", fontSize = 12.sp, color = Color.LightGray, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp, bottom = 40.dp).fillMaxWidth())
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

@Composable
fun LocationSelectorField(label: String, value: String, isLoading: Boolean, isEnabled: Boolean, onClick: () -> Unit) {
    Column(modifier = Modifier.padding(top = 16.dp)) {
        Text(text = label, color = Color.White, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Box(modifier = Modifier.fillMaxWidth().clickable(enabled = isEnabled && !isLoading) { onClick() }) {
            OutlinedTextField(
                value = value,
                onValueChange = {},
                readOnly = true,
                enabled = false,
                modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = Color.Black)
                    else Icon(Icons.Default.ArrowDropDown, null, tint = if (isEnabled) Color.Black else Color.Gray, modifier = Modifier.size(32.dp))
                },
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = Color.Black, 
                    disabledBorderColor = if (isEnabled) Color.Black else Color.Gray, 
                    disabledContainerColor = Color.Transparent,
                    disabledPlaceholderColor = Color.Gray
                )
            )
        }
    }
}

@Composable
fun LocationSearchDialog(title: String, list: List<String>, query: String, onQueryChange: (String) -> Unit, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    fun String.normalizeForSearch(): String {
        return Normalizer.normalize(this, Normalizer.Form.NFD)
            .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
            .lowercase()
            .trim()
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.8f), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, null, tint = Color.Black) }
                }
                OutlinedTextField(
                    value = query, 
                    onValueChange = onQueryChange, 
                    modifier = Modifier.fillMaxWidth(), 
                    placeholder = { Text("Buscar...") }, 
                    leadingIcon = { Icon(Icons.Default.Search, null) }, 
                    shape = RoundedCornerShape(12.dp), 
                    singleLine = true, 
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.Black, unfocusedTextColor = Color.Black)
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    val queryNormalized = query.normalizeForSearch()
                    val filtered = if (queryNormalized.isEmpty()) list else list.filter { it.normalizeForSearch().contains(queryNormalized) }
                    items(filtered) { item ->
                        Box(modifier = Modifier.fillMaxWidth().clickable { onSelect(item) }.padding(vertical = 12.dp, horizontal = 8.dp)) {
                            Text(text = item, color = Color.Black)
                        }
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

@Composable
fun PublishInputField(label: String, value: String, placeholder: String = "", keyboardType: KeyboardType = KeyboardType.Text, onValueChange: (String) -> Unit) {
    Column(modifier = Modifier.padding(top = 16.dp)) {
        Text(text = label, color = Color.White, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            placeholder = { if (placeholder.isNotEmpty()) Text(placeholder) },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Black, unfocusedBorderColor = Color.Gray, focusedTextColor = Color.Black, unfocusedTextColor = Color.Black)
        )
    }
}
