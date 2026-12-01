package com.vitairos.vitairosm.ui.screens.chat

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
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import kotlinx.coroutines.delay

@Composable
fun RespiracionScreen(onTerminar: () -> Unit) {
    val fases = listOf("Inhala" to 4, "Sostén" to 4, "Exhala" to 6)
    var corriendo by remember { mutableStateOf(false) }
    var fase by remember { mutableIntStateOf(0) }
    var restante by remember { mutableIntStateOf(fases[0].second) }
    var ciclos by remember { mutableIntStateOf(0) }

    LaunchedEffect(corriendo) {
        if (corriendo) {
            while (true) {
                delay(1000)
                if (restante > 1) {
                    restante--
                } else {
                    fase = (fase + 1) % fases.size
                    if (fase == 0) ciclos++
                    restante = fases[fase].second
                }
            }
        }
    }

    val escala by animateFloatAsState(
        targetValue = if (!corriendo) 0.6f else if (fase == 2) 0.6f else 1f,
        animationSpec = tween(durationMillis = when (fase) { 0 -> 4000; 2 -> 6000; else -> 300 }),
        label = "respiracion"
    )

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(230.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(200.dp).scale(escala).clip(CircleShape).background(GradientePrincipal))
            Text("$restante", style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold, color = NavyPrincipal)
        }
        Text(if (corriendo) fases[fase].first else "Cuando quieras, comenzamos",
            style = MaterialTheme.typography.headlineSmall, color = NavyPrincipal)
        Text("Ciclos completados: $ciclos", color = GrisAzulado)
        BotonGradiente(if (corriendo) "Pausar" else "Iniciar", { corriendo = !corriendo }, Modifier.fillMaxWidth())
        TextButton(onClick = onTerminar) { Text("Terminar") }
        Text("Si te sientes mareado/a, vuelve a respirar con normalidad.",
            style = MaterialTheme.typography.bodySmall, color = GrisAzulado, textAlign = TextAlign.Center)
    }
}