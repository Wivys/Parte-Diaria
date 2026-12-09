package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BoletimDatabase
import com.example.data.BoletimRepository
import com.example.data.DraftStorage
import com.example.data.ThemePreferences
import com.example.ui.BoletimApp
import com.example.ui.BoletimViewModel
import com.example.ui.BoletimViewModelFactory
import com.example.ui.theme.BoletimTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = BoletimDatabase.getInstance(applicationContext)
        val repository = BoletimRepository(database.boletimDao())
        val draftStorage = DraftStorage(applicationContext)
        val viewModelFactory = BoletimViewModelFactory(repository, draftStorage)
        val themePreferences = ThemePreferences(applicationContext)

        setContent {
            val systemDark = isSystemInDarkTheme()
            val darkThemeOverride by themePreferences.darkThemeOverride
                .collectAsStateWithLifecycle(initialValue = null)
            val isDarkTheme = darkThemeOverride ?: systemDark
            val coroutineScope = rememberCoroutineScope()

            BoletimTheme(darkTheme = isDarkTheme) {
                val viewModel: BoletimViewModel = viewModel(factory = viewModelFactory)
                BoletimApp(
                    viewModel = viewModel,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = {
                        coroutineScope.launch {
                            themePreferences.setDarkTheme(!isDarkTheme)
                        }
                    }
                )
            }
        }
    }
}
