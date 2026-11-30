package com.example.capturadigitalmvildeprospectos.ui.prospectos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.capturadigitalmvildeprospectos.data.local.ProspectoEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaProspectosScreen(
    prospectos: List<ProspectoEntity>,
    onVolver: () -> Unit,
    onSincronizar: () -> Unit,
    viewModel: ListaProspectosViewModel = hiltViewModel()
) {
    val cargando by viewModel.cargando.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var prospectoAEditar by remember { mutableStateOf<ProspectoEntity?>(null) }
    var prospectoAEliminar by remember { mutableStateOf<ProspectoEntity?>(null) }

    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.limpiarMensaje()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Prospectos Registrados") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onSincronizar,
                        enabled = !cargando
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sincronizar con la nube"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (cargando) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            if (prospectos.isEmpty() && !cargando) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay prospectos registrados",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(prospectos, key = { it.id }) { prospecto ->
                        ProspectoCard(
                            prospecto = prospecto,
                            onEditar = { prospectoAEditar = prospecto },
                            onEliminar = { prospectoAEliminar = prospecto }
                        )
                    }
                }
            }
        }
    }

    // Diálogo para editar prospecto
    prospectoAEditar?.let { seleccionado ->
        DialogoEditarProspecto(
            prospecto = seleccionado,
            onDismiss = { prospectoAEditar = null },
            onConfirmar = { actualizado ->
                viewModel.editarProspecto(actualizado)
                prospectoAEditar = null
            }
        )
    }

    // Diálogo de confirmación antes de eliminar
    prospectoAEliminar?.let { seleccionado ->
        AlertDialog(
            onDismissRequest = { prospectoAEliminar = null },
            title = { Text("Eliminar prospecto") },
            text = {
                Text("¿Seguro que deseas eliminar a ${seleccionado.nombre}? Esta acción también lo borrará de la nube.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarProspecto(seleccionado)
                        prospectoAEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { prospectoAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun ProspectoCard(
    prospecto: ProspectoEntity,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    val fechaLegible = remember(prospecto.fechaCaptura) {
        java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
            .format(java.util.Date(prospecto.fechaCaptura))
    }
    Text(
        text = "Capturado: $fechaLegible",
        style = MaterialTheme.typography.bodySmall
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = prospecto.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                AssistChip(
                    onClick = {},
                    label = {
                        Text(if (prospecto.sincronizado) "En nube" else "Pendiente")
                    }
                )
            }

            Text(text = "Correo: ${prospecto.email}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Teléfono: ${prospecto.telefono}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Curso: ${prospecto.cursoInteres} (${prospecto.modalidad})", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Nivel: ${prospecto.nivelEducativo} · Canal: ${prospecto.canalContacto}", style = MaterialTheme.typography.bodySmall)

            if (prospecto.observaciones.isNotBlank()) {
                Text(
                    text = "Obs: ${prospecto.observaciones}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onEditar) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar prospecto"
                    )
                }
                IconButton(onClick = onEliminar) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar prospecto",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogoEditarProspecto(
    prospecto: ProspectoEntity,
    onDismiss: () -> Unit,
    onConfirmar: (ProspectoEntity) -> Unit
) {
    var nombre by remember { mutableStateOf(prospecto.nombre) }
    var email by remember { mutableStateOf(prospecto.email) }
    var telefono by remember { mutableStateOf(prospecto.telefono) }
    var nivelEducativo by remember { mutableStateOf(prospecto.nivelEducativo) }
    var cursoInteres by remember { mutableStateOf(prospecto.cursoInteres) }
    var modalidad by remember { mutableStateOf(prospecto.modalidad) }
    var canalContacto by remember { mutableStateOf(prospecto.canalContacto) }
    var observaciones by remember { mutableStateOf(prospecto.observaciones) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Prospecto") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") }, singleLine = true)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Correo") }, singleLine = true)
                OutlinedTextField(value = telefono, onValueChange = { telefono = it }, label = { Text("Teléfono") }, singleLine = true)
                OutlinedTextField(value = nivelEducativo, onValueChange = { nivelEducativo = it }, label = { Text("Nivel educativo") }, singleLine = true)
                OutlinedTextField(value = cursoInteres, onValueChange = { cursoInteres = it }, label = { Text("Curso de interés") }, singleLine = true)
                OutlinedTextField(value = modalidad, onValueChange = { modalidad = it }, label = { Text("Modalidad") }, singleLine = true)
                OutlinedTextField(value = canalContacto, onValueChange = { canalContacto = it }, label = { Text("Canal de contacto") }, singleLine = true)
                OutlinedTextField(value = observaciones, onValueChange = { observaciones = it }, label = { Text("Observaciones") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmar(
                        prospecto.copy(
                            nombre = nombre.trim(),
                            email = email.trim(),
                            telefono = telefono.trim(),
                            nivelEducativo = nivelEducativo.trim(),
                            cursoInteres = cursoInteres.trim(),
                            modalidad = modalidad.trim(),
                            canalContacto = canalContacto.trim(),
                            observaciones = observaciones.trim()
                        )
                    )
                },
                enabled = nombre.isNotBlank() && email.isNotBlank()
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}