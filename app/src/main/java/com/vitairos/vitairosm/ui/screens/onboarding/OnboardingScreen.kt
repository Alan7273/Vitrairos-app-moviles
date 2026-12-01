package com.vitairos.vitairosm.ui.screens.onboarding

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
fun OnboardingScreen(onListo: () -> Unit, vm: OnboardingViewModel = vitairosViewModel()) {
    var acepto by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painterResource(R.drawable.logo_vitairos),
            contentDescription = "VITAIROS-M, salud mental digital",
            modifier = Modifier.fillMaxWidth(0.8f), contentScale = ContentScale.Fit
        )
        Text(
            "Que pedir ayuda no signifique empezar de cero.",
            style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
            color = NavyPrincipal, textAlign = TextAlign.Center
        )
        Punto("Orienta y acompaña con acciones generales de autocuidado.")
        Punto("No diagnostica, no prescribe tratamientos, no entrega terapia y no reemplaza a un profesional.")
        Punto("Tus registros se guardan en este teléfono. Solo se comparte información si tú lo autorizas.")
        Punto("Si necesitas ayuda urgente, tendrás el botón «Ayuda urgente» siempre a mano.")
        TarjetaBlanca(Modifier.fillMaxWidth()) {
            Text(Constantes.DISCLAIMER, style = MaterialTheme.typography.bodySmall, color = GrisAzulado)
        }
        Row(
            Modifier.fillMaxWidth().clickable { acepto = !acepto },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = acepto, onCheckedChange = { acepto = it })
            Text("Entiendo estos límites y acepto continuar.", color = NavyPrincipal)
        }
        BotonGradiente("Comenzar", onClick = { vm.aceptar(onListo) }, modifier = Modifier.fillMaxWidth(), enabled = acepto)
    }
}