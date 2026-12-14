package com.example.eduffixx.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.eduffixx.ui.components.IconoEstadoCampo
import com.example.eduffixx.ui.components.MensajeErrorCampo
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaFormulario(
    cargando: Boolean = false,
    hayConexion: Boolean = true,
    errores: Map<String, String> = emptyMap(),
    camposValidados: Set<String> = emptySet(),
    onEnviarTicket: (titulo: String, ubicacion: String, descripcion: String, imagenUri: String?) -> Unit,
    onVolver: () -> Unit = {},
    onLimpiarError: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var titulo by remember { mutableStateOf("") }
    var ubicacion by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var imagenUriGuardada by remember { mutableStateOf<String?>(null) }
    var fotoTemporalUri by remember { mutableStateOf<Uri?>(null) }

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

    val abrirCamaraConUri = {
        val uri = crearUriParaFoto(context)
        fotoTemporalUri = uri
        launcherCamara.launch(uri)
    }

    val abrirGaleriaPicker = {
        launcherGaleria.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val launcherPermisoCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            abrirCamaraConUri()
        }
    }

    val launcherPermisoGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            abrirGaleriaPicker()
        }
    }

    val pedirPermisoCamara = {
        val permiso = Manifest.permission.CAMERA
        if (ContextCompat.checkSelfPermission(context, permiso) == PackageManager.PERMISSION_GRANTED) {
            abrirCamaraConUri()
        } else {
            launcherPermisoCamara.launch(permiso)
        }
    }

    val pedirPermisoGaleria = {
        val permiso = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        if (ContextCompat.checkSelfPermission(context, permiso) == PackageManager.PERMISSION_GRANTED) {
            abrirGaleriaPicker()
        } else {
            launcherPermisoGaleria.launch(permiso)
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
                .padding(24.dp)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val errorTitulo = errores["titulo"]
            val errorUbicacion = errores["ubicacion"]
            val errorDescripcion = errores["descripcion"]

            Text(
                text = "Formulario de Reporte de Daños",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Completa los campos para notificar sobre daños estructurales o deficiencias en la Escuela Básica Escritora Marcela Paz.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AnimatedVisibility(
                visible = !hayConexion,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Sin conexión: el reporte se guardará en el teléfono y se enviará automáticamente al reconectar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            OutlinedTextField(
                value = titulo,
                onValueChange = {
                    titulo = it
                    onLimpiarError("titulo")
                },
                label = { Text("Título del problema") },
                placeholder = { Text("Ej: Silla rota, Ventana quebrada") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !cargando,
                isError = errorTitulo != null,
                supportingText = { MensajeErrorCampo(errorTitulo) },
                trailingIcon = {
                    IconoEstadoCampo(titulo, errorTitulo, "titulo" in camposValidados)
                }
            )

            OutlinedTextField(
                value = ubicacion,
                onValueChange = {
                    ubicacion = it
                    onLimpiarError("ubicacion")
                },
                label = { Text("Ubicación en el colegio") },
                placeholder = { Text("Ej: Sala 4B, Patio principal, Baños 1er piso") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !cargando,
                isError = errorUbicacion != null,
                supportingText = { MensajeErrorCampo(errorUbicacion) },
                trailingIcon = {
                    IconoEstadoCampo(ubicacion, errorUbicacion, "ubicacion" in camposValidados)
                }
            )

            OutlinedTextField(
                value = descripcion,
                onValueChange = {
                    descripcion = it
                    onLimpiarError("descripcion")
                },
                label = { Text("Descripción del problema") },
                placeholder = { Text("Describe en detalle la deficiencia o daño observado...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                maxLines = 6,
                enabled = !cargando,
                isError = errorDescripcion != null,
                supportingText = { MensajeErrorCampo(errorDescripcion) },
                trailingIcon = {
                    IconoEstadoCampo(
                        descripcion,
                        errorDescripcion,
                        "descripcion" in camposValidados
                    )
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { pedirPermisoGaleria() },
                    enabled = !cargando,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Galería")
                }

                OutlinedButton(
                    onClick = { pedirPermisoCamara() },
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

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    onEnviarTicket(
                        titulo.trim(),
                        ubicacion.trim(),
                        descripcion.trim(),
                        imagenUriGuardada
                    )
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
