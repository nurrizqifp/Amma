package id.amma.core.locale

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.amma.core.designsystem.*

val LocalLanguageChange = staticCompositionLocalOf<(String) -> Unit> { {} }

@Composable
fun LanguageIcon() {
    var show by remember { mutableStateOf(false) }
    val change = LocalLanguageChange.current
    AmmaIconButton(AmmaIcons.Globe, tr("Pilih bahasa"), onClick = { show = true }, size = 48.dp)
    if (show) LanguageDialog(onDismiss = { show = false }, onSelect = { code ->
        show = false
        change(code)
    })
}

@Composable
fun LanguageDialog(onDismiss: () -> Unit, onSelect: (String) -> Unit, required: Boolean = false) {
    AlertDialog(
        onDismissRequest = { if (!required) onDismiss() },
        title = { Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(AmmaIcons.Globe, contentDescription = tr("Bahasa"), tint = AmmaPrimary)
            Text(tr("Bahasa"))
        } },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLocale.languages.forEach { (code, name) ->
                    SectionCard(Modifier.fillMaxWidth(), onClick = {
                        onSelect(code)
                    }, borderColor = if (code == AppLocale.code) AmmaPrimary else AmmaOutline) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(name, style = MaterialTheme.typography.titleMedium)
                            if (code == AppLocale.code) Icon(AmmaIcons.Check, null, tint = AmmaSuccess)
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (!required) AmmaIconButton(AmmaIcons.Close, tr("Tutup"), onClick = onDismiss)
        }
    )
}
