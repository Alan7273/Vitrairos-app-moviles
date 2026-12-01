package com.vitairos.vitairosm.ui.components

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role

val GradientePrincipal = Brush.horizontalGradient(listOf(VerdeContinuidad, CianConexion, AzulDigital))

@Composable
fun BotonGradiente(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val fondo: Brush = if (enabled) GradientePrincipal else SolidColor(Color(0xFFD5DEE4))
    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(fondo)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(texto, color = NavyPrincipal, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TarjetaBlanca(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colores = CardDefaults.cardColors(containerColor = BlancoBase)
    val borde = BorderStroke(1.dp, AzulSuave)
    val interior: @Composable ColumnScope.() -> Unit = {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
    if (onClick != null) Card(onClick = onClick, modifier = modifier, colors = colores, border = borde, content = interior)
    else Card(modifier = modifier, colors = colores, border = borde, content = interior)
}

@Composable
fun BotonAyuda(onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Icon(Icons.Filled.Phone, contentDescription = null, tint = CianTexto, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Ayuda urgente", color = CianTexto, fontWeight = FontWeight.SemiBold)
    }
}

object Animo {
    private val etiquetas = listOf("Muy bajo", "Bajo", "Neutral", "Bien", "Muy bien")
    fun etiqueta(n: Int): String = etiquetas.getOrElse(n - 1) { "" }
    fun icono(n: Int): ImageVector = when (n) {
        1 -> Icons.Outlined.SentimentVeryDissatisfied
        2 -> Icons.Outlined.SentimentDissatisfied
        3 -> Icons.Outlined.SentimentNeutral
        4 -> Icons.Outlined.SentimentSatisfied
        else -> Icons.Outlined.SentimentVerySatisfied
    }
}

@Composable
fun AnimoSelector(valor: Int, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (n in 1..5) {
            val sel = valor == n
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (sel) MintSuave else FondoSecundario)
                    .border(if (sel) 2.dp else 1.dp, if (sel) CianTexto else AzulSuave, RoundedCornerShape(16.dp))
                    .clickable(role = Role.RadioButton) { onChange(n) }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Animo.icono(n), contentDescription = Animo.etiqueta(n),
                    tint = if (sel) CianTexto else GrisAzulado, modifier = Modifier.size(30.dp))
                Text(Animo.etiqueta(n), style = MaterialTheme.typography.labelSmall,
                    color = NavyPrincipal, textAlign = TextAlign.Center)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChipsFila(opciones: List<String>, seleccion: Set<String>, onToggle: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        opciones.forEach { op ->
            FilterChip(selected = op in seleccion, onClick = { onToggle(op) }, label = { Text(op) })
        }
    }
}

@Composable
fun Punto(texto: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(Icons.Filled.Check, contentDescription = null, tint = VerdeContinuidad, modifier = Modifier.size(20.dp))
        Text(texto, color = GrisAzulado, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun EstadoCita(estado: String) {
    val (icono, texto) = when (estado) {
        Constantes.ESTADO_CONFIRMADA -> Icons.Filled.CheckCircle to "Confirmada"
        Constantes.ESTADO_REPROGRAMADA -> Icons.Filled.Refresh to "Reprogramada"
        Constantes.ESTADO_CANCELADA -> Icons.Filled.Cancel to "Cancelada"
        Constantes.ESTADO_REALIZADA -> Icons.Filled.Done to "Realizada"
        else -> Icons.Filled.Schedule to "Solicitada"
    }
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(AzulSuave).padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icono, contentDescription = null, tint = CianTexto, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(texto, style = MaterialTheme.typography.labelMedium, color = NavyPrincipal)
    }
}

@Composable
fun Atajo(texto: String, icono: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TarjetaBlanca(modifier = modifier, onClick = onClick) {
        Icon(icono, contentDescription = null, tint = CianTexto)
        Text(texto, style = MaterialTheme.typography.labelLarge, color = NavyPrincipal)
    }
}