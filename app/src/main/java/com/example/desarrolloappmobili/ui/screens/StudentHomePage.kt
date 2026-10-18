package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.desarrolloappmobili.R
import com.example.desarrolloappmobili.data.LocationData
import com.example.desarrolloappmobili.data.SessionManager
import com.example.desarrolloappmobili.models.OfertaPractica
import com.example.desarrolloappmobili.models.Postulacion
import com.example.desarrolloappmobili.models.RetrofitClient
import com.example.desarrolloappmobili.ui.theme.*
import com.example.desarrolloappmobili.ui.viewmodel.PracticaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun StudentHomePage(
    onLogout: () -> Unit,
    onSettingsClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    viewModel: PracticaViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()
    var showFilter by remember { mutableStateOf(false) }
    var showQuestionsDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedOffer by remember { mutableStateOf<OfertaPractica?>(null) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var selectedOfferForInfo by remember { mutableStateOf<OfertaPractica?>(null) }

    // Estados de Filtro Aplicados
    var appliedSpecialties by remember { mutableStateOf(setOf<String>()) }
    var appliedRegion by remember { mutableStateOf("") }
    var appliedCommune by remember { mutableStateOf("") }

    val offers = viewModel.ofertasPractica

    BackgroundWrapper {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                TopHeader(
                    onLogoutClick = { showLogoutDialog = true },
                    onSettingsClick = onSettingsClick,
                    onNotificationsClick = onNotificationsClick
                )

                Spacer(modifier = Modifier.height(16.dp))

                SearchBarWithFilter(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onFilterClick = { showFilter = true }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Chips de filtros activos
                if (appliedSpecialties.isNotEmpty() || appliedRegion.isNotEmpty() || appliedCommune.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (appliedRegion.isNotEmpty()) {
                            FilterChip(
                                selected = true,
                                onClick = { appliedRegion = ""; appliedCommune = "" },
                                label = { Text(appliedRegion, fontSize = 10.sp) },
                                trailingIcon = { Icon(Icons.Default.Close, null, Modifier.size(16.dp)) }
                            )
                        }
                        if (appliedCommune.isNotEmpty()) {
                            FilterChip(
                                selected = true,
                                onClick = { appliedCommune = "" },
                                label = { Text(appliedCommune, fontSize = 10.sp) },
                                trailingIcon = { Icon(Icons.Default.Close, null, Modifier.size(16.dp)) }
                            )
                        }
                        appliedSpecialties.forEach { spec ->
                            FilterChip(
                                selected = true,
                                onClick = { appliedSpecialties = appliedSpecialties - spec },
                                label = { Text(spec, fontSize = 10.sp) },
                                trailingIcon = { Icon(Icons.Default.Close, null, Modifier.size(16.dp)) }
                            )
                        }
                    }
                }

                if (offers.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Amarriloo)
                    }
                } else {
                    val filteredOffers = offers.filter { offer ->
                        val matchQuery = offer.titulo.contains(searchQuery, ignoreCase = true) ||
                                       offer.area.contains(searchQuery, ignoreCase = true)
                        val matchSpec = appliedSpecialties.isEmpty() || offer.area in appliedSpecialties
                        val matchRegion = appliedRegion.isEmpty() || offer.region.equals(appliedRegion, ignoreCase = true)
                        val matchCommune = appliedCommune.isEmpty() || offer.comuna.equals(appliedCommune, ignoreCase = true)
                        
                        matchQuery && matchSpec && matchRegion && matchCommune
                    }

                    if (filteredOffers.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            Text("No hay resultados para tu búsqueda.", color = Color.White)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(filteredOffers) { offer ->
                                OfferCard(
                                    offer = offer,
                                    onPostularClick = {
                                        selectedOffer = offer
                                        showQuestionsDialog = true
                                    },
                                    onInfoClick = {
                                        selectedOfferForInfo = offer
                                        showInfoDialog = true
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (showFilter) {
                FilterOverlay(
                    initialSpecialties = appliedSpecialties,
                    initialRegion = appliedRegion,
                    initialCommune = appliedCommune,
                    onDismiss = { showFilter = false },
                    onApply = { specs, reg, com ->
                        appliedSpecialties = specs
                        appliedRegion = reg
                        appliedCommune = com
                        showFilter = false
                    }
                )
            }

            if (showQuestionsDialog && selectedOffer != null) {
                PostulationQuestionsDialog(
                    offer = selectedOffer!!,
                    onFinish = {
                        showQuestionsDialog = false
                        showSuccessDialog = true
                    },
                    onDismiss = { showQuestionsDialog = false }
                )
            }

            if (showSuccessDialog) {
                SuccessPostulationDialog(onDismiss = { showSuccessDialog = false })
            }

            if (showLogoutDialog) {
                LogoutConfirmationDialog(
                    onConfirm = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    onDismiss = { showLogoutDialog = false }
                )
            }
            if (showInfoDialog && selectedOfferForInfo != null) {
                OfertaInfoDialog(
                    offer = selectedOfferForInfo!!,
                    onDismiss = { showInfoDialog = false }
                )
            }
        }
    }
}

@Composable
fun PostulationQuestionsDialog(offer: OfertaPractica, onFinish: () -> Unit, onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    val answers = remember { mutableStateMapOf<Int, String>() }
    val questions = offer.preguntas_postulacion
    val allAnswered = questions.isEmpty() ||
            questions.indices.all { answers[it]?.isNotBlank() == true }

    var isSubmitting by remember { mutableStateOf(false) }
    var postulationError by remember { mutableStateOf("") }

    val textColor = if (isSystemInDarkTheme()) Color.White else Color.Black

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            val titleText = if (questions.isEmpty()) "Confirmar Postulación" else "Preguntas de Postulación"
            Text(text = titleText, fontWeight = FontWeight.Bold, color = textColor)
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            ) {
                if (questions.isEmpty()) {
                    Text(
                        text = "¿Estás seguro de que deseas postular a la oferta: ${offer.titulo}?",
                        color = textColor
                    )
                } else {
                    questions.forEachIndexed { index, question ->
                        Column {
                            Text(text = "${index + 1}. $question", color = textColor, fontSize = 14.sp)
                            OutlinedTextField(
                                value = answers[index] ?: "",
                                onValueChange = { answers[index] = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Desarrolle su respuesta...") },
                                minLines = 2
                            )
                        }
                    }
                }
                
                if (postulationError.isNotEmpty()) {
                    Text(text = postulationError, color = Color.Red, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            if (allAnswered && !isSubmitting) {
                Button(
                    onClick = {
                        val idEstudiante = SessionManager.idEstudiante
                        val idPractica = offer.id_practica
                        
                        if (idEstudiante != null && idPractica != null) {
                            isSubmitting = true
                            scope.launch(Dispatchers.IO) {
                                try {
                                    // Combinamos las respuestas en la carta de presentación
                                    val carta = if (questions.isNotEmpty()) {
                                        questions.mapIndexed { i, q -> "P: $q\nR: ${answers[i]}" }.joinToString("\n\n")
                                    } else {
                                        "Postulación enviada desde la app."
                                    }

                                    val nuevaPostulacion = Postulacion(
                                        id_estudiante = idEstudiante,
                                        id_practica = idPractica,
                                        id_empresa = offer.id_empresa, // Agregamos el ID de la empresa
                                        carta_presentacion = carta
                                    )

                                    val response = RetrofitClient.apiService.registrarPostulacion(nuevaPostulacion)
                                    
                                    withContext(Dispatchers.Main) {
                                        if (response.isSuccessful) {
                                            onFinish()
                                        } else {
                                            postulationError = "Error al postular: ${response.code()}"
                                        }
                                        isSubmitting = false
                                    }
                                } catch (e: Exception) {
                                    withContext(Dispatchers.Main) {
                                        postulationError = "Error de conexión"
                                        isSubmitting = false
                                    }
                                }
                            }
                        } else {
                            postulationError = "Faltan datos de sesión."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isSubmitting) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                    else Text("Finalizar y Postular", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Cancelar", color = textColor)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun TopHeader(
    onLogoutClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onNotificationsClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .background(Color.White, RoundedCornerShape(50.dp))
                .padding(end = 16.dp)
                .height(60.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(Color.DarkGray)
                    .border(2.dp, Color.Black, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Avatar",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = SessionManager.nombreEstudiante ?: "Estudiante",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = SessionManager.especialidadEstudiante ?: "Título técnico",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onSettingsClick) {
                Icon(Icons.Default.Settings, contentDescription = "Configuración", tint = Amarriloo, modifier = Modifier.size(32.dp))
            }
            IconButton(onClick = onNotificationsClick) {
                Icon(Icons.Default.Notifications, contentDescription = "Notificaciones", tint = Amarriloo, modifier = Modifier.size(32.dp))
            }
            IconButton(onClick = onLogoutClick) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar Sesión", tint = Amarriloo, modifier = Modifier.size(32.dp))
            }
        }
    }
}

@Composable
fun SearchBarWithFilter(
    query: String,
    onQueryChange: (String) -> Unit,
    onFilterClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Buscar..", color = Color.Gray) },
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
                .background(Color.White, RoundedCornerShape(8.dp)),
            trailingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = Color.Black)
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                disabledBorderColor = Color.Transparent
            ),
            shape = RoundedCornerShape(8.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        IconButton(
            onClick = onFilterClick,
            modifier = Modifier
                .size(48.dp)
                .border(1.dp, Color.Black, RoundedCornerShape(8.dp))
                .background(Color.White, RoundedCornerShape(8.dp))
        ) {
            Icon(Icons.Default.FilterAlt, contentDescription = "Filtro")
        }
    }
}

@Composable
fun OfferCard(offer: OfertaPractica, onPostularClick: () -> Unit, onInfoClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color.Black),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_background),
                        contentDescription = "Empresa Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = offer.titulo,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = offer.descripcion,
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                            color = Color.DarkGray
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = NaranjaTimer,
                    border = BorderStroke(1.dp, Color.Black),
                    modifier = Modifier
                        .padding(8.dp)
                        .size(32.dp)
                        .align(Alignment.TopStart)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        modifier = Modifier.padding(4.dp),
                        tint = Color.Black
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ButtonClass(
                modifier = Modifier.weight(1f),
                Texto = "Más información",
                onClick = onInfoClick
            )

            ButtonClass2(
                modifier = Modifier.weight(1f),
                Texto = "Postular",
                onClick = onPostularClick
            )
        }
    }
}

@Composable
fun FilterOverlay(
    initialSpecialties: Set<String>,
    initialRegion: String,
    initialCommune: String,
    onDismiss: () -> Unit,
    onApply: (Set<String>, String, String) -> Unit
) {
    var tempSpecialties by remember { mutableStateOf(initialSpecialties) }
    var tempRegion by remember { mutableStateOf(initialRegion) }
    var tempCommune by remember { mutableStateOf(initialCommune) }

    var states by remember { mutableStateOf<List<String>>(emptyList()) }
    var cities by remember { mutableStateOf<List<String>>(emptyList()) }
    var isLoadingStates by remember { mutableStateOf(false) }
    var isLoadingCities by remember { mutableStateOf(false) }

    var showStateDialog by remember { mutableStateOf(false) }
    var showCityDialog by remember { mutableStateOf(false) }
    var locationSearchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        isLoadingStates = true
        states = LocationData.getStatesByCountry("Chile")
        isLoadingStates = false
    }

    LaunchedEffect(tempRegion) {
        if (tempRegion.isNotEmpty()) {
            isLoadingCities = true
            cities = LocationData.getCitiesByState("Chile", tempRegion)
            isLoadingCities = false
        } else {
            cities = emptyList()
            tempCommune = ""
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onDismiss() }
            .background(Color.Black.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(32.dp)
                .fillMaxWidth()
                .clickable(enabled = false) { },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E))
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Filtros", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, null, tint = Color.White) }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Selector de Ubicación
                Text("Ubicación", color = Amarriloo, fontWeight = FontWeight.Bold)
                
                LocationSelectorField(
                    label = "Región",
                    value = if (isLoadingStates) "Cargando..." else if (tempRegion.isEmpty()) "Seleccionar Región" else tempRegion,
                    isLoading = isLoadingStates,
                    isEnabled = true,
                    onClick = {
                        locationSearchQuery = ""
                        showStateDialog = true
                    }
                )

                LocationSelectorField(
                    label = "Comuna",
                    value = if (isLoadingCities) "Cargando..." else if (tempCommune.isEmpty()) "Todas las comunas" else tempCommune,
                    isLoading = isLoadingCities,
                    isEnabled = tempRegion.isNotEmpty(),
                    onClick = {
                        locationSearchQuery = ""
                        showCityDialog = true
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text("Áreas de interés", color = Amarriloo, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                val categories = sectors // Reutilizamos la lista de sectores

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.height(200.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { category ->
                        val isSelected = category in tempSpecialties
                        Surface(
                            modifier = Modifier.clickable {
                                tempSpecialties = if (isSelected) tempSpecialties - category else tempSpecialties + category
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) Amarriloo else Color.White.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, if (isSelected) Amarriloo else Color.Gray)
                        ) {
                            Text(
                                text = category,
                                modifier = Modifier.padding(8.dp),
                                fontSize = 11.sp,
                                color = if (isSelected) Color.Black else Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TextButton(
                        onClick = {
                            tempSpecialties = emptySet()
                            tempRegion = ""
                            tempCommune = ""
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Limpiar", color = Color.White)
                    }

                    Button(
                        onClick = { onApply(tempSpecialties, tempRegion, tempCommune) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Amarriloo),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Aplicar", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showStateDialog) {
        LocationSearchDialog(
            title = "Seleccionar Región",
            list = states,
            query = locationSearchQuery,
            onQueryChange = { locationSearchQuery = it },
            onSelect = { tempRegion = it; showStateDialog = false },
            onDismiss = { showStateDialog = false }
        )
    }

    if (showCityDialog) {
        LocationSearchDialog(
            title = "Seleccionar Comuna",
            list = cities,
            query = locationSearchQuery,
            onQueryChange = { locationSearchQuery = it },
            onSelect = { tempCommune = it; showCityDialog = false },
            onDismiss = { showCityDialog = false }
        )
    }
}

val sectors = listOf(
    "Gastronomía", "Programación", "Electricidad", "Construcción",
    "Forestal", "Electrónica", "Telecomunicaciones", "Minería",
    "Química industrial", "Gráfica", "Contabilidad", "Enfermería"
)


@Composable
fun SuccessPostulationDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "Ok",
                    fontWeight = FontWeight.Bold,
                    color = if (isSystemInDarkTheme()) Color.White else Color.Black
                )
            }
        },
        icon = {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(80.dp)
            )
        },
        title = {
            Text(
                text = "¡Postulación Exitosa!",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSystemInDarkTheme()) Color.White else Color.Black
            )
        },
        text = {
            Text(
                text = "Pronto recibirás noticias sobre tu postulación, recuerda estar atento a tu correo.",
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                color = if (isSystemInDarkTheme()) Color.White else Color.Black
            )
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp)
    )
}