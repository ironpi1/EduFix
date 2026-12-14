package com.example.eduffixx.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

/**
 * Mensaje de error que se muestra bajo un campo de formulario.
 *
 * Aparece y desaparece con una transición suave en lugar de aparecer de golpe.
 * El espacio del mensaje se reserva siempre, así el resto del formulario no
 * "salta" cuando el ViewModel agrega o quita un error.
 */
@Composable
fun MensajeErrorCampo(error: String?) {
    AnimatedVisibility(
        visible = error != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        Text(
            text = error.orEmpty(),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
