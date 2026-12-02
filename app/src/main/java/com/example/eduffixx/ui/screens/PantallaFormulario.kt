package com.example.eduffixx.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaFormulario(
    cargando: Boolean = false,
    onEnviarTicket: (titulo: String, ubicacion: String, descripcion: String, imagenUri: String?) -> Unit,
    onVolver: () -> Unit = {}
) {
    val context = LocalContext.current
    var titulo by remember { mutableStateOf("") }
    var ubicacion by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var imagenUriGuardada by remember { mutableStateOf<String?>(null) }
    var fotoTemporalUri by remember { mutableStateOf<Uri?>(null) }
    var errorMensaje by remember { mutableStateOf("") }

    val launcherGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            imagenUriGuardada = copiarImagenAInterno(context, it)
        }
    }

    val launcherCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { exito: Boolean ->
        if (exito && fotoTemporalUri != null) {
            imagenUriGuardada = fotoTemporalUri.toString()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reportar Incidencia") },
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
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Formulario de Reporte de Daños",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Completa los campos para notificar sobre daños estructurales o deficiencias en la Escuela Básica Escritora Marcela Paz.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = titulo,
                onValueChange = {
                    titulo = it
                    if (errorMensaje.isNotEmpty()) errorMensaje = ""
                },
                label = { Text("Título del problema") },
                placeholder = { Text("Ej: Silla rota, Ventana quebrada") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !cargando
            )

            OutlinedTextField(
                value = ubicacion,
                onValueChange = {
                    ubicacion = it
                    if (errorMensaje.isNotEmpty()) errorMensaje = ""
                },
                label = { Text("Ubicación en el colegio") },
                placeholder = { Text("Ej: Sala 4B, Patio principal, Baños 1er piso") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !cargando
            )

            OutlinedTextField(
                value = descripcion,
                onValueChange = {
                    descripcion = it
                    if (errorMensaje.isNotEmpty()) errorMensaje = ""
                },
                label = { Text("Descripción del problema") },
                placeholder = { Text("Describe en detalle la deficiencia o daño observado...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                maxLines = 6,
                enabled = !cargando
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        launcherGaleria.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !cargando,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Galería")
                }

                OutlinedButton(
                    onClick = {
                        val uri = crearUriParaFoto(context)
                        fotoTemporalUri = uri
                        launcherCamara.launch(uri)
                    },
                    enabled = !cargando,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Tomar Foto")
                }
            }

            if (imagenUriGuardada != null) {
                AsyncImage(
                    model = imagenUriGuardada,
                    contentDescription = "Vista previa de la evidencia",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            AnimatedVisibility(
                visible = errorMensaje.isNotEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Text(
                    text = errorMensaje,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    if (titulo.isBlank() || ubicacion.isBlank() || descripcion.isBlank()) {
                        errorMensaje = "Por favor, completa todos los campos."
                    } else {
                        onEnviarTicket(
                            titulo.trim(),
                            ubicacion.trim(),
                            descripcion.trim(),
                            imagenUriGuardada
                        )
                    }
                },
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text("Enviar Reporte")
                }
            }
        }
    }
}

private fun crearUriParaFoto(context: Context): Uri {
    val carpeta = File(context.filesDir, "imagenes_tickets").apply { mkdirs() }
    val archivo = File(carpeta, "foto_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        archivo
    )
}

private fun copiarImagenAInterno(context: Context, uriOrigen: Uri): String? {
    return try {
        val carpeta = File(context.filesDir, "imagenes_tickets").apply { mkdirs() }
        val archivoDestino = File(carpeta, "img_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uriOrigen)?.use { input ->
            FileOutputStream(archivoDestino).use { output ->
                input.copyTo(output)
            }
        }
        Uri.fromFile(archivoDestino).toString()
    } catch (e: Exception) {
        uriOrigen.toString()
    }
}