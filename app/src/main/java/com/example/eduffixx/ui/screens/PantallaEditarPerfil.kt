package com.example.eduffixx.ui.screens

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
import com.example.eduffixx.data.model.RolUsuario
import com.example.eduffixx.ui.components.IconoEstadoCampo
import com.example.eduffixx.ui.components.MensajeErrorCampo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaEditarPerfil(
    rutUsuario: String,
    nombreActual: String,
    rolUsuario: String,
    cargando: Boolean = false,
    errores: Map<String, String> = emptyMap(),
    camposValidados: Set<String> = emptySet(),
    onGuardarCambios: (nuevoNombre: String, nuevaContrasena: String, confirmacion: String) -> Unit,
    onVolver: () -> Unit = {},
    onLimpiarError: (String) -> Unit = {}
) {
    var nombre by remember(nombreActual) { mutableStateOf(nombreActual) }
    var contrasena by remember { mutableStateOf("") }
    var confirmarContrasena by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Perfil de Usuario") },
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
            val errorNombre = errores["nombre"]
            val errorContrasena = errores["contrasena"]
            val errorConfirmacion = errores["confirmacion"]

            Text(
                text = "Modificar Datos de Usuario",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                val rolObj = RolUsuario.desdeString(rolUsuario)
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("RUT o Identificador: $rutUsuario", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Rol: ${rolObj.nombre}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = rolObj.descripcion(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = nombre,
                onValueChange = {
                    nombre = it
                    onLimpiarError("nombre")
                },
                label = { Text("Nombre Completo") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !cargando,
                isError = errorNombre != null,
                supportingText = { MensajeErrorCampo(errorNombre) },
                trailingIcon = {
                    IconoEstadoCampo(nombre, errorNombre, "nombre" in camposValidados)
                }
            )

            OutlinedTextField(
                value = contrasena,
                onValueChange = {
                    contrasena = it
                    onLimpiarError("contrasena")
                    onLimpiarError("confirmacion")
                },
                label = { Text("Nueva Contraseña (dejar en blanco para no cambiar)") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !cargando,
                isError = errorContrasena != null,
                supportingText = { MensajeErrorCampo(errorContrasena) },
                trailingIcon = {
                    IconoEstadoCampo(
                        contrasena,
                        errorContrasena,
                        "contrasena" in camposValidados
                    )
                }
            )

            if (contrasena.isNotEmpty()) {
                OutlinedTextField(
                    value = confirmarContrasena,
                    onValueChange = {
                        confirmarContrasena = it
                        onLimpiarError("confirmacion")
                    },
                    label = { Text("Confirmar Nueva Contraseña") },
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
                            confirmarContrasena,
                            errorConfirmacion,
                            "confirmacion" in camposValidados
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    onGuardarCambios(nombre.trim(), contrasena.trim(), confirmarContrasena)
                },
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text("Guardar Cambios")
                }
            }
        }
    }
}
