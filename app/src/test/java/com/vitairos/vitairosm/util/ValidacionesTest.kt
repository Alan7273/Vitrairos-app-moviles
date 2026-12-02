package com.vitairos.vitairosm.util

import org.junit.Assert.*
import org.junit.Test

class ValidacionesTest {
    @Test fun email_valido_e_invalido() {
        assertTrue(Validaciones.emailValido("ana@mail.cl"))
        assertTrue(Validaciones.emailValido("  ana@mail.cl "))
        assertFalse(Validaciones.emailValido("ana@"))
        assertFalse(Validaciones.emailValido("sin-arroba"))
    }
    @Test fun password_minimo_6() {
        assertTrue(Validaciones.passwordValida("123456"))
        assertFalse(Validaciones.passwordValida("12345"))
    }
    @Test fun telefono_entre_8_y_12_digitos() {
        assertTrue(Validaciones.telefonoValido("+56912345678"))
        assertFalse(Validaciones.telefonoValido("1234567"))
        assertFalse(Validaciones.telefonoValido("1234567890123"))
    }
    @Test fun pin_de_4_digitos() {
        assertTrue(Validaciones.pinValido("1234"))
        assertFalse(Validaciones.pinValido("123"))
        assertFalse(Validaciones.pinValido("12a4"))
    }
    @Test fun hora_formato_hhmm() {
        assertTrue(Validaciones.horaValida("20:00"))
        assertTrue(Validaciones.horaValida("07:30"))
        assertFalse(Validaciones.horaValida("25:00"))
        assertFalse(Validaciones.horaValida("7:30"))
    }
}
