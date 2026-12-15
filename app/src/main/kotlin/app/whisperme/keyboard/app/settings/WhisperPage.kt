package app.whisperme.keyboard.app.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.whisperme.keyboard.R
import app.whisperme.keyboard.app.*
import app.whisperme.keyboard.app.auth.Auth0Manager
import app.whisperme.keyboard.app.account.accountActivity
import app.whisperme.keyboard.lib.compose.*
import dev.patrickgold.jetpref.datastore.ui.PreferenceLayout

internal enum class Page(val route: String, val label: Int, val icon: ImageVector) {
    History(Routes.Settings.Home, R.string.wm_transcripts, Icons.Outlined.Description),
    Voice(Routes.Settings.VoiceInput, R.string.wm_voice, Icons.Outlined.Mic),
    Keyboard(Routes.Settings.KeyboardSettings, R.string.wm_keyboard, Icons.Outlined.Keyboard),
    Account(Routes.Settings.Account, R.string.wm_account, Icons.Outlined.Person)
}

@Composable
internal fun WaveMark(size: Int) {
    Icon(painterResource(R.drawable.logo_blue), null, Modifier.size(size.dp), tint = MaterialTheme.colorScheme.primary)
}

@Composable
internal fun Panel(content: @Composable () -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
    }
}

@Composable
internal fun SectionTitle(text: String) {
    Text(text, Modifier.semantics { heading() }, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
internal fun AdvancedToggle(expanded: Boolean, toggle: () -> Unit) {
    TextButton(onClick = toggle, modifier = Modifier.fillMaxWidth()) {
        Text(stringRes(R.string.wm_advanced), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Icon(if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, if (expanded) "Collapse" else "Expand")
    }
}

@Composable
internal fun WhisperPage(
    page: Page,
    scrollable: Boolean = true,
    actions: @Composable () -> Unit = {},
    content: FlorisScreenContent,
) {
    val nav = LocalNavController.current
    val context = LocalContext.current
    val preview = LocalPreviewFieldController.current
    val base = MaterialTheme.colorScheme
    val dark = base.background.luminance() < 0.5f
    val ink = Color(if (dark) 0xFFF1F5FC else 0xFF17273D)
    val blue = Color(if (dark) 0xFF87B9FF else 0xFF1D62CF)
    val surface = Color(if (dark) 0xFF1B2638 else 0xFFFFFFFF)
    SideEffect {
        preview?.isVisible = false
        context.accountActivity()?.window?.let { window ->
            window.statusBarColor = Color.Transparent.toArgb()
            if (android.os.Build.VERSION.SDK_INT >= 26) {
                window.navigationBarColor = surface.toArgb()
                WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightNavigationBars = !dark
            }
        }
    }
    val colors = base.copy(
        background = if (base.background == Color.Black) Color.Black else Color(if (dark) 0xFF111827 else 0xFFF5F7FB),
        surface = surface, surfaceContainer = surface, surfaceContainerLow = surface,
        onSurface = ink, onBackground = ink, primary = blue, onPrimary = if (dark) Color(0xFF112540) else Color.White,
        onSurfaceVariant = Color(if (dark) 0xFFB6C5DA else 0xFF53657D),
        outlineVariant = Color(if (dark) 0xFF344359 else 0xFFDEE5EE),
        primaryContainer = Color(if (dark) 0xFF233F64 else 0xFFE9F1FF), onPrimaryContainer = blue,
    )
    MaterialTheme(colorScheme = colors, typography = MaterialTheme.typography.copy(
        bodyLarge = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 24.sp),
        bodyMedium = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, lineHeight = 22.sp)
    )) {
        Surface(Modifier.fillMaxSize(), color = colors.background) {
            Column(Modifier.statusBarsPadding()) {
                Row(Modifier.fillMaxWidth().padding(start = 10.dp, end = 12.dp).heightIn(min = 54.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    WaveMark(42)
                    Text("WhisperMe", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    val auth = remember { Auth0Manager.getInstance(context) }
                    val status by auth.sessionStatus.collectAsState()
                    if (page != Page.Account && status != Auth0Manager.SessionStatus.READY) {
                        val login = status == Auth0Manager.SessionStatus.SIGN_IN_REQUIRED
                        TextButton(enabled = status != Auth0Manager.SessionStatus.CHECKING, onClick = {
                            if (login) context.accountActivity()?.let { auth.login(it) { _, _ -> } }
                            else auth.checkSessionBeforeUse()
                        }) { Text(when {
                            login -> "Sign in"
                            status == Auth0Manager.SessionStatus.CHECKING -> "Checking…"
                            else -> "Retry sign-in"
                        }) }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp).heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(stringRes(page.label), Modifier.weight(1f).semantics { heading() },
                        fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.SemiBold)
                    actions()
                }
                Box(Modifier.weight(1f)) {
                    PreferenceLayout(florisPreferenceModel(), modifier = Modifier.fillMaxWidth()
                        .then(if (scrollable) Modifier.florisVerticalScroll().padding(16.dp) else Modifier),
                        iconSpaceReserved = false, content = content)
                }
                HorizontalDivider()
                Surface(color = surface) {
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                        Page.entries.forEach { destination ->
                            val active = page == destination
                            val tint = if (active) blue else colors.onSurfaceVariant
                            Column(Modifier.weight(1f).fillMaxHeight().selectable(active, role = Role.Tab, onClick = {
                                if (!active) nav.navigate(destination.route) {
                                    popUpTo(Routes.Settings.Home)
                                    launchSingleTop = true
                                }
                            }).padding(vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Surface(shape = RoundedCornerShape(20.dp), color = if (active) colors.primaryContainer else Color.Transparent) {
                                    Icon(destination.icon, null, Modifier.padding(horizontal = 15.dp, vertical = 4.dp).size(22.dp), tint = tint)
                                }
                                Text(stringRes(destination.label), color = tint, textAlign = TextAlign.Center,
                                    fontSize = 12.sp, lineHeight = 15.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}
