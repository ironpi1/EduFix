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
import com.example.eduffixx.data.local.AppDatabase
import com.example.eduffixx.data.repository.ClimaRepository
import com.example.eduffixx.data.repository.TicketRepository
import com.example.eduffixx.data.repository.UsuarioRepository
import com.example.eduffixx.ui.screens.*
import com.example.eduffixx.ui.theme.EduFfixXTheme
import com.example.eduffixx.util.NetworkObserver
import com.example.eduffixx.viewmodel.AppViewModelFactory
import com.example.eduffixx.viewmodel.AuthViewModel
import com.example.eduffixx.viewmodel.ClimaViewModel
import com.example.eduffixx.viewmodel.TicketViewModel

enum class Pantalla {
    BIENVENIDA,
    LOGIN,
    REGISTRO,
    LISTA,
    FORMULARIO,
    EDITAR_PERFIL,
    GESTION_USUARIOS,
    RECUPERAR_CONTRASENA,
    CAMBIAR_CONTRASENA
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appDatabase = AppDatabase.getDatabase(applicationContext)
        val networkObserver = NetworkObserver(applicationContext)

        val usuarioRepository = UsuarioRepository(appDatabase.usuarioLocalDao())
        val ticketRepository = TicketRepository(appDatabase.ticketLocalDao())
        val climaRepository = ClimaRepository()

        val factory = AppViewModelFactory(usuarioRepository, ticketRepository, climaRepository)

