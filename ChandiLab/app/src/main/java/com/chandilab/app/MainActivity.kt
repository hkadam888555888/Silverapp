package com.chandilab.app

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chandilab.app.ui.components.LocalEarconsEnabled
import com.chandilab.app.ui.navigation.AppNavigation
import com.chandilab.app.ui.screens.PinLockScreen
import com.chandilab.app.ui.theme.ChandiLabTheme
import com.chandilab.app.ui.viewmodel.MainViewModel
import com.chandilab.app.ui.viewmodel.SimpleViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as ChandiLabApp).container

        setContent {
            val mainViewModel: MainViewModel = viewModel(
                factory = SimpleViewModelFactory { MainViewModel(appContainer) }
            )
            val settings by mainViewModel.settings.collectAsStateWithLifecycle()
            var isUnlocked by rememberSaveable { mutableStateOf(false) }

            LaunchedEffect(settings.isDarkTheme) {
                val style = if (settings.isDarkTheme) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            LaunchedEffect(settings.pinEnabled, settings.pinHash) {
                if (!settings.pinEnabled || settings.pinHash.isBlank()) {
                    isUnlocked = true
                }
            }

            ChandiLabTheme(darkTheme = settings.isDarkTheme) {
                CompositionLocalProvider(LocalEarconsEnabled provides settings.earconsEnabled) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        if (settings.pinEnabled && settings.pinHash.isNotBlank() && !isUnlocked) {
                            PinLockScreen(
                                labName = settings.labName,
                                onVerifyPin = { entered ->
                                    appContainer.settingsStore.verifyPin(entered, settings.pinSalt, settings.pinHash)
                                },
                                onUnlocked = { isUnlocked = true }
                            )
                        } else {
                            AppNavigation(
                                mainViewModel = mainViewModel,
                                container = appContainer
                            )
                        }
                    }
                }
            }
        }
    }
}
