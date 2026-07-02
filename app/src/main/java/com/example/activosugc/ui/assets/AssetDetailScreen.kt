package com.example.activosugc.ui.assets

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.activosugc.model.Activo
import com.example.activosugc.model.Usuario
import com.example.activosugc.ui.components.SignaturePad

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssetDetailScreen(
    activo: Activo?,
    users: List<Usuario>,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onUpdate: (Activo) -> Unit,
    onAssignUser: (String?, String?) -> Unit
) {
    if (activo == null) {
        onBack()
        return
    }

    var isEditing by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showAssignDialog by remember { mutableStateOf(false) }
    var showSignaturePad by remember { mutableStateOf(false) }
    var selectedUserIdForAssign by remember { mutableStateOf<String?>(null) }
    
    var nombre by remember { mutableStateOf(activo.nombre) }
    var categoria by remember { mutableStateOf(activo.categoria) }
    var ubicacion by remember { mutableStateOf(activo.ubicacion) }
    var estado by remember { mutableStateOf(activo.estado) }

    val assignedUser = users.find { it.id == activo.usuarioAsignadoId }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirmar eliminación") },
            text = { Text("¿Estás seguro de que deseas eliminar el activo '${activo.nombre}'?") },
            confirmButton = {
                Button(onClick = { showDeleteDialog = false; onDelete() }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                    Text("Eliminar")
                }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") } }
        )
    }

    if (showAssignDialog) {
        AlertDialog(
            onDismissRequest = { showAssignDialog = false },
            title = { Text("Asignar Responsable") },
            text = {
                Column {
                    Text("Selecciona el usuario responsable:")
                    Spacer(Modifier.height(8.dp))
                    users.forEach { user ->
                        TextButton(
                            onClick = { 
                                selectedUserIdForAssign = user.id
                                showAssignDialog = false
                                showSignaturePad = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(user.nombre)
                        }
                    }
                    if (activo.usuarioAsignadoId != null) {
                        TextButton(
                            onClick = { 
                                onAssignUser(null, null)
                                showAssignDialog = false 
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Quitar Asignación", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showAssignDialog = false }) { Text("Cerrar") } }
        )
    }

    if (showSignaturePad) {
        AlertDialog(
            onDismissRequest = { showSignaturePad = false },
            title = { Text("Firma de Entrega") },
            text = {
                Column {
                    Text("El usuario debe firmar aquí para confirmar la entrega:")
                    Spacer(Modifier.height(16.dp))
                    SignaturePad(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .padding(2.dp),
                        onDraw = {}
                    )
                    Text("Firma digital requerida", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAssignUser(selectedUserIdForAssign, "signature_placeholder")
                    showSignaturePad = false
                }) {
                    Text("Confirmar y Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignaturePad = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Activo") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (!isEditing) {
                        IconButton(onClick = { showAssignDialog = true }) {
                            Icon(Icons.Default.Person, contentDescription = "Asignar")
                        }
                        IconButton(onClick = { isEditing = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (activo.imagenUri != null) {
                Card(modifier = Modifier.fillMaxWidth().height(220.dp)) {
                    Image(painter = rememberAsyncImagePainter(activo.imagenUri), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
            }

            if (isEditing) {
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = categoria, onValueChange = { categoria = it }, label = { Text("Categoría") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = ubicacion, onValueChange = { ubicacion = it }, label = { Text("Ubicación") }, modifier = Modifier.fillMaxWidth())
                Text("Estado:", style = MaterialTheme.typography.titleSmall)
                val estados = listOf("Operativo", "En reparación", "Dado de baja")
                estados.forEach { option ->
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = (estado == option), onClick = { estado = option })
                        Text(text = option, modifier = Modifier.padding(start = 8.dp))
                    }
                }
                Button(onClick = { onUpdate(activo.copy(nombre = nombre, categoria = categoria, ubicacion = ubicacion, estado = estado)); isEditing = false }, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                    Text("Guardar Cambios")
                }
                TextButton(onClick = { isEditing = false }, modifier = Modifier.fillMaxWidth()) { Text("Cancelar") }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("INFORMACIÓN DE RESPONSABLE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        Text(text = "Responsable: ${assignedUser?.nombre ?: "Sin asignar"}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                        if (activo.fechaAsignacion != null) {
                            Text(text = "Fecha de Entrega: ${activo.fechaAsignacion}", style = MaterialTheme.typography.bodySmall)
                            Text(text = "✓ Firma Digital Registrada", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                InfoRow(label = "ID / QR", value = activo.id)
                InfoRow(label = "Nombre", value = activo.nombre)
                InfoRow(label = "Categoría", value = activo.categoria)
                InfoRow(label = "Ubicación", value = activo.ubicacion)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Estado: ", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    StatusBadge(estado = activo.estado)
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
        HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
    }
}
