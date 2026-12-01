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
fun LoginScreen(onRegistro: () -> Unit, onExito: (String) -> Unit, vm: AuthViewModel = vitairosViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var ver by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painterResource(R.drawable.logo_vitairos),
            contentDescription = "VITAIROS-M, salud mental digital",
            modifier = Modifier.fillMaxWidth(0.7f), contentScale = ContentScale.Fit
        )
        Text("Inicia sesión", style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold, color = NavyPrincipal)
        OutlinedTextField(
            email, { email = it }, Modifier.fillMaxWidth(), singleLine = true,
            label = { Text("Correo (simulado)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        OutlinedTextField(
            pass, { pass = it }, Modifier.fillMaxWidth(), singleLine = true,
            label = { Text("Contraseña") },
            visualTransformation = if (ver) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = { TextButton(onClick = { ver = !ver }) { Text(if (ver) "Ocultar" else "Ver") } }
        )
        s.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        BotonGradiente("Ingresar", { vm.login(email, pass, onExito) }, Modifier.fillMaxWidth(), enabled = !s.cargando)
        OutlinedButton({ vm.loginDemo(false, onExito) }, Modifier.fillMaxWidth()) { Text("Ingresar como Usuario Demo") }
        OutlinedButton({ vm.loginDemo(true, onExito) }, Modifier.fillMaxWidth()) { Text("Ingresar como Profesional Demo") }
        TextButton(onClick = onRegistro) { Text("Crear cuenta") }
        Text(Constantes.DISCLAIMER, style = MaterialTheme.typography.bodySmall, color = GrisAzulado)
    }
}