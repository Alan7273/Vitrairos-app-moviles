package com.vitairos.vitairosm.ui.screens.profile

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
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

@Composable
fun ProfileScreen(onCerrada: () -> Unit, vm: ProfileViewModel = vitairosViewModel()) {
    val u by vm.usuario.collectAsStateWithLifecycle()
    val usuario = u
    if (usuario == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    } else {
        PerfilContenido(usuario, vm, onCerrada)
    }
}

@Composable
private fun PerfilContenido(u: UsuarioEntity, vm: ProfileViewModel, onCerrada: () -> Unit) {
    val context = LocalContext.current
    var alias by remember(u.id) { mutableStateOf(u.alias) }
    var objetivo by remember(u.id) { mutableStateOf(u.objetivo) }
    var hora by remember(u.id) { mutableStateOf(u.horaRecordatorio) }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var dialogoPin by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) Recordatorios.mostrar(context, "Check-in de hoy", "Si te sirve, tómate un minuto para registrar cómo estás.")
        else mensaje = "Sin permiso de notificaciones no puedo mostrar el recordatorio."
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Constantes.AVATARES.forEach { av ->
                Box(
                    Modifier.size(46.dp).clip(CircleShape)
                        .background(if (u.avatar == av) MintSuave else FondoSecundario)
                        .border(if (u.avatar == av) 2.dp else 1.dp, if (u.avatar == av) CianTexto else AzulSuave, CircleShape)
                        .clickable { vm.guardarPerfil(alias, objetivo, av) },
                    contentAlignment = Alignment.Center
                ) { Text(av, fontSize = 22.sp) }
            }
        }
        Text(u.email, color = GrisAzulado)
        OutlinedTextField(alias, { alias = it }, Modifier.fillMaxWidth(), singleLine = true,
            label = { Text("Alias o nombre de preferencia") })
        OutlinedTextField(objetivo, { objetivo = it }, Modifier.fillMaxWidth(),
            label = { Text("Objetivo personal general") })
        BotonGradiente("Guardar perfil", {
            if (alias.isBlank()) mensaje = "El alias no puede estar vacío"
            else { vm.guardarPerfil(alias, objetivo, u.avatar); mensaje = "Perfil guardado" }
        }, Modifier.fillMaxWidth())

        HorizontalDivider()
        Text("Recordatorios (simulados)", fontWeight = FontWeight.SemiBold, color = NavyPrincipal)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(checked = u.recordatorioActivo, onCheckedChange = vm::setRecordatorio)
            Spacer(Modifier.width(8.dp))
            Text("Check-in diario de bienestar", color = NavyPrincipal)
        }
        OutlinedTextField(hora, { hora = it.take(5) }, Modifier.fillMaxWidth(), singleLine = true,
            label = { Text("Hora del recordatorio (HH:mm)") })
        OutlinedButton({ mensaje = if (vm.setHora(hora)) "Hora guardada" else "Usa el formato HH:mm, por ejemplo 20:00" },
            Modifier.fillMaxWidth()) { Text("Guardar hora") }
        OutlinedButton({
            if (Build.VERSION.SDK_INT >= 33) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            else Recordatorios.mostrar(context, "Check-in de hoy", "Si te sirve, tómate un minuto para registrar cómo estás.")
        }, Modifier.fillMaxWidth()) { Text("Probar recordatorio") }

        HorizontalDivider()
        Text("Privacidad", fontWeight = FontWeight.SemiBold, color = NavyPrincipal)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(checked = u.pinActivo, onCheckedChange = { if (it) dialogoPin = true else vm.desactivarPin() })
            Spacer(Modifier.width(8.dp))
            Text("Bloqueo con PIN de 4 dígitos", color = NavyPrincipal)
        }

        mensaje?.let { Text(it, color = CianTexto) }

        HorizontalDivider()
        Text("Ayuda y acerca de", fontWeight = FontWeight.SemiBold, color = NavyPrincipal)
        Text(Constantes.DISCLAIMER, style = MaterialTheme.typography.bodySmall, color = GrisAzulado)
        OutlinedButton({ vm.cerrarSesion(onCerrada) }, Modifier.fillMaxWidth()) { Text("Cerrar sesión") }
    }

    if (dialogoPin) {
        var pin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { dialogoPin = false },
            title = { Text("Crea tu PIN") },
            text = {
                OutlinedTextField(
                    pin, { if (it.length <= 4 && it.all(Char::isDigit)) pin = it }, singleLine = true,
                    label = { Text("4 dígitos") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                )
            },
            confirmButton = {
                TextButton({
                    if (vm.activarPin(pin)) { dialogoPin = false; mensaje = "PIN activado" }
                }) { Text("Activar") }
            },
            dismissButton = { TextButton({ dialogoPin = false }) { Text("Cancelar") } }
        )
    }
}