package com.example.desarrolloappmobili.ui.screens

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.app.NotificationCompat
import com.example.desarrolloappmobili.R
import com.example.desarrolloappmobili.ui.theme.*
import java.text.Normalizer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.desarrolloappmobili.models.OfertaPractica
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun BackgroundWrapper(content: @Composable ColumnScope.() -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Negro_Hater, Cielito)
                )
            ),
    ) {
        content()
    }
}

@Composable
fun AppLogo(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.logo2),
        contentDescription = "App Logo",
        modifier = modifier
            .size(200.dp)
            .clip(CircleShape)
    )
}

@Composable
fun ButtonClass(modifier: Modifier = Modifier, Texto: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(60.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AzulLogo,
            contentColor = Amarriloo,
            disabledContainerColor = Color.Gray.copy(alpha = 0.6f),
            disabledContentColor = Color.White.copy(alpha = 0.5f)
        ),
        border = BorderStroke(1.5.dp, if (enabled) Amarriloo else Color.Transparent),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
    ) {
        Text(
            text = Texto,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ButtonClass2(modifier: Modifier = Modifier, Texto: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Amarriloo,
            contentColor = AzulProfundo
        ),
        border = BorderStroke(1.5.dp, AzulLogo),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
    ) {
        Text(
            text = Texto,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SettingsButton(icon: ImageVector, text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color.Black),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = text,
                fontSize = 20.sp,
                color = Color.Black,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

@Composable
fun StyledAlertDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    dismissText: String? = null,
    onDismiss: (() -> Unit)? = null
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4A82F0), // Azul vibrante del diseño
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(confirmText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        dismissButton = if (dismissText != null && onDismiss != null) {
            {
                TextButton(onClick = onDismiss) {
                    Text(dismissText, color = Color.White.copy(alpha = 0.7f), fontWeight = FontWeight.Medium)
                }
            }
        } else null,
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 22.sp
            )
        },
        text = {
            Text(
                text = message,
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 16.sp
            )
        },
        containerColor = Color(0xFF1C1C1E), // Fondo oscuro profundo
        shape = RoundedCornerShape(28.dp),
        tonalElevation = 8.dp
    )
}

@Composable
fun InformationDialog(title: String, message: String, onDismiss: () -> Unit) {
    StyledAlertDialog(
        title = title,
        message = message,
        confirmText = "Entendido",
        onConfirm = onDismiss,
        onDismissRequest = onDismiss
    )
}

@Composable
fun LogoutConfirmationDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    StyledAlertDialog(
        title = "Cerrar Sesión",
        message = "¿Estás seguro de que deseas cerrar sesión?",
        confirmText = "Cerrar Sesión",
        onConfirm = onConfirm,
        dismissText = "Cancelar",
        onDismiss = onDismiss,
        onDismissRequest = onDismiss
    )
}

@Composable
fun EmptyNotificationsView(message: String = "Actualmente no hay notificaciones.") {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Notifications,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.4f),
            modifier = Modifier.size(100.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            fontSize = 18.sp,
            color = Color.LightGray,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Te avisaremos cuando haya actualizaciones relevantes.",
            fontSize = 14.sp,
            color = Color.LightGray.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
    }
}

fun showTestNotification(context: Context) {
    val channelId = "notificaciones_app"
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            channelId,
            "Notificaciones de la App",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Canal para notificaciones generales de la aplicación"
        }
        notificationManager.createNotificationChannel(channel)
    }

    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("¡Notificaciones activadas!")
        .setContentText("Ahora recibirás actualizaciones importantes directamente aquí.")
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)
        .build()

    notificationManager.notify(1, notification)
}

