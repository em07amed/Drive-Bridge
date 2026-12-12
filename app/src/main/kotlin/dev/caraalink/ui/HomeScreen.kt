package dev.caraalink.ui

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import dev.caraalink.R
import dev.caraalink.aa.AndroidAutoServer
import dev.caraalink.connection.CarLink
import dev.caraalink.connection.ConnectionSnapshot
import dev.caraalink.connection.ConnectionStateHolder
import dev.caraalink.connection.WirelessPhase
import dev.caraalink.diagnostics.DiagnosticLogger
import dev.caraalink.service.UsbLinkForegroundService
import dev.caraalink.settings.AppSettings
import dev.caraalink.ui.theme.Dash
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val SERVER_POLL_MS = 2_000L

/** True while the screen is resumed: polls the head unit server every 2 s. */
@Composable
fun rememberServerRunning(): Boolean {
    var running by remember { mutableStateOf(false) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                running = withContext(Dispatchers.IO) { AndroidAutoServer.isRunning() }
                delay(SERVER_POLL_MS)
            }
        }
    }
    return running
}

@Composable
private fun rememberConnection(): ConnectionSnapshot {
    var snapshot by remember { mutableStateOf(ConnectionStateHolder.snapshot) }
    DisposableEffect(Unit) {
        val main = Handler(Looper.getMainLooper())
        val listener: (ConnectionSnapshot) -> Unit = { s -> main.post { snapshot = s } }
        ConnectionStateHolder.addListener(listener)
        onDispose { ConnectionStateHolder.removeListener(listener) }
    }
    return snapshot
}

/** The wordmark on screens without the settings gear. */
@Composable
fun BrandBar(modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = 24.dp, vertical = 18.dp)) {
        Text(
            stringResource(R.string.app_name).uppercase(),
            color = Dash.Teal,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.5.sp,
        )
        Byline()
    }
}

/** Starts the wireless search: the remembered car, or [address] when the driver picked one. */
fun startWireless(context: Context, address: String? = null, name: String? = null) {
    val intent = Intent(context, UsbLinkForegroundService::class.java).setAction(UsbLinkForegroundService.ACTION_START_WIRELESS)
    if (address != null) intent.putExtra(UsbLinkForegroundService.EXTRA_CAR_ADDRESS, address).putExtra(UsbLinkForegroundService.EXTRA_CAR_NAME, name)
    context.startForegroundService(intent)
}

private fun retryWireless(context: Context, connection: ConnectionSnapshot) {
    val car = carToRetry(connection, AppSettings.wirelessCar(context))
    startWireless(context, car?.address, car?.name)
}

private fun stopLink(context: Context) {
    context.startService(Intent(context, UsbLinkForegroundService::class.java).setAction(UsbLinkForegroundService.ACTION_STOP))
}

