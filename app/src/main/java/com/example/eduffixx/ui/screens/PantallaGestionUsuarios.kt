package com.example.eduffixx.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.eduffixx.data.model.Usuario

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaGestionUsuarios(
    usuarios: List<Usuario>,
    cargando: Boolean,
    hayConexion: Boolean,
    onCambiarRol: (rut: String, nuevoRol: String) -> Unit,
    onVolver: () -> Unit
) {
    val roles = listOf("SOLICITANTE", "MANTENIMIENTO", "SUPERVISOR", "ADMINISTRADOR")
    var rutEditando by remember { mutableStateOf<String?>(null) }
    var rolSeleccionado by remember { mutableStateOf("") }
    var rutConfirmar by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestión de usuarios") },
                navigationIcon = {
                    TextButton(onClick = onVolver) { Text("Volver") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            if (!hayConexion) {
                Text(
                    text = "Requiere conexión a Internet para gestionar usuarios.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (cargando && usuarios.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(usuarios, key = { it.rut }) { usuario ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(usuario.nombre, style = MaterialTheme.typography.titleMedium)
                                Text("RUT: ${usuario.rut}", style = MaterialTheme.typography.bodySmall)
                                Text("Rol actual: ${usuario.rol}", style = MaterialTheme.typography.bodySmall)

                                if (rutEditando == usuario.rut) {
                                    roles.forEach { rol ->
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            RadioButton(
                                                selected = rolSeleccionado == rol,
                                                onClick = { rolSeleccionado = rol },
                                                enabled = hayConexion
                                            )
                                            Text(rol)
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { rutConfirmar = usuario.rut },
                                            enabled = hayConexion && rolSeleccionado.isNotBlank()
                                        ) { Text("Guardar rol") }
                                        OutlinedButton(onClick = { rutEditando = null }) { Text("Cancelar") }
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = {
                                            rutEditando = usuario.rut
                                            rolSeleccionado = usuario.rol
                                        },
                                        enabled = hayConexion
                                    ) { Text("Cambiar rol") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val usuarioConfirmar = usuarios.find { it.rut == rutConfirmar }
    if (usuarioConfirmar != null) {
        AlertDialog(
            onDismissRequest = { rutConfirmar = null },
            title = { Text("Confirmar cambio de rol") },
            text = { Text("¿Cambiar rol de ${usuarioConfirmar.nombre} a $rolSeleccionado?") },
            confirmButton = {
                TextButton(onClick = {
                    onCambiarRol(usuarioConfirmar.rut, rolSeleccionado)
                    rutConfirmar = null
                    rutEditando = null
                }) { Text("Confirmar") }
            },
            dismissButton = {
                TextButton(onClick = { rutConfirmar = null }) { Text("Cancelar") }
            }
        )
    }
}
