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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.eduffixx.ui.components.IconoEstadoCampo
import com.example.eduffixx.ui.components.MensajeErrorCampo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCambiarContrasena(
    cargando: Boolean = false,
    hayConexion: Boolean = true,
    mensajeError: String? = null,
    errores: Map<String, String> = emptyMap(),
    camposValidados: Set<String> = emptySet(),
    onGuardar: (actual: String, nueva: String, confirmacion: String) -> Unit,
    onCancelar: () -> Unit = {},
    onLimpiarError: (String) -> Unit = {}
) {
    var contrasenaActual by remember { mutableStateOf("") }
    var contrasenaNueva by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cambiar contraseña") },
                navigationIcon = {
                    TextButton(onClick = onCancelar, enabled = !cargando) {
                        Text("Cerrar Sesión")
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
            val errorActual = errores["contrasenaActual"]
            val errorNueva = errores["contrasenaNueva"]
            val errorConfirmacion = errores["confirmacion"]

            Text(
                text = "Debes cambiar la contraseña temporal antes de continuar.",
                style = MaterialTheme.typography.bodyMedium
            )

            if (!hayConexion) {
                Text(
                    text = "Requiere conexión a Internet para cambiar la contraseña.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            OutlinedTextField(
                value = contrasenaActual,
                onValueChange = {
                    contrasenaActual = it
                    onLimpiarError("contrasenaActual")
                },
                label = { Text("Contraseña actual (temporal)") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !cargando,
                isError = errorActual != null,
                supportingText = { MensajeErrorCampo(errorActual) },
                trailingIcon = {
                    IconoEstadoCampo(
                        contrasenaActual,
                        errorActual,
                        "contrasenaActual" in camposValidados
                    )
                }
            )

            OutlinedTextField(
                value = contrasenaNueva,
                onValueChange = {
                    contrasenaNueva = it
                    onLimpiarError("contrasenaNueva")
                    onLimpiarError("confirmacion")
                },
                label = { Text("Nueva contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !cargando,
                isError = errorNueva != null,
                supportingText = { MensajeErrorCampo(errorNueva) },
                trailingIcon = {
                    IconoEstadoCampo(
                        contrasenaNueva,
                        errorNueva,
                        "contrasenaNueva" in camposValidados
                    )
                }
            )

            OutlinedTextField(
                value = confirmacion,
                onValueChange = {
                    confirmacion = it
                    onLimpiarError("confirmacion")
                },
                label = { Text("Confirmar nueva contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !cargando,
                isError = errorConfirmacion != null,
                supportingText = { MensajeErrorCampo(errorConfirmacion) },
                trailingIcon = {
                    IconoEstadoCampo(
                        confirmacion,
                        errorConfirmacion,
                        "confirmacion" in camposValidados
                    )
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
                onClick = { onGuardar(contrasenaActual, contrasenaNueva, confirmacion) },
                enabled = !cargando && hayConexion,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text("Cambiar contraseña")
                }
            }
        }
    }
}
