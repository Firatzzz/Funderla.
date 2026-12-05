package com.funderla

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.funderla.notifications.FunderlaNotificationHelper
import com.funderla.ui.navigation.FunderlaNavGraph
import com.funderla.ui.theme.FunderlaTheme
import com.funderla.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels {
        val app = application as FunderlaApp
        AppViewModel.Factory(app.settingsDataStore, app.appDataStore)
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        FunderlaNotificationHelper.ensureChannel(applicationContext)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val isDark = state.settings.darkMode
            val isEnglish = state.settings.language.startsWith("English", ignoreCase = true)

            LaunchedEffect(Unit) {
                viewModel.notificationEvents.collect { event ->
                    FunderlaNotificationHelper.showStatusBarNotification(
                        context = applicationContext,
                        title = event.title,
                        message = event.message,
                        isEnglish = viewModel.uiState.value.settings.language.startsWith("English", ignoreCase = true)
                    )
                }
            }

            LaunchedEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
            }

            FunderlaTheme(
                darkTheme = isDark,
                language = state.settings.language
            ) {
                FunderlaNavGraph(viewModel = viewModel)
            }
        }
    }
}
