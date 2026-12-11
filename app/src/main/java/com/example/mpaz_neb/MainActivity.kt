package com.example.mpaz_neb

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.example.mpaz_neb.navigation.AppNavigation
import com.example.mpaz_neb.ui.theme.MPAZ_NEBTheme
import com.example.mpaz_neb.viewmodel.SesionUsuarioViewModel

class MainActivity : ComponentActivity() {

    // ViewModel compartido con la sesión del equipo pedagógico (ligado a la Activity)
    private val sesionUsuarioViewModel: SesionUsuarioViewModel by viewModels { SesionUsuarioViewModel.Factory }

    // Permiso de red local (Android 17+): sin él no se llega a los microservicios del computador
    private val pedirRedLocal =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) solicitarPermisoRedLocal()
        setContent {
            MPAZ_NEBTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        navController = rememberNavController(),
                        sesionUsuarioViewModel = sesionUsuarioViewModel
                    )
                }
            }
        }
    }

    /** Pide el permiso solo en Android 17 o superior y solo si todavía no está concedido. */
    private fun solicitarPermisoRedLocal() {
        if (Build.VERSION.SDK_INT < ANDROID_17) return
        val concedido = ContextCompat.checkSelfPermission(this, PERMISO_RED_LOCAL) ==
                PackageManager.PERMISSION_GRANTED
        if (!concedido) pedirRedLocal.launch(PERMISO_RED_LOCAL)
    }

    private companion object {
        const val ANDROID_17 = 37
        const val PERMISO_RED_LOCAL = "android.permission.ACCESS_LOCAL_NETWORK"
    }
}
