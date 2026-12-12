package dev.caraalink.ui

import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import dev.caraalink.ui.theme.Dash
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import dev.caraalink.BuildConfig
import dev.caraalink.R

// GPL-3.0: the licence and the notices of the work this is built on (NOTICE.md).
private const val NOTICE_URL = "https://github.com/em07amed/Drive-Bridge/blob/main/NOTICE.md"

@Composable
fun AboutScreen(onBack: () -> Unit) {
    SubScreen(stringResource(R.string.settings_about), onBack) {
        Column(Modifier.padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(24.dp))
            Box(
                Modifier.size(72.dp).background(Dash.GlowTeal, RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(R.drawable.ic_stat_bridge),
                    contentDescription = null,
                    tint = Dash.Teal,
                    modifier = Modifier.size(42.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium, color = Dash.Text)
            Text("${buildLabel()} · ${BuildConfig.GIT_SHA}", style = MaterialTheme.typography.bodyLarge, color = Dash.Muted)
            Spacer(Modifier.height(20.dp))
            Text(stringResource(R.string.made_by), style = MaterialTheme.typography.titleMedium, color = Dash.Teal)
            Spacer(Modifier.height(32.dp))
            // GPL-3.0 asks the app to show its licence notice; kept to one small line.
            val uriHandler = LocalUriHandler.current
            Text(
                stringResource(R.string.about_license),
                style = MaterialTheme.typography.bodySmall,
                color = Dash.Muted,
                modifier = Modifier.clickable { runCatching { uriHandler.openUri(NOTICE_URL) } }.padding(vertical = 6.dp),
            )
        }
    }
}
