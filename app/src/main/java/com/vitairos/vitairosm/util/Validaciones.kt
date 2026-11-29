package com.vitairos.vitairosm.util

object Validaciones {
    private val EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val HORA = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")

    fun emailValido(e: String) = EMAIL.matches(e.trim())
    fun passwordValida(p: String) = p.length >= 6
    fun telefonoValido(t: String) = t.count { it.isDigit() } in 8..12
    fun pinValido(p: String) = p.length == 4 && p.all { it.isDigit() }
    fun horaValida(h: String) = HORA.matches(h)
}