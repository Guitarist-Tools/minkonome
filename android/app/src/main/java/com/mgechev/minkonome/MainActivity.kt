package com.mgechev.minkonome

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mgechev.minkonome.model.AppAppearance
import com.mgechev.minkonome.state.MetronomeViewModel
import com.mgechev.minkonome.ui.focus.FocusModeScreen
import com.mgechev.minkonome.ui.main.MainMetronomeScreen
import com.mgechev.minkonome.ui.theme.MinkonomePalette

class MainActivity : ComponentActivity() {
    private val viewModel: MetronomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.handleDeepLink(intent?.data)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = when (state.appearance) {
                AppAppearance.DARK -> true
                AppAppearance.LIGHT -> false
                AppAppearance.SYSTEM -> systemDark
            }
            val palette = MinkonomePalette(isDark = isDark)

            LaunchedEffect(isDark) {
                val style = if (isDark) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    )
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            val shouldKeepAwake = (state.isPlaying && state.keepScreenAwake) || state.isFocusModePresented
            LaunchedEffect(shouldKeepAwake) {
                if (shouldKeepAwake) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            MaterialTheme(colorScheme = if (isDark) darkColorScheme() else lightColorScheme()) {
                if (state.isFocusModePresented) {
                    FocusModeScreen(
                        state = state,
                        palette = palette,
                        onTogglePlayback = viewModel::togglePlayback,
                        onDismiss = { viewModel.setFocusModePresented(false) },
                    )
                } else {
                    MainMetronomeScreen(
                        state = state,
                        viewModel = viewModel,
                        palette = palette,
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleDeepLink(intent.data)
    }
}
