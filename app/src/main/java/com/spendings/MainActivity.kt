package com.spendings

import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.spendings.data.preferences.PreferencesRepository
import com.spendings.data.security.PinSession
import com.spendings.ui.SpendingsRoot
import com.spendings.ui.theme.SpendingsTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    @Inject lateinit var preferences: PreferencesRepository
    @Inject lateinit var pinSession: PinSession

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            val settings by preferences.settings.collectAsStateWithLifecycle(initialValue = null)
            val unlocked by pinSession.unlocked.collectAsStateWithLifecycle()
            LaunchedEffect(settings?.language) {
                settings?.language?.let(LocaleApplicator::apply)
            }
            LaunchedEffect(unlocked) {
                if (unlocked) {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }
            SpendingsTheme {
                SpendingsRoot()
            }
        }
    }
}
