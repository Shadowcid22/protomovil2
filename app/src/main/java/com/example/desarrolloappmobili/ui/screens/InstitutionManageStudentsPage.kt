package com.example.desarrolloappmobili.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.desarrolloappmobili.data.InstitutionSession
import com.example.desarrolloappmobili.models.Estudiante
import com.example.desarrolloappmobili.models.RetrofitClient
import com.example.desarrolloappmobili.ui.theme.Amarriloo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun InstitutionManageStudentsPage(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val students = remember { mutableStateListOf<Estudiante>() }
    var isLoading by remember { mutableStateOf(true) }
    var showAddDialog by remember { mutableStateOf(false) }
    var studentToEdit by remember { mutableStateOf<Estudiante?>(null) }
    var studentToDelete by remember { mutableStateOf<Estudiante?>(null) }
    var mensajeErrorGlobal by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    val refreshStudents = suspend {
        val idInst = InstitutionSession.idInstitucion
        if (idInst != null) {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.getEstudiantesPorInstitucion(idInst)
                }
                if (response.isSuccessful) {
                    students.clear()
                    students.addAll(response.body() ?: emptyList())
                }
            } catch (e: Exception) {
                mensajeErrorGlobal = "Error al conectar con el servidor"
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshStudents()
    }

    BackgroundWrapper {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 40.dp, start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar", tint = Amarriloo, modifier = Modifier.size(32.dp))
            }
            Text("Gestión de Alumnos", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            IconButton(onClick = { 
                mensajeErrorGlobal = ""
                showAddDialog = true 
            }) {
                Icon(Icons.Default.Add, "Agregar", tint = Amarriloo, modifier = Modifier.size(32.dp))
            }
        }

        if (mensajeErrorGlobal.isNotEmpty()) {
            Text(
                text = mensajeErrorGlobal,
                color = Color.Red,
                modifier = Modifier.padding(8.dp).fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Amarriloo)
            }
        } else if (students.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No hay alumnos registrados\nen tu institución.",
                    color = Color.LightGray,
                    textAlign = TextAlign.Center,
                    fontSize = 18.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(students) { student ->
                    StudentCard(
                        student = student,
                        onEdit = { studentToEdit = student },
                        onDelete = { studentToDelete = student }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        StudentFormDialog(
            isSaving = isSaving,
            onDismiss = { showAddDialog = false },
            onSave = { newStudent ->
                isSaving = true
                scope.launch(Dispatchers.IO) {
                    val idInst = InstitutionSession.idInstitucion
                    val studentWithInst = newStudent.copy(
                        id_institucion = idInst,
                        origen_registro = "Institucion"
                    )
                    val response = RetrofitClient.apiService.registrarEstudiante(studentWithInst)
                    withContext(Dispatchers.Main) {
                        if (response.isSuccessful) {
                            refreshStudents()
                            showAddDialog = false
                            mensajeErrorGlobal = "" // Limpiar errores previos
                        } else {
                            // Intentar leer el mensaje de error real del JSON del servidor
                            val errorMsg = response.errorBody()?.string() ?: "Error desconocido"
                            if (errorMsg.contains("11000") || errorMsg.contains("duplicate")) {
                                mensajeErrorGlobal = "Error: El RUT o Correo ya existen."
                            } else {
                                mensajeErrorGlobal = "Error al guardar: ${response.code()}"
                            }
                        }
                        isSaving = false
                    }
                }
            }
        )
    }

    if (studentToEdit != null) {
        StudentFormDialog(
            student = studentToEdit,
            isSaving = isSaving,
            onDismiss = { studentToEdit = null },
            onSave = { updatedStudent ->
                isSaving = true
                scope.launch(Dispatchers.IO) {
                    updatedStudent.id_estudiante?.let { id ->
                        val response = RetrofitClient.apiService.updateEstudiante(id, updatedStudent)
                        withContext(Dispatchers.Main) {
                            if (response.isSuccessful) {
                                refreshStudents()
                                studentToEdit = null
                            } else {
                                mensajeErrorGlobal = "Error al actualizar alumno"
                            }
                            isSaving = false
                        }
                    }
                }
            }
        )
    }

    if (studentToDelete != null) {
        AlertDialog(
            onDismissRequest = { studentToDelete = null },
            title = { Text("Confirmar eliminación", color = Color.White) },
            text = { Text("¿Estás seguro de que deseas eliminar a ${studentToDelete?.nombre} ${studentToDelete?.apellido}?", color = Color.White) },
            confirmButton = {
                Button(
                    onClick = {
                        val student = studentToDelete
                        studentToDelete = null
                        scope.launch(Dispatchers.IO) {
                            student?.id_estudiante?.let { id ->
                                val response = RetrofitClient.apiService.deleteEstudiante(id)
                                if (response.isSuccessful) refreshStudents()
                                else withContext(Dispatchers.Main) { mensajeErrorGlobal = "No se pudo eliminar el alumno" }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Eliminar", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { studentToDelete = null }) {
                    Text("Cancelar", color = Color.White)
                }
            },
            containerColor = Color(0xFF1C1C1E)
        )
    }
}

@Composable
fun StudentCard(student: Estudiante, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${student.nombre} ${student.apellido}", color = Color.White, fontWeight = FontWeight.Bold)
                Text(student.especialidad, color = Color.Gray, fontSize = 12.sp)
                Text("RUT: ${student.rut}", color = Color.Gray, fontSize = 12.sp)
                Text("Email: ${student.correo}", color = Color.Gray, fontSize = 12.sp)
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Editar", tint = Amarriloo) }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Borrar", tint = Color.Red) }
        }
    }
}

