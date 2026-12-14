package com.example.eduffixx.util

/**
 * Validaciones puras de formularios.
 *
 * No dependen de Android ni de Compose: reciben texto y devuelven el mensaje
 * de error, o null cuando el valor es válido. Así la UI solo muestra el estado
 * que entrega el ViewModel y las reglas se pueden probar por separado.
 */
object Validadores {

    /**
     * Valida un RUT chileno con o sin puntos y con dígito verificador correcto.
     * Ejemplos válidos: "12.345.678-5", "12345678-5", "1.000.005-K".
     */
    fun validarRut(texto: String): String? {
        val limpio = texto.trim().replace(".", "").replace("-", "").uppercase()

        if (limpio.isEmpty()) return "Ingresa tu RUT."
        if (limpio.length < 2) return "El RUT no es válido."

        val cuerpo = limpio.dropLast(1)
        val digito = limpio.last()

        if (cuerpo.any { !it.isDigit() }) return "El RUT solo puede tener números y un guion."
        if (cuerpo.length !in 7..8) return "El RUT debe tener entre 7 y 8 dígitos."
        if (digito != 'K' && !digito.isDigit()) return "El dígito verificador no es válido."
        if (calcularDigitoVerificador(cuerpo) != digito) return "El dígito verificador no es correcto."

        return null
    }

    /**
     * El login acepta un RUT o un identificador institucional (por ejemplo
     * "admin@edufix"), que es como está cargado el administrador inicial.
     */
    fun validarIdentificadorLogin(texto: String): String? {
        val limpio = texto.trim()
        return when {
            limpio.isEmpty() -> "Ingresa tu RUT o identificador."
            limpio.contains("@") -> if (limpio.length < 5) "El identificador no es válido." else null
            else -> validarRut(limpio)
        }
    }

    fun validarNombre(texto: String): String? {
        val limpio = texto.trim()
        return when {
            limpio.isEmpty() -> "Ingresa tu nombre."
            limpio.length < 3 -> "El nombre debe tener al menos 3 caracteres."
            else -> null
        }
    }

    /** Regla para crear o cambiar una contraseña: 8 caracteres, una letra y un número. */
    fun validarContrasena(texto: String): String? {
        return when {
            texto.isEmpty() -> "Ingresa una contraseña."
            texto.length < 8 -> "La contraseña debe tener al menos 8 caracteres."
            texto.none { it.isLetter() } -> "La contraseña debe incluir al menos una letra."
            texto.none { it.isDigit() } -> "La contraseña debe incluir al menos un número."
            else -> null
        }
    }

    /** Para la clave actual del login o del cambio: solo se exige que no esté vacía. */
    fun validarContrasenaObligatoria(texto: String): String? =
        if (texto.isEmpty()) "Ingresa tu contraseña." else null

    fun validarConfirmacion(nueva: String, confirmacion: String): String? {
        return when {
            confirmacion.isEmpty() -> "Confirma la contraseña."
            nueva != confirmacion -> "Las contraseñas no coinciden."
            else -> null
        }
    }

    fun validarTitulo(texto: String): String? {
        val limpio = texto.trim()
        return when {
            limpio.isEmpty() -> "Ingresa un título."
            limpio.length < 3 -> "El título debe tener al menos 3 caracteres."
            else -> null
        }
    }

    fun validarUbicacion(texto: String): String? {
        val limpio = texto.trim()
        return when {
            limpio.isEmpty() -> "Ingresa la ubicación."
            limpio.length < 3 -> "La ubicación debe tener al menos 3 caracteres."
            else -> null
        }
    }

    fun validarDescripcion(texto: String): String? {
        val limpio = texto.trim()
        return when {
            limpio.isEmpty() -> "Ingresa una descripción."
            limpio.length < 10 -> "La descripción debe tener al menos 10 caracteres."
            else -> null
        }
    }

    private fun calcularDigitoVerificador(cuerpo: String): Char {
        var suma = 0
        var multiplicador = 2
        for (indice in cuerpo.indices.reversed()) {
            suma += (cuerpo[indice] - '0') * multiplicador
            multiplicador = if (multiplicador == 7) 2 else multiplicador + 1
        }
        val resto = 11 - (suma % 11)
        return when (resto) {
            11 -> '0'
            10 -> 'K'
            else -> resto.digitToChar()
        }
    }
}
