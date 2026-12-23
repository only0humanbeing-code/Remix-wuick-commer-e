package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.QuickKartDatabase
import com.example.data.remote.FirestoreOrderHistoryRepository
import com.example.data.repository.RoomQuickCommerceRepository
import com.example.ui.QuickKartApp
import com.example.ui.theme.QuickKartTheme
import com.example.util.ThemePreferenceStore
import com.example.util.configureAppCheck
import com.example.viewmodel.QuickKartViewModel
import com.example.viewmodel.QuickKartViewModelFactory
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        val initialDarkMode = ThemePreferenceStore.isDarkModeEnabled(applicationContext)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = if (initialDarkMode) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            }
        )

        val db = QuickKartDatabase.getInstance(applicationContext)
        val repository = RoomQuickCommerceRepository(db)
        val cloudOrderHistoryRepository = runCatching {
            if (FirebaseApp.getApps(applicationContext).isNotEmpty()) {
                val databaseId = applicationContext.getString(R.string.firestore_database_id)
                FirestoreOrderHistoryRepository(FirebaseFirestore.getInstance(databaseId))
            } else {
                null
            }
        }.getOrNull()
        val factory = QuickKartViewModelFactory(repository, cloudOrderHistoryRepository)

        setContent {
            var isDarkTheme by remember { mutableStateOf(initialDarkMode) }

            DisposableEffect(isDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
                    navigationBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                )
                onDispose {}
            }

            QuickKartTheme(darkTheme = isDarkTheme) {
                val vm: QuickKartViewModel = viewModel(factory = factory)
                QuickKartApp(
                    viewModel = vm,
                    isDarkTheme = isDarkTheme,
                    onToggleDarkTheme = { enabled ->
                        isDarkTheme = enabled
                        ThemePreferenceStore.setDarkModeEnabled(applicationContext, enabled)
                    }
                )
            }
        }
    }
}