@Composable
fun StudentFormDialog(student: Estudiante? = null, isSaving: Boolean, onDismiss: () -> Unit, onSave: (Estudiante) -> Unit) {
    var nombre by remember { mutableStateOf(student?.nombre ?: "") }
    var apellido by remember { mutableStateOf(student?.apellido ?: "") }
    var rut by remember { mutableStateOf(student?.rut ?: "") }
    var correo by remember { mutableStateOf(student?.correo ?: "") }
    var especialidad by remember { mutableStateOf(student?.especialidad ?: "") }
    var telefono by remember { mutableStateOf(student?.telefono ?: "") }
    var contrasena by remember { mutableStateOf(student?.contrasena ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (student == null) "Nuevo Alumno" else "Editar Alumno", color = Color.White) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") })
                OutlinedTextField(value = apellido, onValueChange = { apellido = it }, label = { Text("Apellido") })
                OutlinedTextField(value = rut, onValueChange = { rut = it }, label = { Text("RUT") })
                OutlinedTextField(value = correo, onValueChange = { correo = it }, label = { Text("Correo") })
                
                DropdownEspecialidades(
                    seleccionada = especialidad,
                    onSeleccion = { especialidad = it }
                )

                OutlinedTextField(value = telefono, onValueChange = { telefono = it }, label = { Text("Teléfono") })
                if (student == null) {
                    OutlinedTextField(value = contrasena, onValueChange = { contrasena = it }, label = { Text("Contraseña") })
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving,
                onClick = {
                onSave(
                    Estudiante(
                        id_estudiante = student?.id_estudiante,
                        nombre = nombre,
                        apellido = apellido,
                        rut = rut,
                        correo = correo,
                        especialidad = especialidad,
                        telefono = telefono,
                        contrasena = if (student == null) contrasena else student.contrasena,
                        id_institucion = student?.id_institucion,
                        origen_registro = student?.origen_registro ?: "Institucion"
                    )
                )
            }) { 
                if (isSaving) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                else Text("Guardar") 
            }
        },
        dismissButton = { 
            TextButton(onClick = onDismiss, enabled = !isSaving) { Text("Cancelar") } 
        },
        containerColor = Color(0xFF1C1C1E)
    )
}
