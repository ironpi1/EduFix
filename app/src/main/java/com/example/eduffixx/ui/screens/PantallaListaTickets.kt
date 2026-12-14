package com.example.eduffixx.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowDropDown
import com.example.eduffixx.data.model.RolUsuario
import coil.compose.AsyncImage
import com.example.eduffixx.data.model.Ticket

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaListaTickets(
    tickets: List<Ticket>,
    cargando: Boolean = false,
    hayConexion: Boolean = true,
    temperaturaSanBernardo: Double? = null,
    rol: String,
    onCambiarEstado: (id: Int, nuevoEstado: String) -> Unit = { _, _ -> },
    onBorrarTicket: (id: Int) -> Unit = {},
    onNuevoReporte: () -> Unit = {},
    onIrAEditarPerfil: () -> Unit = {},
    onIrAGestionUsuarios: () -> Unit = {},
    onCerrarSesion: () -> Unit = {}
) {
    val rolUsuario = RolUsuario.desdeString(rol)
    var menuExpandido by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Escuela Básica Escritora Marcela Paz - Reportes") },
                actions = {
                    Box {
                        IconButton(onClick = { menuExpandido = true }) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Menú de usuario"
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpandido,
                            onDismissRequest = { menuExpandido = false }
                        ) {
                            if (rolUsuario.puedeGestionarUsuarios()) {
                                DropdownMenuItem(
                                    text = { Text("Usuarios") },
                                    onClick = {
                                        menuExpandido = false
                                        onIrAGestionUsuarios()
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Perfil") },
                                onClick = {
                                    menuExpandido = false
                                    onIrAEditarPerfil()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Cerrar Sesión") },
                                onClick = {
                                    menuExpandido = false
                                    onCerrarSesion()
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            if (rolUsuario.puedeCrearTicket()) {
                ExtendedFloatingActionButton(
                    onClick = onNuevoReporte,
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Text("+ Nuevo Reporte")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            AnimatedVisibility(
                visible = !hayConexion,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Sin conexión a Internet: Los cambios se guardarán localmente y se sincronizarán al reconectar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxSize()
            ) {
                // Tarjeta de Clima (API externa Open-Meteo)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "San Bernardo, Chile",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = if (temperaturaSanBernardo != null)
                                    "Temperatura actual: $temperaturaSanBernardo °C"
                                else if (!hayConexion)
                                    "Clima no disponible (sin conexión)"
                                else
                                    "Cargando información del clima...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (rolUsuario.puedeVerResumen()) {
                    val pendientes = tickets.count { it.estado == "Pendiente" }
                    val enProceso = tickets.count { it.estado == "En proceso" }
                    val resueltos = tickets.count { it.estado == "Resuelto" }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Resumen de reportes",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            AnimatedContent(targetState = Triple(pendientes, enProceso, resueltos), label = "resumen") { (p, e, r) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            "Pendientes",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            "$p",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color(0xFFEF5350) // Rojo brillante
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            "En proceso",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            "$e",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color(0xFFFFEE58) // Amarillo brillante
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            "Resueltos",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            "$r",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color(0xFF66BB6A) // Verde brillante
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (cargando && tickets.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (tickets.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Sin reportes por ahora",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (rolUsuario.puedeCrearTicket())
                                        "Presiona “+ Nuevo Reporte” para registrar la primera incidencia de la escuela."
                                    else
                                        "Cuando existan incidencias registradas, aparecerán en esta lista.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 88.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(tickets, key = { it.id }) { ticket ->
                            CardTicket(
                                ticket = ticket,
                                puedeCambiarEstado = rolUsuario.puedeCambiarEstado(),
                                puedeEliminarTicket = rolUsuario.puedeEliminarTicket(),
                                onCambiarEstado = { nuevoEstado ->
                                    onCambiarEstado(ticket.id, nuevoEstado)
                                },
                                onBorrarTicket = {
                                    onBorrarTicket(ticket.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CardTicket(
    ticket: Ticket,
    puedeCambiarEstado: Boolean,
    puedeEliminarTicket: Boolean,
    onCambiarEstado: (nuevoEstado: String) -> Unit,
    onBorrarTicket: () -> Unit
) {
    var expandido by remember(ticket.id) { mutableStateOf(true) }
    val colorEstado by animateColorAsState(
        targetValue = when (ticket.estado) {
            "Resuelto" -> Color(0xFF66BB6A) // Verde brillante
            "En proceso" -> Color(0xFFFFEE58) // Amarillo brillante
            else -> Color(0xFFEF5350) // Rojo brillante
        },
        animationSpec = tween(durationMillis = 600),
        label = "ColorEstadoTicket"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expandido = !expandido }
            .animateContentSize(animationSpec = tween(400)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = ticket.titulo,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = ticket.estado,
                    style = MaterialTheme.typography.labelMedium,
                    color = colorEstado
                )
            }

            Text(
                text = "Ubicación: ${ticket.ubicacion}",
                style = MaterialTheme.typography.bodyMedium
            )

            AnimatedVisibility(
                visible = expandido,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = ticket.descripcion,
                        style = MaterialTheme.typography.bodySmall
                    )

                    if (!ticket.imagenUri.isNullOrBlank()) {
                        AsyncImage(
                            model = ticket.imagenUri,
                            contentDescription = "Evidencia del problema: ${ticket.titulo}",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }

                    if (puedeCambiarEstado || puedeEliminarTicket) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (puedeEliminarTicket) {
                                OutlinedButton(
                                    onClick = onBorrarTicket,
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = Color(0xFFEF5350)
                                    )
                                ) {
                                    Text("Borrar")
                                }
                            } else {
                                Spacer(modifier = Modifier.width(1.dp))
                            }

                            if (puedeCambiarEstado) {
                                var menuExpandido by remember(ticket.id) { mutableStateOf(false) }
                                Box {
                                    FilledTonalButton(
                                        onClick = { menuExpandido = true },
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = colorEstado.copy(alpha = 0.2f),
                                            contentColor = colorEstado
                                        )
                                    ) {
                                        Text("Estado: ${ticket.estado}")
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = "Cambiar estado"
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = menuExpandido,
                                        onDismissRequest = { menuExpandido = false }
                                    ) {
                                        if (ticket.estado != "Pendiente") {
                                            DropdownMenuItem(
                                                text = { Text("Pendiente", color = Color(0xFFEF5350)) },
                                                onClick = {
                                                    menuExpandido = false
                                                    onCambiarEstado("Pendiente")
                                                }
                                            )
                                        }
                                        if (ticket.estado != "En proceso") {
                                            DropdownMenuItem(
                                                text = { Text("En proceso", color = Color(0xFFFFEE58)) },
                                                onClick = {
                                                    menuExpandido = false
                                                    onCambiarEstado("En proceso")
                                                }
                                            )
                                        }
                                        if (ticket.estado != "Resuelto") {
                                            DropdownMenuItem(
                                                text = { Text("Resuelto", color = Color(0xFF66BB6A)) },
                                                onClick = {
                                                    menuExpandido = false
                                                    onCambiarEstado("Resuelto")
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
