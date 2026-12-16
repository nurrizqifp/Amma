package id.amma

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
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
            AmmaTheme {
                AmmaApp(container = container)
            }
        }
    }

    override fun onStop() {
        container.audioPlayer.stop()
        super.onStop()
    }

    override fun onDestroy() {
        container.audioPlayer.stop()
        super.onDestroy()
    }
}
