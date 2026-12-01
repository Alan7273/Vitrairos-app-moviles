package com.vitairos.vitairosm.ui.screens.checkin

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
fun CheckInScreen(
    id: Long, onHome: () -> Unit, onCrisis: () -> Unit, onRespirar: () -> Unit, onHablar: () -> Unit,
    vm: CheckInViewModel = vitairosViewModel()
) {
    val s by vm.state.collectAsStateWithLifecycle()
    var confirmarBorrado by remember { mutableStateOf(false) }

    LaunchedEffect(id) { vm.iniciar(id) }
    LaunchedEffect(s.crisis) { if (s.crisis) { vm.consumirCrisis(); onCrisis() } }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (s.guardado) {
            Text("Gracias por registrarlo", style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold, color = NavyPrincipal)
            Text("Si te sirve, puedes elegir un pequeño paso para ahora.", color = GrisAzulado)
            BotonGradiente("Respiración guiada de 1 minuto", onRespirar, Modifier.fillMaxWidth())
            OutlinedButton(onHablar, Modifier.fillMaxWidth()) { Text("Hablar con VITAIROS-M") }
            TextButton(onClick = onHome) { Text("Volver al inicio") }
        } else {
            Text("¿Cómo te sientes ahora?", style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold, color = NavyPrincipal)
            Text("Es un registro personal de cómo dices sentirte, no un puntaje clínico.", color = GrisAzulado)
            AnimoSelector(s.animo, vm::setAnimo)

            Text("Contexto (opcional, recomendado)", fontWeight = FontWeight.SemiBold, color = NavyPrincipal)
            ChipsFila(Constantes.CATEGORIAS, setOfNotNull(s.categoria), vm::setCategoria)

            Text("Emociones (opcional)", fontWeight = FontWeight.SemiBold, color = NavyPrincipal)
            ChipsFila(Constantes.ETIQUETAS, s.etiquetas, vm::toggleEtiqueta)

            Text("Nivel de energía (opcional)", fontWeight = FontWeight.SemiBold, color = NavyPrincipal)
            ChipsFila((1..5).map { it.toString() }, setOfNotNull(s.energia?.toString())) { vm.setEnergia(it.toInt()) }

            OutlinedTextField(s.nota, vm::setNota, Modifier.fillMaxWidth(), minLines = 3,
                label = { Text("Nota personal (opcional)") })
            OutlinedTextField(s.actividad, vm::setActividad, Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("Actividad o situación (opcional)") })

            s.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            BotonGradiente(
                if (s.editandoId != null) "Guardar cambios" else "Guardar check-in",
                vm::guardar, Modifier.fillMaxWidth()
            )
            if (s.editandoId != null) {
                OutlinedButton({ confirmarBorrado = true }, Modifier.fillMaxWidth()) { Text("Eliminar registro") }
            }
            Text("VITAIROS-M no realiza diagnósticos ni reemplaza a un profesional de salud.",
                style = MaterialTheme.typography.bodySmall, color = GrisAzulado)
        }
    }

    if (confirmarBorrado) {
        AlertDialog(
            onDismissRequest = { confirmarBorrado = false },
            title = { Text("¿Eliminar este registro?") },
            text = { Text("Esta acción no se puede deshacer.") },
            confirmButton = { TextButton({ confirmarBorrado = false; vm.eliminar(onHome) }) { Text("Eliminar") } },
            dismissButton = { TextButton({ confirmarBorrado = false }) { Text("Cancelar") } }
        )
    }
}