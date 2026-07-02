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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.desarrolloappmobili.R
import com.example.desarrolloappmobili.models.OfertaPractica
import com.example.desarrolloappmobili.ui.theme.*
import com.example.desarrolloappmobili.ui.viewmodel.PracticaViewModel

@Composable
fun StudentHomePage(
    onLogout: () -> Unit,
    onSettingsClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    viewModel: PracticaViewModel = viewModel()
) {
    var showFilter by remember { mutableStateOf(false) }
    var showQuestionsDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedOffer by remember { mutableStateOf<OfertaPractica?>(null) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var selectedOfferForInfo by remember { mutableStateOf<OfertaPractica?>(null) }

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
                    onFilterClick = { showFilter = !showFilter }
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (offers.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Amarriloo)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val filteredOffers = offers.filter { it.titulo.contains(searchQuery, ignoreCase = true) }

                        items(filteredOffers) { offer ->
                            OfferCard(
                                offer = offer,
                                onPostularClick = {
                                    selectedOffer = offer
                                    showQuestionsDialog = true
                                },
                                onInfoClick = { // <-- Agregas esto
                                    selectedOfferForInfo = offer
                                    showInfoDialog = true
                                }
                            )
                        }
                    }
                }
            }

            if (showFilter) {
                FilterOverlay(onDismiss = { showFilter = false })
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
    val answers = remember { mutableStateMapOf<Int, String>() }
    val questions = offer.preguntas_postulacion
    val allAnswered = questions.isEmpty() ||
            questions.indices.all { answers[it]?.isNotBlank() == true }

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
            }
        },
        confirmButton = {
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
            placeholder = { Text("Buscar..") },
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
                .background(Color.White, RoundedCornerShape(8.dp)),
            trailingIcon = {
                Icon(Icons.Default.Search, contentDescription = null)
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
