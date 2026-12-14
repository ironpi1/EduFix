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
import com.example.eduffixx.ui.components.IconoEstadoCampo
import com.example.eduffixx.ui.components.MensajeErrorCampo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRegistro(
    cargando: Boolean = false,
    errores: Map<String, String> = emptyMap(),
    camposValidados: Set<String> = emptySet(),
    onRegistrar: (nombre: String, rut: String, contrasena: String, rol: String) -> Unit,
    onVolverLogin: () -> Unit = {},
    onLimpiarError: (String) -> Unit = {}
) {
    var nombre by remember { mutableStateOf("") }
    var rut by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                title = { Text("Registro - Escuela Básica Escritora Marcela Paz") }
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val errorNombre = errores["nombre"]
            val errorRut = errores["rut"]
            val errorContrasena = errores["contrasena"]

            Text(
                text = "Crear nueva cuenta",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            OutlinedTextField(
                value = nombre,
                onValueChange = {
                    nombre = it
                    onLimpiarError("nombre")
                },
                label = { Text("Nombre Completo") },
                placeholder = { Text("Ej: Juan Pérez") },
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
                value = rut,
                onValueChange = {
                    rut = it
                    onLimpiarError("rut")
                },
                label = { Text("RUT / Identificador") },
                placeholder = { Text("Ej: 12.345.678-5") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !cargando,
                isError = errorRut != null,
                supportingText = { MensajeErrorCampo(errorRut) },
                trailingIcon = {
                    IconoEstadoCampo(rut, errorRut, "rut" in camposValidados)
                }
            )

            OutlinedTextField(
                value = contrasena,
                onValueChange = {
                    contrasena = it
                    onLimpiarError("contrasena")
                },
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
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

            Text(
                text = "La cuenta se crea con rol SOLICITANTE. Los demás roles los asigna un administrador.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    onRegistrar(nombre.trim(), rut.trim(), contrasena.trim(), "SOLICITANTE")
                },
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text("Registrarse")
                }
            }

            TextButton(
                onClick = onVolverLogin,
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("¿Ya tienes una cuenta? Iniciar Sesión")
            }
        }
    }
}
