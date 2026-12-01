package com.vitairos.vitairosm.ui.screens.crisis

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
fun CrisisScreen(onVolver: () -> Unit, onProfesionales: () -> Unit, vm: CrisisViewModel = vitairosViewModel()) {
    val contacto by vm.contacto.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Estoy contigo en este momento", style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold, color = NavyPrincipal)
        Text(
            "Gracias por contarlo. Lo que sientes importa. Si existe riesgo inmediato o una emergencia, " +
                    "busca ayuda presencial ahora y comunícate con alguno de estos canales oficiales:",
            color = NavyPrincipal
        )
        BotonGradiente("Fono Prevención del Suicidio (*4141)", { Acciones.marcar(context, Constantes.FONO_PREVENCION) }, Modifier.fillMaxWidth())
        BotonGradiente("Salud Responde (600 360 7777)", { Acciones.marcar(context, Constantes.SALUD_RESPONDE) }, Modifier.fillMaxWidth())
        BotonGradiente("Emergencias de salud SAMU (131)", { Acciones.marcar(context, Constantes.EMERGENCIAS) }, Modifier.fillMaxWidth())

        contacto?.let { c ->
            if (c.telefono.isNotBlank()) {
                OutlinedButton(
                    onClick = {
                        Acciones.sms(context, c.telefono,
                            "Hola, estoy pasando un momento difícil y me gustaría hablar contigo. ¿Puedes llamarme cuando puedas?")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Avisar a ${c.nombre.ifBlank { "mi persona de confianza" }}") }
            }
        }
        OutlinedButton(onClick = onProfesionales, modifier = Modifier.fillMaxWidth()) { Text("Ver profesionales disponibles") }
        TextButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
        Text(
            "VITAIROS-M no reemplaza la atención profesional. Los números y canales oficiales deben verificarse antes de cualquier despliegue real.",
            style = MaterialTheme.typography.bodySmall, color = GrisAzulado
        )
    }
}