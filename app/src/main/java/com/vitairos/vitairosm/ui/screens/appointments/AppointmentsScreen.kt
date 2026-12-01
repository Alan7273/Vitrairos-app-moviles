package com.vitairos.vitairosm.ui.screens.appointments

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
fun AppointmentsScreen(onExplorar: () -> Unit, vm: AppointmentsViewModel = vitairosViewModel()) {
    val citas by vm.citas.collectAsStateWithLifecycle()
    var reprogramando by remember { mutableStateOf<CitaEntity?>(null) }
    var cancelando by remember { mutableStateOf<CitaEntity?>(null) }

    LazyColumn(
        Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (citas.isEmpty()) {
            item {
                Text("Aún no tienes citas. Puedes explorar profesionales cuando quieras.", color = GrisAzulado)
                Spacer(Modifier.height(8.dp))
                BotonGradiente("Explorar profesionales", onExplorar, Modifier.fillMaxWidth())
            }
        }
        items(citas, key = { it.cita.id }) { item ->
            val c = item.cita
            TarjetaBlanca(Modifier.fillMaxWidth()) {
                Text(item.profesional, fontWeight = FontWeight.SemiBold, color = NavyPrincipal)
                Text(FechaUtil.fechaHora(c.fechaHora), color = GrisAzulado)
                EstadoCita(c.estado)
                Text("Motivo: ${c.motivo}", color = NavyPrincipal, style = MaterialTheme.typography.bodyMedium)
                Text(
                    if (c.compartirResumen) "Resumen asociado: autorizado" else "Resumen asociado: no compartido",
                    color = GrisAzulado, style = MaterialTheme.typography.bodySmall
                )
                if (c.estado in Constantes.ESTADOS_ACTIVOS) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton({ reprogramando = c }) { Text("Reprogramar") }
                        OutlinedButton({ cancelando = c }) { Text("Cancelar") }
                    }
                }
            }
        }
    }

    cancelando?.let { c ->
        AlertDialog(
            onDismissRequest = { cancelando = null },
            title = { Text("¿Cancelar esta cita?") },
            text = { Text("Podrás solicitar otra cuando quieras.") },
            confirmButton = { TextButton({ vm.cancelar(c); cancelando = null }) { Text("Cancelar cita") } },
            dismissButton = { TextButton({ cancelando = null }) { Text("Volver") } }
        )
    }

    reprogramando?.let { c ->
        AlertDialog(
            onDismissRequest = { reprogramando = null },
            title = { Text("Elige un nuevo bloque") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    ChipsFila(vm.bloques.map { FechaUtil.bloque(it) }, emptySet()) { etiqueta ->
                        vm.bloques.firstOrNull { FechaUtil.bloque(it) == etiqueta }?.let {
                            vm.reprogramar(c, it)
                            reprogramando = null
                        }
                    }
                }
            },
            confirmButton = { TextButton({ reprogramando = null }) { Text("Cerrar") } }
        )
    }
}