@Composable
fun HomeScreen(onOpenSettings: () -> Unit, onOpenNearby: () -> Unit) {
    val context = LocalContext.current
    val serverRunning = rememberServerRunning()
    val connection = rememberConnection()
    val carConnected = connection.phase.isCarConnected()
    val state = homeState(serverRunning, carConnected, connection.wireless)
    val searchName = carToRetry(connection, AppSettings.wirelessCar(context))?.name
    val carName = connection.carName ?: searchName ?: stringResource(R.string.state_connected)
    // Bumped each time the screen comes back, so the car cards re-read trips and settings.
    var refresh by remember { mutableStateOf(0) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) { lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { refresh++ } }
    val alert = state == HomeState.NEEDS_TAP || state == HomeState.NOT_FOUND || state == HomeState.WIFI_OFF

    val alertColor = if (alert) Dash.Amber else Dash.Teal
    val licence = remember(refresh) { AppSettings.license(context) }
    val hour = remember(refresh) { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }

    Column(Modifier.fillMaxSize().background(Dash.Background).statusBarsPadding()) {
        // Greeting, name and settings.
        Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 10.dp, top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(if (hour in 4..15) R.string.greet_morning else R.string.greet_evening), color = Dash.Muted, fontSize = 13.sp)
                Text(stringResource(R.string.app_name), color = Dash.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Byline()
            }
            androidx.compose.material3.IconButton(onClick = onOpenSettings) {
                Icon(androidx.compose.material.icons.Icons.Rounded.Settings, contentDescription = stringResource(R.string.settings), tint = Dash.Teal)
            }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Spacer(Modifier.height(2.dp))
            val openCar = { context.startActivity(Intent(context, MyCarActivity::class.java)) }
            if (licence != null) LicenceCard(licence, big = false, onClick = openCar) else ScanPrompt { startLicenceScan(context) }
            val title = when (state) {
                HomeState.READY -> stringResource(R.string.home_ready_title)
                HomeState.NEEDS_TAP -> stringResource(R.string.home_needs_tap_title)
                HomeState.CONNECTED -> carName
                HomeState.SEARCHING, HomeState.CONNECTING -> searchName ?: stringResource(R.string.nearby_your_car)
                HomeState.NOT_FOUND -> if (connection.wireless == WirelessPhase.FAILED) {
                    stringResource(R.string.home_failed_title, searchName ?: "")
                } else {
                    stringResource(R.string.home_not_found_title)
                }
                HomeState.WIFI_OFF -> stringResource(R.string.home_wifi_off_title)
            }
            val body = when (state) {
                HomeState.READY -> R.string.home_ready_body
                HomeState.NEEDS_TAP -> R.string.home_needs_tap_body
                HomeState.CONNECTED -> R.string.home_connected_body
                HomeState.SEARCHING -> R.string.home_searching_body
                HomeState.CONNECTING -> R.string.home_connecting_body
                HomeState.NOT_FOUND -> R.string.home_not_found_body
                HomeState.WIFI_OFF -> R.string.home_wifi_off_body
            }
            // The car and where the connection stands.
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Dash.Tile)
                    .border(1.dp, if (alert) Dash.Amber.copy(alpha = 0.5f) else Dash.TileBorder, RoundedCornerShape(18.dp))
                    .clickable(onClick = openCar).padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CarThumb(refresh)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (state == HomeState.SEARCHING || state == HomeState.CONNECTING) {
                            androidx.compose.material3.CircularProgressIndicator(Modifier.size(12.dp), color = alertColor, strokeWidth = 2.dp)
                        } else {
                            Spacer(Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(alertColor))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(title, color = alertColor, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    Text(stringResource(body), color = Dash.Muted, fontSize = 12.sp)
                }
            }
            if (state == HomeState.NEEDS_TAP) MenuHint(stringResource(R.string.menu_start_server))
            if (state == HomeState.NOT_FOUND) {
                connection.suggestion?.let { found -> SuggestionTile(found.name) { startWireless(context, found.address, found.name) } }
            }
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) { HomeActions(state, connection, onOpenNearby) }
            CarCards(refresh, onOpenSettings)
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) { SendLogsLink() }
        }
        DriveNav(NavTab.HOME)
    }
}

/** The main and secondary actions; each state offers its own next step. */
@Composable
private fun HomeActions(state: HomeState, connection: ConnectionSnapshot, onOpenNearby: () -> Unit) {
    val context = LocalContext.current
    when (state) {
        HomeState.READY -> GlowButton(stringResource(R.string.home_connect_wireless), onOpenNearby)
        HomeState.SEARCHING, HomeState.CONNECTING -> DashLink(stringResource(R.string.home_use_another_car), onOpenNearby)
        HomeState.CONNECTED -> if (connection.link == CarLink.WIRELESS) DashLink(stringResource(R.string.home_disconnect)) { stopLink(context) }
        HomeState.NEEDS_TAP -> AmberButton(stringResource(R.string.open_aa), { AndroidAutoServer.openSettings(context) })
        HomeState.NOT_FOUND -> {
            GlowButton(stringResource(R.string.home_try_again), { retryWireless(context, connection) })
            Spacer(Modifier.height(4.dp))
            DashLink(stringResource(R.string.home_choose_car), onOpenNearby)
        }
        HomeState.WIFI_OFF -> {
            AmberButton(stringResource(R.string.home_wifi_settings), { context.startActivity(Intent(Settings.Panel.ACTION_WIFI)) })
            Spacer(Modifier.height(4.dp))
            DashLink(stringResource(R.string.home_try_again)) { retryWireless(context, connection) }
        }
    }
}

/** Zips the logs and opens the share sheet, so a tester far away can send them over any chat app. */
@Composable
fun SendLogsLink() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    Spacer(Modifier.height(4.dp))
    DashLink(stringResource(R.string.home_send_logs)) {
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { DiagnosticLogger(context, "app").shareAllLogsIntent() } }
                .onSuccess { context.startActivity(Intent.createChooser(it, null)) }
                .onFailure { Toast.makeText(context, it.toString(), Toast.LENGTH_LONG).show() }
        }
    }
}

/** A device with the remembered car's name, one tap away. */
@Composable
private fun SuggestionTile(name: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Dash.Tile)
            .border(1.dp, Dash.Teal.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_car), contentDescription = null, tint = Dash.Teal)
        Spacer(Modifier.width(12.dp))
        Text(stringResource(R.string.home_found_nearby, name), color = Dash.Text, style = MaterialTheme.typography.bodyLarge)
    }
}