@Composable
fun NotificationCard(
    containerColor: Color,
    icon: @Composable () -> Unit,
    title: String,
    text: String,
    currentStage: Int? = null,
    stages: List<String>? = null,
    isAccepted: Boolean? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, Color.Black),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(50.dp), contentAlignment = Alignment.Center) {
                    icon()
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = text,
                        fontSize = 13.sp,
                        color = Color.Black.copy(alpha = 0.8f),
                        lineHeight = 16.sp
                    )
                }
            }

            if (currentStage != null && stages != null) {
                Spacer(modifier = Modifier.height(16.dp))
                
                if (currentStage == stages.size - 1 && isAccepted != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isAccepted) Color(0xFF2E7D32) else Color(0xFFC62828))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isAccepted) "¡HAS QUEDADO!" else "NO HAS QUEDADO",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                
                HorizontalProgressBar(currentStage, stages, isAccepted)
            }
        }
    }
}

@Composable
fun HorizontalProgressBar(currentStageIndex: Int, stages: List<String>, isAccepted: Boolean? = null) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            stages.forEachIndexed { index, stage ->
                val isLast = index == stages.size - 1
                val circleColor = when {
                    index < currentStageIndex -> Color(0xFF2E7D32)
                    index == currentStageIndex -> {
                        if (isLast) {
                            if (isAccepted == true) Color(0xFF2E7D32) else if (isAccepted == false) Color(0xFFC62828) else Color(0xFF2E7D32)
                        } else {
                            Color(0xFF2E7D32)
                        }
                    }
                    else -> Color.White
                }

                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(circleColor)
                        .border(1.dp, Color.Black, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (index < currentStageIndex) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    } else if (index == currentStageIndex) {
                        if (isLast && isAccepted == false) {
                            Text("X", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color.White, CircleShape)
                            )
                        }
                    }
                }

                if (index < stages.size - 1) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(if (index < currentStageIndex) Color(0xFF2E7D32) else Color.Gray.copy(alpha = 0.5f))
                    )
                }
            }
        }
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            stages.forEachIndexed { index, stage ->
                Text(
                    text = stage,
                    fontSize = 9.sp,
                    fontWeight = if (index == currentStageIndex) FontWeight.Bold else FontWeight.Normal,
                    color = if (index <= currentStageIndex) Color.Black else Color.Gray,
                    modifier = Modifier.width(50.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun Textos(modifier: Modifier, Texto: String) {
    Text(Texto, fontWeight = FontWeight.Bold, color = Amarriloo)
}

@Composable
fun LocationSelectorField(label: String, value: String, isLoading: Boolean, isEnabled: Boolean, onClick: () -> Unit) {
    Column(modifier = Modifier.padding(top = 16.dp)) {
        Text(text = label, color = Amarriloo, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Box(modifier = Modifier.fillMaxWidth().clickable(enabled = isEnabled && !isLoading) { onClick() }) {
            OutlinedTextField(
                value = value,
                onValueChange = {},
                readOnly = true,
                enabled = false,
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                trailingIcon = {
                    if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = Amarriloo)
                    else Icon(Icons.Default.ArrowDropDown, null, tint = if (isEnabled) Amarriloo else Color.Gray, modifier = Modifier.size(32.dp))
                },
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = Color.White, 
                    disabledBorderColor = if (isEnabled) Amarriloo else Color.Gray, 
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
fun PublishInputFieldDesign(label: String, value: String, placeholder: String = "", keyboardType: KeyboardType = KeyboardType.Text, onValueChange: (String) -> Unit) {
    Column(modifier = Modifier.padding(top = 16.dp)) {
        Text(text = label, color = Amarriloo, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
            placeholder = { if (placeholder.isNotEmpty()) Text(placeholder, color = Color.Gray) },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Amarriloo,
                unfocusedBorderColor = Color.Gray,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )
    }
}

@Composable
fun SuccessRegistrationDialog(onDismiss: () -> Unit) {
    StyledAlertDialog(
        title = "¡Registro Exitoso!",
        message = "Tu cuenta ha sido creada correctamente. Ahora puedes iniciar sesión.",
        confirmText = "Entendido",
        onConfirm = onDismiss,
        onDismissRequest = onDismiss
    )
}

@Composable
fun SuccessActionDialog(title: String, message: String, onDismiss: () -> Unit) {
    StyledAlertDialog(
        title = title,
        message = message,
        confirmText = "Entendido",
        onConfirm = onDismiss,
        onDismissRequest = onDismiss
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownModalidad(
    opcionSeleccionada: String,
    onOpcionSeleccionada: (String) -> Unit
) {
    // Estas son las opciones EXACTAS que espera tu Node.js (en minúsculas)
    val opciones = listOf("presencial", "remota", "mixta")

    // Estado para saber si el menú está abierto o cerrado
    var expandido by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { expandido = !expandido }
    ) {
        // El campo de texto que el usuario ve
        OutlinedTextField(
            // Capitalizamos la primera letra solo para que se vea bonito en pantalla ("Presencial")
            value = opcionSeleccionada.replaceFirstChar { it.uppercase() },
            onValueChange = {},
            readOnly = true, // Bloqueamos el teclado para que no puedan escribir
            label = { Text("Modalidad de la Práctica", color = Amarriloo) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido)
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Amarriloo,
                unfocusedBorderColor = Color.Gray,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedLabelColor = Amarriloo,
                unfocusedLabelColor = Color.Gray
            ),
            modifier = Modifier
                .menuAnchor() // Necesario en Material 3 para anclar el menú al campo
                .fillMaxWidth()
        )

        // Las opciones que se despliegan
        ExposedDropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false },
            modifier = Modifier.background(Color.White)
        ) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion.replaceFirstChar { it.uppercase() }, color = Color.Black) },
                    onClick = {
                        // Cuando hacen clic, enviamos la palabra en minúscula a tu variable principal
                        onOpcionSeleccionada(opcion)
                        expandido = false // Cerramos el menú
                    }
                )
            }
        }
    }
}

