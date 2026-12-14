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
fun PantallaLogin(
    cargando: Boolean = false,
    errores: Map<String, String> = emptyMap(),
    camposValidados: Set<String> = emptySet(),
    onIngresar: (rut: String, contrasena: String) -> Unit,
    onIrARegistro: () -> Unit = {},
    onIrARecuperar: () -> Unit = {},
    onLimpiarError: (String) -> Unit = {}
) {
    var rut by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                title = { Text("Escuela Básica Escritora Marcela Paz") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val errorRut = errores["rut"]
            val errorContrasena = errores["contrasena"]

            Text(
                text = "Gestión de Incidencias",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = rut,
                onValueChange = {
                    rut = it
                    onLimpiarError("rut")
                },
                label = { Text("RUT o Identificador") },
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

            Spacer(modifier = Modifier.height(12.dp))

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

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { onIngresar(rut.trim(), contrasena.trim()) },
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text("Iniciar Sesión")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onIrARecuperar,
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("¿Olvidaste tu contraseña?")
            }

            TextButton(
                onClick = onIrARegistro,
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("¿No tienes una cuenta? Regístrate aquí")
            }
        }
    }
}
