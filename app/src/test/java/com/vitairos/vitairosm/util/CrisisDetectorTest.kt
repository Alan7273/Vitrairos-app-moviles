package com.vitairos.vitairosm.util

import org.junit.Assert.*
import org.junit.Test

class CrisisDetectorTest {
    @Test fun detecta_frase_critica() = assertTrue(CrisisDetector.detectar("Quiero morir"))
    @Test fun ignora_mayusculas_y_tildes() = assertTrue(CrisisDetector.detectar("NO AGUANTO MÁS"))
    @Test fun detecta_enie_normalizada() = assertTrue(CrisisDetector.detectar("pienso en hacerme daño"))
    @Test fun texto_normal_no_dispara() = assertFalse(CrisisDetector.detectar("Hoy estoy cansado por el estudio"))
    @Test fun texto_vacio_no_dispara() = assertFalse(CrisisDetector.detectar(""))
}
