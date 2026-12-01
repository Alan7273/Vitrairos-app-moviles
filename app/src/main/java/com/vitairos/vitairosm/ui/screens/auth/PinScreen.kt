package com.vitairos.vitairosm.ui.screens.auth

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
fun PinScreen(onExito: (String) -> Unit, onSalir: () -> Unit, vm: PinViewModel = vitairosViewModel()) {
    val error by vm.error.collectAsStateWithLifecycle()
    var pin by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Filled.Lock, contentDescription = null, tint = CianTexto, modifier = Modifier.size(48.dp))
        Text("Ingresa tu PIN", style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold, color = NavyPrincipal)
        Text("Protege tus notas y registros si el teléfono es compartido.", color = GrisAzulado, textAlign = TextAlign.Center)
        OutlinedTextField(
            pin, { if (it.length <= 4 && it.all(Char::isDigit)) pin = it }, singleLine = true,
            label = { Text("PIN de 4 dígitos") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        BotonGradiente("Desbloquear", { vm.verificar(pin, onExito) }, Modifier.fillMaxWidth(), enabled = pin.length == 4)
        TextButton(onClick = { vm.cerrarSesion(onSalir) }) { Text("Cerrar sesión") }
    }
}