val EspecialidadesTecnicas = listOf(
    "Administración mención Logística",
    "Administración mención Recursos Humanos",
    "Contabilidad",
    "Asistencia en Geología",
    "Explotación Minera",
    "Metalurgia Extractiva",
    "Montaje Industrial",
    "Mantenimiento Electromecánico",
    "Mecánica Automotriz",
    "Mecánica Industrial",
    "Mecánica de Mantención de Aeronaves",
    "Refrigeración y Climatización",
    "Construcción",
    "Edificación",
    "Instalaciones Sanitarias",
    "Obras Viales y de Infraestructura",
    "Electricidad",
    "Electrónica",
    "Telecomunicaciones",
    "Conectividad y Redes",
    "Programación",
    "Gráfica",
    "Dibujo Técnico",
    "Atención de Párvulos",
    "Atención de Enfermería",
    "Atención de Adultos Mayores",
    "Servicios de Hotelería",
    "Servicios de Turismo",
    "Gastronomía mención Cocina",
    "Gastronomía mención Pastelería",
    "Agropecuaria",
    "Acuicultura",
    "Operación Portuaria",
    "Pesquería",
    "Química Industrial",
    "Celulosa y Papel",
    "Mueblería y Terminaciones de Madera"
).sorted()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownEspecialidades(
    seleccionada: String,
    onSeleccion: (String) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { expandido = !expandido }
    ) {
        OutlinedTextField(
            value = seleccionada,
            onValueChange = {},
            readOnly = true,
            label = { Text("Especialidad", color = Amarriloo) },
            placeholder = { Text("Seleccione su especialidad", color = Color.Gray) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Amarriloo,
                unfocusedBorderColor = Color.Gray,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedLabelColor = Amarriloo,
                unfocusedLabelColor = Color.Gray
            ),
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false },
            modifier = Modifier.background(Color.White).heightIn(max = 300.dp)
        ) {
            EspecialidadesTecnicas.forEach { esp ->
                DropdownMenuItem(
                    text = { Text(esp, color = Color.Black) },
                    onClick = {
                        onSeleccion(esp)
                        expandido = false
                    }
                )
            }
        }
    }
}

