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

@Composable
fun ChatScreen(
    onCrisis: () -> Unit, onRespirar: () -> Unit, onRecursos: () -> Unit,
    onProfesionales: () -> Unit, onCheckIn: () -> Unit, onHome: () -> Unit,
    vm: ChatViewModel = vitairosViewModel()
) {
    val s by vm.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    var texto by remember { mutableStateOf("") }

    LaunchedEffect(s.mensajes.size) { listState.animateScrollToItem(s.mensajes.size) }
    LaunchedEffect(s.crisis) { if (s.crisis) { vm.consumirCrisis(); onCrisis() } }

    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState, modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(s.mensajes) { m -> Burbuja(m) }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (s.nodo.opciones.isNotEmpty()) ChipsOpciones(s.nodo.opciones) { vm.elegir(it) }
                    s.nodo.proximoPaso?.let { paso ->
                        TarjetaBlanca(Modifier.fillMaxWidth()) {
                            Text("Tu próximo paso", fontWeight = FontWeight.Bold, color = NavyPrincipal)
                            Text(paso.explicacion, color = GrisAzulado)
                            BotonGradiente(paso.boton, {
                                when (paso.accion) {
                                    AccionPaso.RESPIRAR -> onRespirar()
                                    AccionPaso.RECURSOS -> onRecursos()
                                    AccionPaso.PROFESIONALES -> onProfesionales()
                                    AccionPaso.CHECKIN -> onCheckIn()
                                }
                            }, Modifier.fillMaxWidth())
                            TextButton(onClick = { vm.reiniciar(); onHome() }) { Text("Guardar para después") }
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().imePadding().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                texto, { texto = it }, Modifier.weight(1f), maxLines = 3,
                placeholder = { Text("Escribe aquí si lo prefieres…") }
            )
            IconButton(onClick = { vm.enviarTexto(texto); texto = "" }) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar", tint = CianTexto)
            }
        }
    }

    if (s.mostrarLimites) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Antes de comenzar") },
            text = { Text(Constantes.DISCLAIMER) },
            confirmButton = { TextButton(onClick = vm::aceptarLimites) { Text("Entiendo") } }
        )
    }
}

@Composable
private fun Burbuja(m: ChatMessage) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (m.esUsuario) Arrangement.End else Arrangement.Start) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (m.esUsuario) MintSuave else FondoSecundario,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Text(m.texto, Modifier.padding(12.dp), color = NavyPrincipal)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ChipsOpciones(opciones: List<Opcion>, onElegir: (Opcion) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        opciones.forEach { op -> AssistChip(onClick = { onElegir(op) }, label = { Text(op.label) }) }
    }
}