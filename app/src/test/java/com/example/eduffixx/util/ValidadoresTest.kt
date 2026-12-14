package com.example.eduffixx.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidadoresTest {

    @Test
    fun `RUT valido con puntos y guion no tiene error`() {
        assertNull(Validadores.validarRut("12.345.678-5"))
    }

    @Test
    fun `RUT valido sin puntos no tiene error`() {
        assertNull(Validadores.validarRut("12345678-5"))
    }

    @Test
    fun `RUT con digito K valido no tiene error`() {
        assertNull(Validadores.validarRut("1.000.005-K"))
    }

    @Test
    fun `RUT con digito verificador incorrecto devuelve error`() {
        assertEquals(
            "El dígito verificador no es correcto.",
            Validadores.validarRut("12.345.678-9")
        )
    }

    @Test
    fun `RUT vacio devuelve error`() {
        assertEquals("Ingresa tu RUT.", Validadores.validarRut(""))
    }

    @Test
    fun `RUT con letras devuelve error`() {
        assertEquals(
            "El RUT solo puede tener números y un guion.",
            Validadores.validarRut("abc")
        )
    }

    @Test
    fun `RUT demasiado corto devuelve error`() {
        assertEquals(
            "El RUT debe tener entre 7 y 8 dígitos.",
            Validadores.validarRut("1-2")
        )
    }

    @Test
    fun `login acepta identificador con arroba`() {
        assertNull(Validadores.validarIdentificadorLogin("admin@edufix"))
    }

    @Test
    fun `login acepta RUT valido`() {
        assertNull(Validadores.validarIdentificadorLogin("12.345.678-5"))
    }

    @Test
    fun `login rechaza RUT con digito incorrecto`() {
        assertEquals(
            "El dígito verificador no es correcto.",
            Validadores.validarIdentificadorLogin("12.345.678-9")
        )
    }

    @Test
    fun `login con identificador vacio devuelve error`() {
        assertEquals(
            "Ingresa tu RUT o identificador.",
            Validadores.validarIdentificadorLogin("   ")
        )
    }

    @Test
    fun `nombre vacio devuelve error`() {
        assertEquals("Ingresa tu nombre.", Validadores.validarNombre(""))
    }

    @Test
    fun `nombre demasiado corto devuelve error`() {
        assertEquals(
            "El nombre debe tener al menos 3 caracteres.",
            Validadores.validarNombre("Jo")
        )
    }

    @Test
    fun `nombre valido no tiene error`() {
        assertNull(Validadores.validarNombre("Juan Pérez"))
    }

    @Test
    fun `contrasena vacia devuelve error`() {
        assertEquals("Ingresa una contraseña.", Validadores.validarContrasena(""))
    }

    @Test
    fun `contrasena corta devuelve error`() {
        assertEquals(
            "La contraseña debe tener al menos 8 caracteres.",
            Validadores.validarContrasena("Corta1")
        )
    }

    @Test
    fun `contrasena sin numero devuelve error`() {
        assertEquals(
            "La contraseña debe incluir al menos un número.",
            Validadores.validarContrasena("sinNumero")
        )
    }

    @Test
    fun `contrasena sin letra devuelve error`() {
        assertEquals(
            "La contraseña debe incluir al menos una letra.",
            Validadores.validarContrasena("12345678")
        )
    }

    @Test
    fun `contrasena valida no tiene error`() {
        assertNull(Validadores.validarContrasena("Clave123"))
    }

    @Test
    fun `confirmacion vacia devuelve error`() {
        assertEquals(
            "Confirma la contraseña.",
            Validadores.validarConfirmacion("Clave123", "")
        )
    }

    @Test
    fun `confirmacion distinta devuelve error`() {
        assertEquals(
            "Las contraseñas no coinciden.",
            Validadores.validarConfirmacion("Clave123", "Otra1234")
        )
    }

    @Test
    fun `confirmacion igual no tiene error`() {
        assertNull(Validadores.validarConfirmacion("Clave123", "Clave123"))
    }

    @Test
    fun `titulo vacio devuelve error`() {
        assertEquals("Ingresa un título.", Validadores.validarTitulo(""))
    }

    @Test
    fun `titulo corto devuelve error`() {
        assertEquals(
            "El título debe tener al menos 3 caracteres.",
            Validadores.validarTitulo("Si")
        )
    }

    @Test
    fun `titulo valido no tiene error`() {
        assertNull(Validadores.validarTitulo("Silla rota"))
    }

    @Test
    fun `ubicacion vacia devuelve error`() {
        assertEquals("Ingresa la ubicación.", Validadores.validarUbicacion(""))
    }

    @Test
    fun `ubicacion corta devuelve error`() {
        assertEquals(
            "La ubicación debe tener al menos 3 caracteres.",
            Validadores.validarUbicacion("Pa")
        )
    }

    @Test
    fun `ubicacion valida no tiene error`() {
        assertNull(Validadores.validarUbicacion("Patio"))
    }

    @Test
    fun `descripcion vacia devuelve error`() {
        assertEquals("Ingresa una descripción.", Validadores.validarDescripcion(""))
    }

    @Test
    fun `descripcion corta devuelve error`() {
        assertEquals(
            "La descripción debe tener al menos 10 caracteres.",
            Validadores.validarDescripcion("Corta")
        )
    }

    @Test
    fun `descripcion valida no tiene error`() {
        assertNull(Validadores.validarDescripcion("La silla tiene una pata suelta"))
    }
}
