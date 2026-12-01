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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(onVolver: () -> Unit, onExito: (String) -> Unit, vm: AuthViewModel = vitairosViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    var alias by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf(Constantes.ROL_USUARIO) }
    var contactoNombre by remember { mutableStateOf("") }
    var contactoTel by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Crear cuenta", style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold, color = NavyPrincipal)
        Text("Usa datos ficticios: esta es una demostración académica.", color = GrisAzulado)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(rol == Constantes.ROL_USUARIO, { rol = Constantes.ROL_USUARIO }, label = { Text("Persona usuaria") })
            FilterChip(rol == Constantes.ROL_PROFESIONAL, { rol = Constantes.ROL_PROFESIONAL }, label = { Text("Profesional (demo)") })
        }
        OutlinedTextField(alias, { alias = it }, Modifier.fillMaxWidth(), singleLine = true,
            label = { Text("Alias o nombre de preferencia") })
        OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), singleLine = true,
            label = { Text("Correo ficticio") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        OutlinedTextField(pass, { pass = it }, Modifier.fillMaxWidth(), singleLine = true,
            label = { Text("Contraseña (mínimo 6 caracteres)") },
            visualTransformation = PasswordVisualTransformation())
        if (rol == Constantes.ROL_USUARIO) {
            Text("Persona de confianza", fontWeight = FontWeight.SemiBold, color = NavyPrincipal)
            Text("Solo se usa si activas la ayuda urgente y decides avisarle.", color = GrisAzulado,
                style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(contactoNombre, { contactoNombre = it }, Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("Nombre") })
            OutlinedTextField(contactoTel, { contactoTel = it }, Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("Teléfono (ficticio)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
        }
        s.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        BotonGradiente("Crear cuenta", {
            vm.registrar(alias, email, pass, rol, contactoNombre, contactoTel, onExito)
        }, Modifier.fillMaxWidth(), enabled = !s.cargando)
        TextButton(onClick = onVolver) { Text("Ya tengo cuenta") }
    }
}