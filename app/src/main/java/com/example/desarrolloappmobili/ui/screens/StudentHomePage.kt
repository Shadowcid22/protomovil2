package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desarrolloappmobili.R
import com.example.desarrolloappmobili.ui.theme.*
import com.example.desarrolloappmobili.ui.screens.ButtonClass

// Data class para simular las ofertas
data class InternshipOffer(
    val id: Int,
    val companyName: String,
    val description: String,
    val date: String,
    val questions: List<String> = emptyList() // Las preguntas ahora vienen de la empresa
)

@Composable
fun StudentHomePage(
    onLogout: () -> Unit,
    onSettingsClick: () -> Unit,
    onNotificationsClick: () -> Unit
) {
    var showFilter by remember { mutableStateOf(false) }
    var showQuestionsDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedOffer by remember { mutableStateOf<InternshipOffer?>(null) }

    val dummyOffers = listOf(
        InternshipOffer(1, "Nombre empresa", "bla bla bla...", ""),
        InternshipOffer(2, "Nombre empresa", "bla bla bla...", ""),
        InternshipOffer(3, "Nombre empresa", "bla bla bla...", "")
    )

    BackgroundWrapper {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // 1. Header (Perfil, Configuración, Notificaciones)
                TopHeader(
                    onLogoutClick = { showLogoutDialog = true },
                    onSettingsClick = onSettingsClick,
                    onNotificationsClick = onNotificationsClick
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Barra de búsqueda y Filtro
                SearchBarWithFilter(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onFilterClick = { showFilter = !showFilter }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 3. Lista de Ofertas
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(dummyOffers) { offer ->
                        OfferCard(
                            offer = offer,
                            onPostularClick = { 
                                selectedOffer = offer
                                showQuestionsDialog = true 
                            }
                        )
                    }
                }
            }

            // Overlay de Filtro (Si está activo)
            if (showFilter) {
                FilterOverlay(onDismiss = { showFilter = false })
            }

            // Diálogo de Preguntas de Postulación (Cargadas dinámicamente)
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

            // Diálogo de Éxito
            if (showSuccessDialog) {
                SuccessPostulationDialog(onDismiss = { showSuccessDialog = false })
            }

            // Diálogo de Cerrar Sesión
            if (showLogoutDialog) {
                LogoutConfirmationDialog(
                    onConfirm = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    onDismiss = { showLogoutDialog = false }
                )
            }
        }
    }
}
//for ()
@Composable
fun PostulationQuestionsDialog(offer: InternshipOffer, onFinish: () -> Unit, onDismiss: () -> Unit) {
    // Almacena las respuestas dinámicamente
    val answers = remember { mutableStateMapOf<Int, String>() }
    
    // El botón aparece si no hay preguntas O si todas las preguntas de la empresa fueron respondidas
    val allAnswered = offer.questions.isEmpty() || 
                      offer.questions.indices.all { answers[it]?.isNotBlank() == true }
    
    val textColor = if (isSystemInDarkTheme()) Color.White else Color.Black

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            val titleText = if (offer.questions.isEmpty()) "Confirmar Postulación" else "Preguntas de ${offer.companyName}"
            Text(text = titleText, fontWeight = FontWeight.Bold, color = textColor)
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            ) {
                if (offer.questions.isEmpty()) {
                    Text(
                        text = "¿Estás seguro de que deseas postular a la oferta de ${offer.companyName}?",
                        color = textColor
                    )
                } else {
                    offer.questions.forEachIndexed { index, question ->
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
            }
        },
        confirmButton = {
            // El botón de postular aparece si se cumple la validación
            if (allAnswered) {
                Button(
                    onClick = onFinish,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "Finalizar y Postular", 
                        fontWeight = FontWeight.Bold,
                        color = if (isSystemInDarkTheme()) Color.White else Color.Black
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = textColor)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun LogoutConfirmationDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "Cerrar Sesión",
                    fontWeight = FontWeight.Bold,
                    color = if (isSystemInDarkTheme()) Color.White else Color.Black
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    "Cancelar",
                    color = if (isSystemInDarkTheme()) Color.White else Color.Black
                )
            }
        },
        title = {
            Text(
                text = "Cerrar Sesión",
                fontWeight = FontWeight.Bold,
                color = if (isSystemInDarkTheme()) Color.White else Color.Black
            )
        },
        text = {
            Text(
                text = "¿Estás seguro de que deseas cerrar sesión?",
                color = if (isSystemInDarkTheme()) Color.White else Color.Black
            )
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
        // Información del Estudiante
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
                    text = "<Nombre estudiante>",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "<Título técnico>",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }

        // Botones de Acción (Ajustes, Notificaciones y Cerrar Sesión)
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
        IconButton(onClick = { /* Go Back */ }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Amarriloo)
        }

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Search..") },
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
                .background(Color.White, RoundedCornerShape(8.dp)),
            trailingIcon = {
                Icon(Icons.Default.MoreVert, contentDescription = null)
            },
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
fun OfferCard(offer: InternshipOffer, onPostularClick: () -> Unit) {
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
                    // Imagen de la empresa
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_background), // Placeholder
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
                            text = offer.companyName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = offer.description,
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                            color = Color.DarkGray
                        )
                    }
                }

                // Icono de Timer (Naranja)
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

        // Botones debajo de la card
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ButtonClass(
                onClick = { /* Info */ },
                Texto = "Más información"
            )

            ButtonClass2(
                onClick = onPostularClick,
                Texto = "Postular"
            )
        }
    }
}

@Composable
fun FilterOverlay(onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onDismiss() }
            .background(Color.Black.copy(alpha = 0.3f)),
        contentAlignment = Alignment.TopEnd
    ) {
        Card(
            modifier = Modifier
                .padding(top = 120.dp, end = 16.dp)
                .width(300.dp)
                .clickable(enabled = false) { },
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, Color.Black),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Filtro", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(16.dp))

                val categories = listOf(
                    "Gastronomía", "Programación", "Electricidad", "Construcción",
                    "Forestal", "Electrónica", "Telecomunicaciones", "Minería",
                    "Química industrial", "Gráfica", "Contabilidad", "Enfermería"
                )

                // Simulación de Checkboxes en dos columnas
                Column {
                    categories.chunked(2).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            rowItems.forEach { item ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = false, onCheckedChange = {})
                                    Text(item, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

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
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                color = if (isSystemInDarkTheme()) Color.White else Color.Black
            )
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp)
    )
}
