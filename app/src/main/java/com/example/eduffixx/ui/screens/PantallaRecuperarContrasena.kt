package com.example.eduffixx.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.eduffixx.ui.components.IconoEstadoCampo
import com.example.eduffixx.ui.components.MensajeErrorCampo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRecuperarContrasena(
    cargando: Boolean = false,
    hayConexion: Boolean = true,
    contrasenaTemporal: String? = null,
    mensajeError: String? = null,
    errores: Map<String, String> = emptyMap(),
    camposValidados: Set<String> = emptySet(),
    onRecuperar: (rut: String) -> Unit,
    onVolver: () -> Unit = {},
    onLimpiarError: (String) -> Unit = {}
) {
    var rut by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recuperar contraseña") },
                navigationIcon = {
                    TextButton(onClick = onVolver, enabled = !cargando) {
                        Text("Volver")
                    }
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
                .padding(24.dp)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val errorRut = errores["rut"]

            Text(
                text = "Ingresa tu RUT y el sistema generará una contraseña temporal.",
                style = MaterialTheme.typography.bodyMedium
            )

            if (!hayConexion) {
                Text(
                    text = "Requiere conexión a Internet para recuperar la contraseña.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            OutlinedTextField(
                value = rut,
                onValueChange = {
                    rut = it
                    onLimpiarError("rut")
                },
                label = { Text("RUT") },
                placeholder = { Text("Ej: 12.345.678-5") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !cargando,
                isError = errorRut != null,
                supportingText = { MensajeErrorCampo(errorRut) },
                trailingIcon = {
                    IconoEstadoCampo(rut, errorRut, "rut" in camposValidados)
                }
            )

            AnimatedVisibility(
                visible = mensajeError != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Text(
                    text = mensajeError.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = { onRecuperar(rut.trim()) },
                enabled = !cargando && hayConexion,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text("Generar contraseña temporal")
                }
            }

            if (contrasenaTemporal != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Contraseña temporal",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = contrasenaTemporal,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Anótala y úsala para entrar. Al ingresar, la app te pedirá cambiarla.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Button(
                    onClick = onVolver,
                    enabled = !cargando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ir a iniciar sesión")
                }
            }
        }
    }
}
