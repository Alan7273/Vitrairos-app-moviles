package com.vitairos.vitairosm.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object Acciones {
    fun marcar(context: Context, numero: String) =
        abrir(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:$numero")))

    fun sms(context: Context, numero: String, mensaje: String) =
        abrir(context, Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$numero")).putExtra("sms_body", mensaje))

    private fun abrir(context: Context, intent: Intent) {
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "No se pudo abrir la aplicación necesaria", Toast.LENGTH_SHORT).show()
        }
    }
}