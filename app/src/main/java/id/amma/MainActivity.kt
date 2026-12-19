package id.amma

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import id.amma.core.locale.LanguageDialog
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import id.amma.core.locale.AppLocale
import id.amma.core.locale.LocalLanguageChange
import androidx.activity.enableEdgeToEdge
import id.amma.app.AmmaApp
import id.amma.app.AmmaApplication
import id.amma.core.designsystem.AmmaTheme

class MainActivity : ComponentActivity() {
    private val container by lazy { (application as AmmaApplication).container }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
        )
        setContent {
            var needsLanguage by remember { mutableStateOf(!AppLocale.hasSelection) }
            var recreating by remember { mutableStateOf(false) }
            val chooseLanguage: (String) -> Unit = { code ->
                if (!recreating) {
                    if ((application as AmmaApplication).changeLanguage(code)) {
                        recreating = true
                        recreate()
                    } else {
                        needsLanguage = false
                    }
                }
            }
            CompositionLocalProvider(
                LocalLayoutDirection provides if (AppLocale.code == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr,
                LocalLanguageChange provides chooseLanguage,
            ) {
                AmmaTheme {
                    AmmaApp(container = container, allowOnboarding = !needsLanguage && !recreating)
                    if (needsLanguage) LanguageDialog(onDismiss = {}, onSelect = chooseLanguage, required = true)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        container.feedback.start()
    }

    override fun onStop() {
        container.audioCoordinator.onAppBackground()
        container.feedback.release()
        container.audioPlayer.stop()
        super.onStop()
    }

    override fun onDestroy() {
        container.audioPlayer.stop()
        super.onDestroy()
    }
}
