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
fun ProfessionalsScreen(onElegir: (Long) -> Unit, vm: ProfessionalsViewModel = vitairosViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    LazyColumn(
        Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Profesionales ficticios para esta demostración.", color = GrisAzulado,
                    style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    s.query, vm::setQuery, Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text("Buscar por nombre o especialidad") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) }
                )
                ChipsFila(Constantes.AREAS, setOfNotNull(s.area), vm::setArea)
            }
        }
        if (s.lista.isEmpty()) item { Text("No encontramos profesionales con esos filtros.", color = GrisAzulado) }
        items(s.lista, key = { it.id }) { p -> ProfesionalCard(p) { onElegir(p.id) } }
    }
}

@Composable
private fun ProfesionalCard(p: ProfesionalEntity, onAgendar: () -> Unit) {
    val iniciales = p.nombre.split(" ")
        .filter { it.first().isUpperCase() && !it.endsWith(".") }
        .take(2).joinToString("") { it.take(1) }
    TarjetaBlanca(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(48.dp).clip(CircleShape).background(MintSuave), contentAlignment = Alignment.Center) {
                Text(iniciales, fontWeight = FontWeight.Bold, color = NavyPrincipal)
            }
            Column {
                Text(p.nombre, fontWeight = FontWeight.SemiBold, color = NavyPrincipal)
                Text("${p.rol} · ${p.modalidad}", color = GrisAzulado, style = MaterialTheme.typography.bodySmall)
            }
        }
        Text("Perfil verificado - demo (ficticio)", style = MaterialTheme.typography.labelMedium, color = CianTexto)
        Text(p.descripcion, color = NavyPrincipal, style = MaterialTheme.typography.bodyMedium)
        Text("Áreas: ${p.especialidades}", color = GrisAzulado, style = MaterialTheme.typography.bodySmall)
        Text("Disponibilidad: ${p.disponibilidad}", color = GrisAzulado, style = MaterialTheme.typography.bodySmall)
        BotonGradiente("Ver disponibilidad y agendar", onAgendar, Modifier.fillMaxWidth())
    }
}