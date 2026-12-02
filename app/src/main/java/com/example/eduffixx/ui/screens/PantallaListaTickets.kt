package com.example.eduffixx.ui.screens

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.eduffixx.data.model.Ticket
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaListaTickets(
    tickets: List<Ticket>,
    cargando: Boolean = false,
    nombreUsuario: String,
    rol: String,
    temperatura: String? = null,
    condicionClima: String? = null,
    onCambiarEstado: (id: Int, nuevoEstado: String) -> Unit = { _, _ -> },
    onBorrarTicket: (id: Int) -> Unit = {},
    onNuevoReporte: () -> Unit = {},
    onEditarPerfil: () -> Unit = {},
    onCerrarSesion: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Escuela Escritora Marcela Paz - Reportes") },
                actions = {
                    TextButton(onClick = onEditarPerfil) {
                        Text("Perfil")
                    }
                    TextButton(onClick = onCerrarSesion) {
                        Text("Salir")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            if (rol == "SOLICITANTE") {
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
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Usuario: $nombreUsuario ($rol)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary
                )

                OutlinedButton(
                    onClick = onEditarPerfil,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("Editar Perfil", style = MaterialTheme.typography.labelMedium)
                }
            }

            if (temperatura != null && condicionClima != null) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Clima en San Bernardo",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                text = condicionClima,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Text(
                            text = temperatura,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (cargando && tickets.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (tickets.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay reportes registrados.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(tickets, key = { it.id }) { ticket ->
                        CardTicket(
                            ticket = ticket,
                            esMantenimiento = rol == "MANTENIMIENTO",
                            cargando = cargando,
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

@Composable
fun CardTicket(
    ticket: Ticket,
    esMantenimiento: Boolean,
    cargando: Boolean = false,
    onCambiarEstado: (nuevoEstado: String) -> Unit,
    onBorrarTicket: () -> Unit
) {
    var expandido by remember { mutableStateOf(true) }

    val colorEstado by animateColorAsState(
        targetValue = if (ticket.estado == "Resuelto") Color(0xFF2E7D32) else Color(0xFFD32F2F),
        animationSpec = tween(durationMillis = 600),
        label = "ColorEstadoTicket"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expandido = !expandido }
            .animateContentSize(animationSpec = tween(400)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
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
                Surface(
                    color = colorEstado.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = ticket.estado,
                        style = MaterialTheme.typography.labelMedium,
                        color = colorEstado,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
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
                            contentDescription = "Foto del problema",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }

                    if (esMantenimiento) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = onBorrarTicket,
                                enabled = !cargando,
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Text("Borrar")
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Button(
                                onClick = {
                                    val nuevo = if (ticket.estado == "Resuelto") "Pendiente" else "Resuelto"
                                    onCambiarEstado(nuevo)
                                },
                                enabled = !cargando
                            ) {
                                Text(if (ticket.estado == "Resuelto") "Marcar Pendiente" else "Marcar Resuelto")
                            }
                        }
                    }
                }
            }
        }
    }
}
