package com.vitairos.vitairosm.ui.screens.professionals

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vitairos.vitairosm.R
import com.vitairos.vitairosm.data.local.entity.*
import com.vitairos.vitairosm.ui.components.*
import com.vitairos.vitairosm.ui.theme.*
import com.vitairos.vitairosm.ui.vitairosViewModel
import com.vitairos.vitairosm.util.*

@Composable
fun BookingScreen(id: Long, onListo: () -> Unit, vm: BookingViewModel = vitairosViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(id) { vm.cargar(id) }
    val p = s.profesional

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (p == null) {
            CircularProgressIndicator()
        } else {
            Text(p.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = NavyPrincipal)
            Text("${p.rol} · ${p.modalidad} (simulado)", color = GrisAzulado)
            when {
                s.confirmada -> {
                    Text("Tu cita quedó solicitada", style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold, color = NavyPrincipal)
                    EstadoCita(Constantes.ESTADO_SOLICITADA)
                    Text(
                        if (s.compartir) "El resumen que autorizaste estará disponible para revisión profesional (simulado)."
                        else "No compartiste tu contexto con esta cita.",
                        color = GrisAzulado
                    )
                    BotonGradiente("Ver mis citas", onListo, Modifier.fillMaxWidth())
                }
                s.enResumen -> {
                    Text("Revisa tu solicitud", style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold, color = NavyPrincipal)
                    TarjetaBlanca(Modifier.fillMaxWidth()) {
                        Text("Bloque: ${FechaUtil.fechaHora(s.slotElegido ?: 0L)}", color = NavyPrincipal)
                        Text("Motivo: ${s.motivo}", color = NavyPrincipal)
                        Text(
                            if (s.compartir) "Resumen que compartirás:\n${s.resumen}" else "No compartirás tu contexto reciente.",
                            color = GrisAzulado, style = MaterialTheme.typography.bodySmall
                        )
                    }
                    BotonGradiente("Confirmar cita", vm::confirmar, Modifier.fillMaxWidth())
                    TextButton(onClick = vm::volverAEditar) { Text("Volver y editar") }
                }
                else -> {
                    Text("1. Elige un bloque horario (simulado)", fontWeight = FontWeight.SemiBold, color = NavyPrincipal)
                    ChipsFila(
                        s.slots.map { FechaUtil.bloque(it) },
                        setOfNotNull(s.slotElegido?.let { FechaUtil.bloque(it) })
                    ) { etiqueta -> s.slots.firstOrNull { FechaUtil.bloque(it) == etiqueta }?.let { vm.elegirSlot(it) } }

                    OutlinedTextField(s.motivo, vm::setMotivo, Modifier.fillMaxWidth(), minLines = 2,
                        label = { Text("2. Motivo breve de consulta") })
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = s.compartir, onCheckedChange = vm::setCompartir)
                        Spacer(Modifier.width(8.dp))
                        Text("Autorizo asociar un resumen de mi contexto reciente a esta cita",
                            Modifier.weight(1f), color = NavyPrincipal)
                    }
                    s.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    BotonGradiente("Revisar resumen", vm::irAResumen, Modifier.fillMaxWidth())
                }
            }
        }
    }
}