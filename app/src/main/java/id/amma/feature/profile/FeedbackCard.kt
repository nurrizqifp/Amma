package id.amma.feature.profile

import id.amma.core.locale.tr

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import id.amma.core.designsystem.SectionCard
import id.amma.data.local.FeedbackSettings
import kotlin.math.roundToInt

internal val LocalFeedbackSettings = staticCompositionLocalOf<FeedbackSettings?> { null }

@Composable
internal fun FeedbackCard() {
    val settings = LocalFeedbackSettings.current ?: return
    val options by settings.options.collectAsState()
    var level by remember(options.volume) { mutableFloatStateOf(options.volume) }
    SectionCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(tr("Suara & gerakan"), style = MaterialTheme.typography.titleLarge)
            Option(tr("Efek suara"), options.sound, settings::soundOn)
            if (options.sound) {
                Text(tr("Volume efek  {0}%", (level * 100).roundToInt()))
                Slider(value = level, onValueChange = { level = it },
                    modifier = Modifier.semantics { contentDescription = tr("Volume efek suara") },
                    onValueChangeFinished = { settings.setVolume(level) })
            }
            Option(tr("Getaran"), options.haptics, settings::hapticsOn)
            Option(tr("Kurangi animasi"), options.reduceMotion, settings::reduceMotion)
        }
    }
}

@Composable
private fun Option(label: String, checked: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
        .toggleable(checked, role = Role.Switch, onValueChange = change),
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
}
