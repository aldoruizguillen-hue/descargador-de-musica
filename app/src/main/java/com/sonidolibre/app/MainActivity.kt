package com.sonidolibre.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.sonidolibre.app.ui.MusicAppScreen
import com.sonidolibre.app.ui.MusicViewModel
import com.sonidolibre.app.ui.theme.SonidoLibreTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MusicViewModel by viewModels()

    private val audioPermission: String
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

    private val permissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val audioGranted = results[audioPermission] == true || hasPermission(audioPermission)
        viewModel.onAudioPermissionResult(audioGranted)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val hasAudio = hasPermission(audioPermission)
        viewModel.onAudioPermissionResult(hasAudio)
        requestInitialPermissions()

        setContent {
            SonidoLibreTheme {
                MusicAppScreen(
                    viewModel = viewModel,
                    onRequestAudioPermission = {
                        permissionsLauncher.launch(arrayOf(audioPermission))
                    }
                )
            }
        }
    }

    private fun requestInitialPermissions() {
        val toRequest = mutableListOf<String>()
        if (!hasPermission(audioPermission)) {
            toRequest.add(audioPermission)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !hasPermission(Manifest.permission.POST_NOTIFICATIONS)
        ) {
            toRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (toRequest.isNotEmpty()) {
            permissionsLauncher.launch(toRequest.toTypedArray())
        }
    }

    private fun hasPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }
}
