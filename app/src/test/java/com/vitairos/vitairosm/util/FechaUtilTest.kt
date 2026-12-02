package com.vitairos.vitairosm.util

import org.junit.Assert.*
import org.junit.Test

class FechaUtilTest {
    @Test fun racha_de_tres_dias_seguidos() {
        val fechas = listOf(System.currentTimeMillis(), FechaUtil.haceDias(1), FechaUtil.haceDias(2))
        assertEquals(3, FechaUtil.calcularRacha(fechas))
    }
    @Test fun racha_sigue_si_solo_registro_ayer() {
        assertEquals(1, FechaUtil.calcularRacha(listOf(FechaUtil.haceDias(1))))
    }
    @Test fun racha_se_corta_con_un_hueco() {
        assertEquals(1, FechaUtil.calcularRacha(listOf(System.currentTimeMillis(), FechaUtil.haceDias(2))))
    }
    @Test fun racha_vacia_es_cero() = assertEquals(0, FechaUtil.calcularRacha(emptyList()))
    @Test fun haceDias_cero_es_inicio_del_dia() =
        assertEquals(FechaUtil.inicioDelDia(), FechaUtil.haceDias(0))
    @Test fun genera_21_bloques_futuros() {
        val ahora = System.currentTimeMillis()
        val bloques = FechaUtil.generarBloques(ahora)
        assertEquals(21, bloques.size)
        assertTrue(bloques.all { it > ahora })
    }
    @Test fun formatos_no_vacios() {
        val ms = System.currentTimeMillis()
        assertTrue(FechaUtil.fechaHora(ms).isNotBlank())
        assertTrue(FechaUtil.hora(ms).contains(":"))
        assertTrue(FechaUtil.bloque(ms).contains("·"))
    }
}
