package com.example.eduffixx.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.eduffixx.R

/**
 * Icono que acompaña a un campo de formulario:
 * - error en rojo cuando el ViewModel reporta un problema,
 * - check cuando ese campo ya fue validado y no tiene error.
 *
 * Se usan dos vectores propios porque el proyecto no incluye material-icons
 * y no se podían agregar librerías nuevas.
 */
@Composable
fun IconoEstadoCampo(
    valor: String,
    error: String?,
    mostrarCheck: Boolean
) {
    when {
        error != null -> Icon(
            painter = painterResource(R.drawable.ic_error),
            contentDescription = "Campo inválido",
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(20.dp)
        )
        mostrarCheck && valor.isNotBlank() -> Icon(
            painter = painterResource(R.drawable.ic_check),
            contentDescription = "Campo válido",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
    }
}
