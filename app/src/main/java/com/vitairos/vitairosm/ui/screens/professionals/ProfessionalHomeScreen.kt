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
fun ProfessionalHomeScreen(onCerrada: () -> Unit, vm: ProfessionalHomeViewModel = vitairosViewModel(), authVm: com.vitairos.vitairosm.ui.screens.auth.PinViewModel = vitairosViewModel()) {
    val citas by vm.citas.collectAsStateWithLifecycle()
    LazyColumn(
        Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Citas recibidas (datos ficticios)", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, color = NavyPrincipal)
        }
        if (citas.isEmpty()) item { Text("Aún no hay citas solicitadas.", color = GrisAzulado) }
        items(citas, key = { it.cita.id }) { item ->
            val c = item.cita
            TarjetaBlanca(Modifier.fillMaxWidth()) {
                Text("${item.persona} → ${item.profesional}", fontWeight = FontWeight.SemiBold, color = NavyPrincipal)
                Text(FechaUtil.fechaHora(c.fechaHora), color = GrisAzulado)
                EstadoCita(c.estado)
                Text("Motivo: ${c.motivo}", color = NavyPrincipal)
                Text(
                    if (c.compartirResumen) c.resumenContexto else "La persona no autorizó compartir su contexto.",
                    color = GrisAzulado, style = MaterialTheme.typography.bodySmall
                )
                if (c.estado == Constantes.ESTADO_SOLICITADA || c.estado == Constantes.ESTADO_REPROGRAMADA) {
                    OutlinedButton({ vm.confirmar(c) }) { Text("Confirmar") }
                }
                if (c.estado == Constantes.ESTADO_CONFIRMADA) {
                    OutlinedButton({ vm.realizada(c) }) { Text("Marcar como realizada") }
                }
            }
        }
        item {
            TextButton(onClick = { authVm.cerrarSesion(onCerrada) }) { Text("Cerrar sesión") }
        }
    }
}