        enableEdgeToEdge()
        setContent {
            EduFfixXTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val authViewModel: AuthViewModel = viewModel(factory = factory)
                    val ticketViewModel: TicketViewModel = viewModel(factory = factory)
                    val climaViewModel: ClimaViewModel = viewModel(factory = factory)

                    val authState by authViewModel.uiState.collectAsState()
                    val ticketState by ticketViewModel.uiState.collectAsState()
                    val climaState by climaViewModel.uiState.collectAsState()

                    val hayInternet by networkObserver.observe().collectAsState(initial = networkObserver.hayInternetActual())

                    var pantallaActual by remember { mutableStateOf(Pantalla.BIENVENIDA) }

                    // Sincronizar automáticamente cuando cambia la conectividad
                    LaunchedEffect(hayInternet) {
                        ticketViewModel.actualizarConexionYRefrescar(hayInternet)
                        if (hayInternet) {
                            climaViewModel.cargarClimaSanBernardo()
                        }
                    }

                    LaunchedEffect(authState.usuarioLogueado?.rut, authState.usuarioLogueado?.rol) {
                        val usuario = authState.usuarioLogueado
                        if (usuario != null) {
                            ticketViewModel.configurarSesion(usuario.rut, usuario.rol)
                            ticketViewModel.actualizarConexionYRefrescar(hayInternet)
                        }
                    }

                    // Si entró con clave temporal, se obliga a cambiarla antes de la lista.
                    LaunchedEffect(authState.debeCambiarContrasena) {
                        if (authState.debeCambiarContrasena) {
                            pantallaActual = Pantalla.CAMBIAR_CONTRASENA
                        }
                    }

                    // Toasts para notificar al usuario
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

                    Box(modifier = Modifier.fillMaxSize()) {
                        AnimatedContent(
                            targetState = pantallaActual,
                            transitionSpec = {
                                (fadeIn() + slideInHorizontally { width -> width / 3 }) togetherWith
                                    (fadeOut() + slideOutHorizontally { width -> -width / 3 })
                            },
                            label = "TransiciónPantalla"
                        ) { pantalla ->
                            when (pantalla) {
                                Pantalla.BIENVENIDA -> {
                                    PantallaBienvenida(
                                        onIrALogin = { pantallaActual = Pantalla.LOGIN },
                                        onIrARegistro = { pantallaActual = Pantalla.REGISTRO }
                                    )
                                }

                                Pantalla.LOGIN -> {
                                    PantallaLogin(
                                        cargando = authState.cargando,
                                        onIngresar = { rut, contrasena ->
                                            authViewModel.login(rut, contrasena, hayInternet) {
                                                pantallaActual = Pantalla.LISTA
                                            }
                                        },
                                        onIrARegistro = {
                                            pantallaActual = Pantalla.REGISTRO
                                        },
                                        onIrARecuperar = {
                                            authViewModel.limpiarRecuperacion()
                                            pantallaActual = Pantalla.RECUPERAR_CONTRASENA
                                        }
                                    )
                                }

                                Pantalla.RECUPERAR_CONTRASENA -> {
                                    PantallaRecuperarContrasena(
                                        cargando = authState.cargando,
                                        hayConexion = hayInternet,
                                        contrasenaTemporal = authState.contrasenaTemporal,
                                        mensajeError = authState.errorRecuperacion,
                                        onRecuperar = { rut ->
                                            authViewModel.recuperarContrasena(rut, hayInternet)
                                        },
                                        onVolver = {
                                            pantallaActual = Pantalla.LOGIN
                                        }
                                    )
                                }

                                Pantalla.CAMBIAR_CONTRASENA -> {
                                    PantallaCambiarContrasena(
                                        cargando = authState.cargando,
                                        hayConexion = hayInternet,
                                        mensajeError = authState.errorCambioContrasena,
                                        onGuardar = { actual, nueva, confirmacion ->
                                            authViewModel.cambiarContrasena(
                                                actual,
                                                nueva,
                                                confirmacion,
                                                hayInternet
                                            ) {
                                                pantallaActual = Pantalla.LISTA
                                            }
                                        },
                                        onCancelar = {
                                            authViewModel.cerrarSesion()
                                            pantallaActual = Pantalla.LOGIN
                                        }
                                    )
                                }

                                Pantalla.REGISTRO -> {
                                    PantallaRegistro(
                                        cargando = authState.cargando,
                                        onRegistrar = { nombre, rut, contrasena, rol ->
                                            authViewModel.registrar(nombre, rut, contrasena, rol, hayInternet) {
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
                                        hayConexion = hayInternet,
                                        temperaturaSanBernardo = climaState.clima?.temperature,
                                        nombreUsuario = usuario?.nombre ?: "Invitado",
                                        rol = usuario?.rol ?: "SOLICITANTE",
                                        onCambiarEstado = { id, nuevoEstado ->
                                            ticketViewModel.cambiarEstadoTicket(id, nuevoEstado, hayInternet)
                                        },
                                        onBorrarTicket = { id ->
                                            ticketViewModel.eliminarTicket(id, hayInternet)
                                        },
                                        onNuevoReporte = {
                                            pantallaActual = Pantalla.FORMULARIO
                                        },
                                        onIrAEditarPerfil = {
                                            pantallaActual = Pantalla.EDITAR_PERFIL
                                        },
                                        onIrAGestionUsuarios = {
                                            authViewModel.cargarUsuarios(hayInternet)
                                            pantallaActual = Pantalla.GESTION_USUARIOS
                                        },
                                        onCerrarSesion = {
                                            authViewModel.cerrarSesion()
                                            pantallaActual = Pantalla.LOGIN
                                        }
                                    )
                                }

                                Pantalla.GESTION_USUARIOS -> {
                                    PantallaGestionUsuarios(
                                        usuarios = authState.usuarios,
                                        cargando = authState.cargando,
                                        hayConexion = hayInternet,
                                        onCambiarRol = { rutObjetivo, nuevoRol ->
                                            authViewModel.cambiarRolUsuario(rutObjetivo, nuevoRol, hayInternet)
                                        },
                                        onVolver = { pantallaActual = Pantalla.LISTA }
                                    )
                                }

                                Pantalla.FORMULARIO -> {
                                    PantallaFormulario(
                                        cargando = ticketState.cargando,
                                        onEnviarTicket = { titulo, ubicacion, descripcion, imagenUri ->
                                            ticketViewModel.crearTicket(
                                                context = applicationContext,
                                                titulo = titulo,
                                                ubicacion = ubicacion,
                                                descripcion = descripcion,
                                                imagenUri = imagenUri,
                                                hayInternet = hayInternet
                                            ) {
                                                pantallaActual = Pantalla.LISTA
                                            }
                                        },
                                        onVolver = {
                                            pantallaActual = Pantalla.LISTA
                                        }
                                    )
                                }

                                Pantalla.EDITAR_PERFIL -> {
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
