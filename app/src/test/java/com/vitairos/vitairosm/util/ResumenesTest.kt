package com.vitairos.vitairosm.util

import com.vitairos.vitairosm.TestData
import org.junit.Assert.*
import org.junit.Test

class ResumenesTest {
    @Test fun semana_tiene_7_dias_y_promedia_hoy() {
        val registros = listOf(TestData.checkIn(id = 1, animo = 4), TestData.checkIn(id = 2, animo = 2))
        val semana = Resumenes.semana(registros)
        assertEquals(7, semana.size)
        assertEquals(3f, semana.last().promedio!!, 0.01f)
        assertNull(semana.first().promedio)
    }
    @Test fun contexto_sin_registros() {
        val texto = Resumenes.contexto("Ana", emptyList(), "estrés")
        assertTrue(texto.contains("Sin registros"))
        assertTrue(texto.contains("estrés"))
    }
    @Test fun contexto_con_registros_aclara_que_no_es_diagnostico() {
        val registros = listOf(
            TestData.checkIn(id = 1, categoria = "Trabajo", etiquetas = "Calma"),
            TestData.checkIn(id = 2, categoria = "Trabajo", etiquetas = "Gratitud")
        )
        val texto = Resumenes.contexto("Ana", registros, "sobrecarga")
        assertTrue(texto.contains("2 registro(s)"))
        assertTrue(texto.contains("Contextos frecuentes: Trabajo"))
        assertTrue(texto.contains("Calma"))
        assertTrue(texto.contains("no es un diagnóstico"))
    }
}