@Composable
fun OfferPlaceholderCard(title: String, onClick: (() -> Unit)? = null) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .let { if (onClick != null) it.clickable { onClick() } else it },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(16.dp),
            color = Color.Black,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun OfertaInfoDialog(offer: OfertaPractica, onDismiss: () -> Unit) {
    val textColor = Color.White
    val labelColor = Color.Gray

    val formatoEntrada = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val formatoSalida = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    val fechaInicioDate = try { formatoEntrada.parse(offer.fecha_inicio) } catch (e: Exception) { null }
    val fechaFinDate = try { formatoEntrada.parse(offer.fecha_fin) } catch (e: Exception) { null }

    val fechaInicioFormateada = fechaInicioDate?.let { formatoSalida.format(it) } ?: offer.fecha_inicio
    val fechaFinFormateada = fechaFinDate?.let { formatoSalida.format(it) } ?: offer.fecha_fin

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4A82F0),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Cerrar", fontWeight = FontWeight.Bold)
            }
        },
        title = {
            Text(
                text = offer.titulo,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = Color.White
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(text = "📍 Ubicación", fontWeight = FontWeight.Bold, color = textColor, fontSize = 14.sp)
                Text(text = "${offer.comuna}, ${offer.region}", color = textColor, fontSize = 14.sp)

                HorizontalDivider(color = Color.Gray.copy(alpha = 0.5f), thickness = 0.5.dp)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(text = "📁 Área", fontSize = 12.sp, color = labelColor)
                        Text(text = offer.area, fontWeight = FontWeight.Medium, color = textColor, fontSize = 14.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "💻 Modalidad", fontSize = 12.sp, color = labelColor)
                        Text(text = offer.modalidad, fontWeight = FontWeight.Medium, color = textColor, fontSize = 14.sp)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(text = "⏳ Duración", fontSize = 12.sp, color = labelColor)
                        Text(text = "${offer.duracion_dias} días", fontWeight = FontWeight.Medium, color = textColor, fontSize = 14.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "👥 Cupos libres", fontSize = 12.sp, color = labelColor)
                        Text(text = "${offer.cupos_disponibles}", fontWeight = FontWeight.Medium, color = textColor, fontSize = 14.sp)
                    }
                }

                HorizontalDivider(color = Color.Gray.copy(alpha = 0.5f), thickness = 0.5.dp)

                Text(text = "🗓️ Período", fontWeight = FontWeight.Bold, color = textColor, fontSize = 14.sp)
                Text(text = "Desde el $fechaInicioFormateada hasta el $fechaFinFormateada", color = textColor, fontSize = 14.sp)

                HorizontalDivider(color = Color.Gray.copy(alpha = 0.5f), thickness = 0.5.dp)

                // Beneficios / Pago
                Text(text = "💰 Beneficios / Asignación", fontWeight = FontWeight.Bold, color = textColor, fontSize = 14.sp)
                Text(text = offer.pago_o_beneficios, color = textColor, fontSize = 14.sp)

                HorizontalDivider(color = Color.Gray.copy(alpha = 0.5f), thickness = 0.5.dp)

                Text(text = "📝 Descripción de la Práctica", fontWeight = FontWeight.Bold, color = textColor, fontSize = 14.sp)
                Text(text = offer.descripcion, color = textColor, fontSize = 14.sp, lineHeight = 18.sp)

                HorizontalDivider(color = Color.Gray.copy(alpha = 0.5f), thickness = 0.5.dp)

                Text(text = "⚠️ Requisitos del Postulante", fontWeight = FontWeight.Bold, color = textColor, fontSize = 14.sp)
                Text(text = offer.requisitos, color = textColor, fontSize = 14.sp, lineHeight = 18.sp)
            }
        },
        containerColor = Color(0xFF1C1C1E),
        shape = RoundedCornerShape(28.dp),
        tonalElevation = 8.dp
    )
}
