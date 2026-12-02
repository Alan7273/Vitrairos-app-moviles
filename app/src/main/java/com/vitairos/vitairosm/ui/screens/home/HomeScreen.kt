package com.vitairos.vitairosm.ui.screens.home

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
fun HomeScreen(
    onCheckIn: () -> Unit, onHablar: () -> Unit, onHistorial: () -> Unit, onRecursos: () -> Unit,
    onCitas: () -> Unit, onRespirar: () -> Unit,
    vm: HomeViewModel = vitairosViewModel()
) {
    val s by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        vm.sincronizar()
        vm.cargarClima()
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Hola, ${s.alias}", style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold, color = NavyPrincipal)
        Text("Qué bueno tenerte por aquí. Si te sirve, vamos paso a paso.", color = GrisAzulado)

        TarjetaBlanca(Modifier.fillMaxWidth()) {
            Text(
                if (s.checkInHoy) "Tu check-in de hoy ya está registrado" else "Aún no registras tu check-in de hoy",
                fontWeight = FontWeight.SemiBold, color = NavyPrincipal
            )
            Text(
                if (s.checkInHoy) "Puedes hacer otro registro si sientes que lo necesitas."
                else "Toma menos de un minuto. Solo el ánimo es obligatorio.",
                color = GrisAzulado
            )
            BotonGradiente(if (s.checkInHoy) "Hacer otro registro" else "Hacer check-in", onCheckIn, Modifier.fillMaxWidth())
        }

        BotonGradiente("Hablar con VITAIROS-M", onHablar, Modifier.fillMaxWidth())

        TarjetaBlanca(Modifier.fillMaxWidth()) {
            Text("Tu próximo paso", fontWeight = FontWeight.SemiBold, color = NavyPrincipal)
            val cita = s.proximaCita
            if (cita != null) {
                Text("Tu próxima cita: ${FechaUtil.fechaHora(cita.fechaHora)}", color = GrisAzulado)
                EstadoCita(cita.estado)
                TextButton(onClick = onCitas) { Text("Ver mis citas") }
            } else {
                Text("Una pausa de respiración de 1 minuto puede ser un buen comienzo.", color = GrisAzulado)
                OutlinedButton(onClick = onRespirar) { Text("Hacer actividad") }
            }
        }

        TarjetaBlanca(Modifier.fillMaxWidth()) {
            Text("Tu pausa al aire libre", fontWeight = FontWeight.SemiBold, color = NavyPrincipal)
            val c = s.clima
            when {
                c != null -> {
                    Text("${c.temperatura} °C · ${c.descripcion}", color = NavyPrincipal)
                    Text(c.sugerencia, color = GrisAzulado)
                }
                s.climaError -> Text("No pudimos cargar el clima. El resto de la app funciona igual.", color = GrisAzulado)
                else -> Text("Cargando clima…", color = GrisAzulado)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Atajo("Mi bitácora", Icons.Filled.DateRange, onHistorial, Modifier.weight(1f))
            Atajo("Biblioteca", Icons.AutoMirrored.Filled.MenuBook, onRecursos, Modifier.weight(1f))
            Atajo("Mis citas", Icons.Filled.Schedule, onCitas, Modifier.weight(1f))
        }

        if (s.racha > 0) {
            Text("Llevas ${s.racha} día(s) registrando. Si un día no puedes, retomar cuando quieras está bien.",
                color = GrisAzulado, style = MaterialTheme.typography.bodySmall)
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(
                if (s.sincronizando || s.pendientes > 0) Icons.Filled.Refresh else Icons.Filled.Done,
                contentDescription = null, tint = CianTexto, modifier = Modifier.size(16.dp)
            )
            Text(
                when {
                    s.sincronizando -> "Sincronizando…"
                    s.pendientes > 0 -> "Pendiente de sincronizar (${s.pendientes})" +
                            if (s.sinConexion) " · sin conexión con el servidor" else ""
                    else -> "Datos respaldados"
                },
                style = MaterialTheme.typography.labelMedium, color = GrisAzulado
            )
        }
        TextButton(onClick = vm::sincronizar, enabled = !s.sincronizando) { Text("Sincronizar ahora") }
    }
}