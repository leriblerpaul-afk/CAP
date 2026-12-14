package cap.finance

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

class Main : ComponentActivity() {
    private val store: Store by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        val debuggable = applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0
        if (debuggable && intent?.getBooleanExtra("demo", false) == true && savedInstanceState == null) {
            store.demo = true
            store.tab = intent.getIntExtra("tab", 0)
            store.demoOpen = intent.getStringExtra("open") ?: ""
            if (intent.hasExtra("theme")) store.theme = intent.getIntExtra("theme", 0)
        }
        if (!store.demo) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        if (savedInstanceState == null) intent?.let { if (it.data != null || it.action == "cap.envelopes") store.pendingIntent = it }
        setContent {
            val dark = when (store.theme) { 1 -> false; 2 -> true; else -> isSystemInDarkTheme() }
            CapTheme(dark) { CapApp(store) }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        store.handleIntent(intent)
    }
}

private val tabs = listOf("Accueil" to "🏠", "Opérations" to "📊", "Budget" to "🎯")

@Composable
fun CapApp(store: Store) {
    LaunchedEffect(Unit) { store.open() }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? -> if (uri != null) store.importFile(uri) }
    val restorer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? -> if (uri != null) store.sheet = Sheet.Password(false, uri) }
    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri: Uri? -> if (uri != null) store.sheet = Sheet.Password(true, uri) }
    val files = Files(
        import = { importer.launch(arrayOf("*/*")) },
        restore = { restorer.launch(arrayOf("*/*")) },
        backup = { saver.launch("CAP-${LocalDate.now()}.cap") },
    )

    BackHandler(enabled = store.tab != 0 || store.filter.isNotEmpty()) {
        if (store.tab == 1 && store.filter.isNotEmpty()) store.filter = "" else store.go(0)
    }

    if (!store.opened) { Splash(store.broken); return }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(store.snack) },
        topBar = { TopBar(store) },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer, tonalElevation = 0.dp) {
                tabs.forEachIndexed { i, (title, emoji) ->
                    NavigationBarItem(
                        selected = store.tab == i,
                        onClick = { if (store.tab != i || store.filter.isNotEmpty()) store.go(i) },
                        icon = { Text(emoji, fontSize = 22.sp) },
                        label = { Text(title) },
                        colors = NavigationBarItemDefaults.colors(indicatorColor = MaterialTheme.colorScheme.primaryContainer),
                    )
                }
            }
        },
    ) { inner ->
        Box(Modifier.fillMaxSize().padding(inner)) {
            AnimatedContent(
                targetState = store.tab,
                transitionSpec = {
                    if (!(LocalExtraMotion)) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    else {
                        val dir = if (targetState > initialState) 1 else -1
                        (slideInHorizontally(tween(320)) { it / 6 * dir } + fadeIn(tween(320))) togetherWith
                            (slideOutHorizontally(tween(260)) { -it / 6 * dir } + fadeOut(tween(200)))
                    }
                },
                label = "tabs",
            ) { tab ->
                when (tab) {
                    0 -> HomeScreen(store)
                    1 -> OperationsScreen(store, files)
                    else -> BudgetScreen(store)
                }
            }
            AnimatedVisibility(store.busy, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.align(Alignment.TopCenter)) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        }
    }
    Overlays(store, files)
}

/** Lecture de la préférence d’animation hors composition (transitionSpec n’est pas composable). */
private val LocalExtraMotion: Boolean
    get() = android.animation.ValueAnimator.areAnimatorsEnabled()

class Files(val import: () -> Unit, val restore: () -> Unit, val backup: () -> Unit)

@Composable
private fun TopBar(store: Store) {
    Row(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).statusBarsPadding()
            .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Logo()
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                when (store.tab) { 0 -> "CAP"; 1 -> "Opérations"; else -> "Budget" },
                style = MaterialTheme.typography.headlineSmall,
            )
            if (store.tab == 0) Muted("Chaque euro a une destination.")
        }
        IconButton(onClick = { store.toggleHidden() }) { Text(if (store.hidden) "🙈" else "👁️", fontSize = 21.sp) }
        IconButton(onClick = { store.sheet = Sheet.Settings }) { Text("⚙️", fontSize = 21.sp) }
    }
}

@Composable
fun Logo(size: Int = 40) {
    Box(
        Modifier.size(size.dp).clip(RoundedCornerShape((size * 0.32f).dp))
            .background(heroBrush(Ink.Night, Ink.Lagoon)),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.foundation.Canvas(Modifier.size((size * 0.62f).dp)) {
            val w = this.size.width
            val p = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * 0.86f, w * 0.12f); lineTo(w * 0.56f, w * 0.88f); lineTo(w * 0.45f, w * 0.55f); lineTo(w * 0.12f, w * 0.44f); close()
            }
            drawPath(p, Ink.Turquoise)
            val q = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * 0.86f, w * 0.12f); lineTo(w * 0.45f, w * 0.55f); lineTo(w * 0.56f, w * 0.88f); close()
            }
            drawPath(q, Ink.Sand)
        }
    }
}

@Composable
private fun Splash(broken: Boolean) {
    Box(Modifier.fillMaxSize().background(heroBrush(Ink.Night, Color(0xFF0E3A4A))), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Logo(84)
            Spacer(Modifier.size(20.dp))
            Text("CAP", color = Color.White, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.size(8.dp))
            if (broken) Text(
                "Coffre inaccessible. Ne désinstalle pas l’application : tes données sont conservées.",
                color = Ink.Sand, textAlign = TextAlign.Center, modifier = Modifier.padding(32.dp),
            ) else CircularProgressIndicator(color = Ink.Turquoise, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
        }
    }
}

val screenPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp)
