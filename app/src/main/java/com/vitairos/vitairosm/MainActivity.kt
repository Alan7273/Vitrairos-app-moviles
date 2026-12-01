package com.vitairos.vitairosm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.vitairos.vitairosm.ui.navigation.AppRoot
import com.vitairos.vitairosm.ui.theme.VitairosMTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VitairosMTheme { AppRoot() }
        }
    }
}