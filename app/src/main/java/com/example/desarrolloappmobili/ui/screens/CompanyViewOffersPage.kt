package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import com.example.desarrolloappmobili.models.OfertaPractica
import com.example.desarrolloappmobili.data.UserSession
import com.example.desarrolloappmobili.models.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun CompanyViewOffersPage(onBack: () -> Unit) {
    val activeOffers = remember { mutableStateListOf<OfertaPractica>() }
    val finishedOffers = remember { mutableStateListOf<OfertaPractica>() }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    var selectedOfferForInfo by remember { mutableStateOf<OfertaPractica?>(null) }
    var showInfoDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val idEmpresa = UserSession.id_empresa
        if (idEmpresa != null) {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.getPracticasPorEmpresa(idEmpresa)
                }
                if (response.isSuccessful) {
                    val offers = response.body() ?: emptyList()
                    activeOffers.clear()
                    finishedOffers.clear()
                    activeOffers.addAll(offers.filter { it.estado == "abierta" })
                    finishedOffers.addAll(offers.filter { it.estado != "abierta" })
                } else {
                    errorMessage = "Error al obtener las ofertas: ${response.code()}"
                }
            } catch (e: Exception) {
                errorMessage = "Error de conexión: ${e.message}"
            } finally {
                isLoading = false
            }
        } else {
            errorMessage = "No se ha iniciado sesión correctamente."
            isLoading = false
        }
    }

    BackgroundWrapper {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp, start = 16.dp, end = 16.dp),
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
            Text(
                text = "Mis ofertas publicadas",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Amarriloo,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.width(48.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Amarriloo)
                }
            } else if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = Color.Red,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            } else {
                // Sección Activas
                OfferSectionHeader(
                    title = "Activas",
                    count = activeOffers.size,
                    indicatorColor = Color(0xFF4CAF50)
                )

                if (activeOffers.isEmpty()) {
                    EmptySectionMessage("Actualmente no se encuentran\nofertas activas.")
                } else {
                    activeOffers.forEach { offer ->
                        OfferPlaceholderCard(offer.titulo, onClick = {
                            selectedOfferForInfo = offer
                            showInfoDialog = true
                        })
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))

                // Sección Finalizadas
                OfferSectionHeader(
                    title = "Finalizadas",
                    count = finishedOffers.size,
                    indicatorColor = Color(0xFFF44336)
                )

                if (finishedOffers.isEmpty()) {
                    EmptySectionMessage("Actualmente no se encuentran\nofertas finalizadas.")
                } else {
                    finishedOffers.forEach { offer ->
                        OfferPlaceholderCard(offer.titulo, onClick = {
                            selectedOfferForInfo = offer
                            showInfoDialog = true
                        })
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
        
        if (showInfoDialog && selectedOfferForInfo != null) {
            OfertaInfoDialog(
                offer = selectedOfferForInfo!!,
                onDismiss = { showInfoDialog = false }
            )
        }
    }
}

@Composable
fun OfferSectionHeader(title: String, count: Int, indicatorColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        Text(
            text = title,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Amarriloo
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(indicatorColor)
                .border(1.dp, Color.White, CircleShape)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = ": $count",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Amarriloo
        )
    }
}

@Composable
fun EmptySectionMessage(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            fontSize = 18.sp,
            color = Color.LightGray.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.Monospace
        )
    }
}
