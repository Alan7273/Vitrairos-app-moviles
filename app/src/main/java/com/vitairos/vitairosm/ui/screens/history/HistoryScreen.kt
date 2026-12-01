package com.vitairos.vitairosm.ui.screens.history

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
fun HistoryScreen(onAbrir: (Long) -> Unit, onNuevo: () -> Unit, vm: HistoryViewModel = vitairosViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    LazyColumn(
        Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TarjetaBlanca(Modifier.fillMaxWidth()) {
                Text("Así has registrado tu ánimo durante los últimos 7 días",
                    fontWeight = FontWeight.SemiBold, color = NavyPrincipal)
                Row(Modifier.fillMaxWidth().height(110.dp), horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom) {
                    s.semana.forEach { d ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                            if (d.promedio != null) {
                                Box(Modifier.width(22.dp).height((d.promedio / 5f * 70f).dp)
                                    .clip(RoundedCornerShape(6.dp)).background(CianConexion))
                            } else {
                                Box(Modifier.size(6.dp).clip(CircleShape).background(AzulSuave))
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(d.etiqueta, style = MaterialTheme.typography.labelSmall, color = GrisAzulado)
                        }
                    }
                }
                Text("Es una herramienta de reflexión personal, no una evaluación ni un diagnóstico clínico.",
                    style = MaterialTheme.typography.bodySmall, color = GrisAzulado)
            }
        }
        item { BotonGradiente("Nuevo check-in", onNuevo, Modifier.fillMaxWidth()) }
        if (s.registros.isEmpty()) {
            item { Text("Aún no hay registros. Cuando quieras, tu primer check-in toma menos de un minuto.", color = GrisAzulado) }
        }
        items(s.registros, key = { it.id }) { r -> RegistroCard(r) { onAbrir(r.id) } }
    }
}

@Composable
private fun RegistroCard(r: CheckInEntity, onClick: () -> Unit) {
    TarjetaBlanca(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Animo.icono(r.animo), contentDescription = Animo.etiqueta(r.animo), tint = CianTexto, modifier = Modifier.size(36.dp))
            Column(Modifier.weight(1f)) {
                Text(FechaUtil.fechaHora(r.fecha), style = MaterialTheme.typography.labelMedium, color = GrisAzulado)
                Text("${Animo.etiqueta(r.animo)}${r.categoria?.let { " · $it" } ?: ""}",
                    fontWeight = FontWeight.SemiBold, color = NavyPrincipal)
                if (r.etiquetas.isNotBlank()) Text(r.etiquetas.replace(",", ", "), color = CianTexto,
                    style = MaterialTheme.typography.bodySmall)
                if (r.nota.isNotBlank()) Text(r.nota, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    color = GrisAzulado, style = MaterialTheme.typography.bodySmall)
                if (r.actualizadoEn != null) Text("Editado", style = MaterialTheme.typography.labelSmall, color = GrisAzulado)
            }
        }
    }
}