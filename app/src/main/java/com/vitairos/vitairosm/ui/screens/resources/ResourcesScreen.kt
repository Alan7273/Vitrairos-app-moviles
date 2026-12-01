package com.vitairos.vitairosm.ui.screens.resources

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResourcesScreen(vm: ResourcesViewModel = vitairosViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    LazyColumn(
        Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    s.query, vm::setQuery, Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text("Buscar recursos") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) }
                )
                ChipsFila(s.categorias, setOfNotNull(s.categoria), vm::setCategoria)
                FilterChip(selected = s.soloFav, onClick = vm::toggleSoloFav, label = { Text("Solo favoritos") })
                Text("Contenido breve y educativo, no terapéutico.", color = GrisAzulado,
                    style = MaterialTheme.typography.bodySmall)
            }
        }
        if (s.lista.isEmpty()) item { Text("No encontramos recursos con esos filtros.", color = GrisAzulado) }
        items(s.lista, key = { it.id }) { r -> RecursoCard(r) { vm.toggleFavorito(r) } }
    }
}

@Composable
private fun RecursoCard(r: RecursoEntity, onFavorito: () -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    TarjetaBlanca(Modifier.fillMaxWidth(), onClick = { abierto = !abierto }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(r.titulo, fontWeight = FontWeight.SemiBold, color = NavyPrincipal)
                Text("${r.categoria} · ${r.minutosLectura} min", style = MaterialTheme.typography.labelMedium, color = CianTexto)
            }
            IconButton(onClick = onFavorito) {
                Icon(
                    if (r.favorito) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (r.favorito) "Quitar de favoritos" else "Marcar como favorito",
                    tint = CianTexto
                )
            }
        }
        if (abierto) {
            Text(r.contenido, color = NavyPrincipal)
            Text("Fuente: ${r.fuente}", style = MaterialTheme.typography.labelSmall, color = GrisAzulado)
        }
    }
}