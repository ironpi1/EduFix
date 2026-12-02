package com.example.eduffixx

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.eduffixx.ui.screens.PantallaBienvenida
import com.example.eduffixx.ui.screens.PantallaEditarPerfil
import com.example.eduffixx.ui.screens.PantallaFormulario
import com.example.eduffixx.ui.screens.PantallaListaTickets
import com.example.eduffixx.ui.screens.PantallaLogin
import com.example.eduffixx.ui.screens.PantallaRegistro
import com.example.eduffixx.ui.theme.EduFfixXTheme
import com.example.eduffixx.viewmodel.AuthViewModel
import com.example.eduffixx.viewmodel.TicketViewModel

enum class Pantalla {
    BIENVENIDA,
    LOGIN,
    REGISTRO,
    LISTA,
    FORMULARIO,
    PERFIL
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EduFfixXTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val authViewModel: AuthViewModel = viewModel()
                    val ticketViewModel: TicketViewModel = viewModel()

                    val authState by authViewModel.uiState.collectAsState()
                    val ticketState by ticketViewModel.uiState.collectAsState()

                    var pantallaActual by remember { mutableStateOf(Pantalla.BIENVENIDA) }

                    // Mostrar toasts para mensajes de éxito o error
                    LaunchedEffect(authState.mensajeError, authState.mensajeExito) {
                        authState.mensajeError?.let {
                            Toast.makeText(this@MainActivity, it, Toast.LENGTH_SHORT).show()
                            authViewModel.limpiarMensajes()
                        }
                        authState.mensajeExito?.let {
                            Toast.makeText(this@MainActivity, it, Toast.LENGTH_SHORT).show()
                            authViewModel.limpiarMensajes()
                        }
                    }

                    LaunchedEffect(ticketState.mensajeError, ticketState.mensajeExito) {
                        ticketState.mensajeError?.let {
                            Toast.makeText(this@MainActivity, it, Toast.LENGTH_SHORT).show()
                            ticketViewModel.limpiarMensajes()
                        }
                        ticketState.mensajeExito?.let {
                            Toast.makeText(this@MainActivity, it, Toast.LENGTH_SHORT).show()
                            ticketViewModel.limpiarMensajes()
                        }
                    }

                    LaunchedEffect(pantallaActual) {
                        if (pantallaActual == Pantalla.LISTA) {
                            ticketViewModel.cargarTickets()
                        }
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        AnimatedContent(
                            targetState = pantallaActual,
                            transitionSpec = {
                                (fadeIn() + slideInHorizontally { width -> width / 3 }) togetherWith
                                        (fadeOut() + slideOutHorizontally { width -> -width / 3 })
                            },
                            label = "TransicionPantallas"
                        ) { targetPantalla ->
                            when (targetPantalla) {
                                Pantalla.BIENVENIDA -> {
                                    PantallaBienvenida(
                                        onIrALogin = {
                                            pantallaActual = Pantalla.LOGIN
                                        },
                                        onIrARegistro = {
                                            pantallaActual = Pantalla.REGISTRO
                                        }
                                    )
                                }

                                Pantalla.LOGIN -> {
                                    PantallaLogin(
                                        cargando = authState.cargando,
                                        onIngresar = { rut, contrasena ->
                                            authViewModel.login(rut, contrasena) {
                                                pantallaActual = Pantalla.LISTA
                                            }
                                        },
                                        onIrARegistro = {
                                            pantallaActual = Pantalla.REGISTRO
                                        }
                                    )
                                }

                                Pantalla.REGISTRO -> {
                                    PantallaRegistro(
                                        cargando = authState.cargando,
                                        onRegistrar = { nombre, rut, contrasena, rol ->
                                            authViewModel.registrar(nombre, rut, contrasena, rol) {
                                                pantallaActual = Pantalla.LISTA
                                            }
                                        },
                                        onVolverLogin = {
                                            pantallaActual = Pantalla.LOGIN
                                        }
                                    )
                                }

                                Pantalla.LISTA -> {
                                    val usuario = authState.usuarioLogueado
                                    PantallaListaTickets(
                                        tickets = ticketState.tickets,
                                        cargando = ticketState.cargando,
                                        nombreUsuario = usuario?.nombre ?: "Invitado",
                                        rol = usuario?.rol ?: "SOLICITANTE",
                                        temperatura = ticketState.temperaturaSanBernardo,
                                        condicionClima = ticketState.condicionClima,
                                        onCambiarEstado = { id, nuevoEstado ->
                                            ticketViewModel.cambiarEstadoTicket(id, nuevoEstado)
                                        },
                                        onBorrarTicket = { id ->
                                            ticketViewModel.eliminarTicket(id)
                                        },
                                        onNuevoReporte = {
                                            pantallaActual = Pantalla.FORMULARIO
                                        },
                                        onEditarPerfil = {
                                            pantallaActual = Pantalla.PERFIL
                                        },
                                        onCerrarSesion = {
                                            authViewModel.cerrarSesion()
                                            pantallaActual = Pantalla.BIENVENIDA
                                        }
                                    )
                                }

                                Pantalla.FORMULARIO -> {
                                    PantallaFormulario(
                                        cargando = ticketState.cargando,
                                        onEnviarTicket = { titulo, ubicacion, descripcion, imagenUri ->
                                            ticketViewModel.crearTicket(titulo, ubicacion, descripcion, imagenUri) {
                                                pantallaActual = Pantalla.LISTA
                                            }
                                        },
                                        onVolver = {
                                            pantallaActual = Pantalla.LISTA
                                        }
                                    )
                                }

                                Pantalla.PERFIL -> {
                                    val usuario = authState.usuarioLogueado
                                    PantallaEditarPerfil(
                                        rutUsuario = usuario?.rut ?: "",
                                        nombreActual = usuario?.nombre ?: "",
                                        rolUsuario = usuario?.rol ?: "",
                                        cargando = authState.cargando,
                                        onGuardarCambios = { nuevoNombre, nuevaContrasena ->
                                            authViewModel.actualizarPerfil(nuevoNombre, nuevaContrasena) {
                                                pantallaActual = Pantalla.LISTA
                                            }
                                        },
                                        onVolver = {
                                            pantallaActual = Pantalla.LISTA
                                        }
                                    )
                                }
                            }
                        }

                        if (authState.cargando || ticketState.cargando) {
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }
            }
        }
    }
}
