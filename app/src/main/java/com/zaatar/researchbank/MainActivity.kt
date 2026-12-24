package com.zaatar.researchbank

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import com.zaatar.researchbank.data.SessionVault
import com.zaatar.researchbank.data.UserSession
import com.zaatar.researchbank.data.VaultFactory
import com.zaatar.researchbank.ui.HomeScreen
import com.zaatar.researchbank.ui.LoginScreen
import com.zaatar.researchbank.ui.ZaatarTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            ZaatarTheme {
                ZaatarRoot()
            }
        }
    }
}

@Composable
private fun ZaatarRoot() {
    val context = LocalView.current.context
    val vault: SessionVault = remember { VaultFactory.create(context) }
    var session by remember { mutableStateOf<UserSession?>(vault.loadSession()) }
    var loading by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val view = LocalView.current

    SideEffect {
        val activity = view.context as? Activity
        if (activity != null) {
            val controller = WindowCompat.getInsetsController(activity.window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = session != null
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Surface(modifier = Modifier.fillMaxSize(), color = com.zaatar.researchbank.ui.Forest) {
            if (session == null) {
                LoginScreen(
                    loading = loading,
                    serverError = loginError,
                    onLogin = { username, password ->
                        if (!loading) {
                            loading = true
                            loginError = null
                            scope.launch {
                                // Brief, local-only handshake for a composed transition. No network.
                                delay(650)
                                val saved = runCatching {
                                    vault.saveLogin(username, password)
                                    vault.loadSession()
                                }.getOrNull()
                                if (saved == null) {
                                    loginError = "تعذّر بدء الجلسة المحلية. أعد المحاولة."
                                } else {
                                    session = saved
                                }
                                loading = false
                            }
                        }
                    }
                )
            } else {
                HomeScreen(
                    session = session!!,
                    onLogout = {
                        runCatching { vault.clear() }
                        session = null
                        loginError = null
                    }
                )
            }
        }
    }
}
