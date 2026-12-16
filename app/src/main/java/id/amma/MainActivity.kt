package id.amma

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private var audioController: AudioController? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
        )

        val prefs = getSharedPreferences("awan", MODE_PRIVATE)

        setContent {
            var appState by remember { mutableStateOf<AmmaAppState?>(null) }

            LaunchedEffect(Unit) {
                val surahs = withContext(Dispatchers.IO) {
                    val raw = assets.open("book.json").bufferedReader().use { it.readText() }
                    parseSurahsJson(raw)
                }
                lateinit var stateRef: AmmaAppState
                val audio = AudioController(assets) { errorMessage ->
                    stateRef.showMessage(errorMessage)
                }
                stateRef = AmmaAppState(prefs = prefs, surahs = surahs, audio = audio)
                audioController = audio
                appState = stateRef
            }

            AmmaTheme {
                val state = appState
                if (state == null) {
                    LoadingSplash()
                } else {
                    AmmaAppHost(state)
                }
            }
        }
    }

    override fun onStop() {
        audioController?.stop()
        super.onStop()
    }

    override fun onDestroy() {
        audioController?.stop()
        super.onDestroy()
    }
}

@Composable
private fun LoadingSplash() {
    Box(
        modifier = Modifier.fillMaxSize().background(AmmaBackground),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.nuri),
                contentDescription = "Amma",
                modifier = Modifier.size(132.dp),
            )
            Text(
                text = "amma.",
                style = MaterialTheme.typography.headlineMedium,
                color = AmmaPrimary,
            )
        }
    }
}

@Composable
private fun AmmaAppHost(appState: AmmaAppState) {
    val snackbarHostState = remember { SnackbarHostState() }
    val currentRoute = appState.currentRoute
    val reduceMotion = rememberReduceMotion()

    BackHandler(enabled = appState.canHandleBack()) {
        val current = appState.currentRoute
        if (current is Route.Mission) {
            appState.stepMissionBackward(current)
        } else {
            appState.popBack()
        }
    }

    LaunchedEffect(appState.snackbarMessage) {
        val msg = appState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            appState.consumeMessage()
        }
    }

    Scaffold(
        containerColor = AmmaBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (currentRoute is Route.Tab) {
                NavigationBar(
                    containerColor = AmmaSurface,
                    tonalElevation = 0.dp,
                ) {
                    MainTab.entries.forEach { tab ->
                        val selected = currentRoute.tab == tab
                        val icon = when (tab) {
                            MainTab.MAP -> AmmaIcons.MapExplore
                            MainTab.MUSHAF -> AmmaIcons.BookOpen
                        }
                        val iconScale by animateFloatAsState(
                            targetValue = if (selected && !reduceMotion) 1.08f else 1f,
                            animationSpec = SpringSnappy,
                            label = "tabScale${tab.name}",
                        )
                        NavigationBarItem(
                            selected = selected,
                            onClick = { appState.switchTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.label,
                                    modifier = Modifier.size(22.dp).scale(iconScale),
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AmmaPrimary,
                                selectedTextColor = AmmaPrimary,
                                indicatorColor = AmmaPrimaryContainer,
                                unselectedIconColor = AmmaInkSecondary,
                                unselectedTextColor = AmmaInkSecondary,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        AnimatedContent(
            targetState = currentRoute,
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentKey = { route ->
                when (route) {
                    is Route.Mission -> "Mission-${route.surahIndex}-${route.standaloneReview}"
                    else -> route::class.simpleName + "-" + route.hashCode()
                }
            },
            transitionSpec = {
                val isTabSwitch = initialState is Route.Tab && targetState is Route.Tab
                if (reduceMotion || isTabSwitch) {
                    fadeIn(tween(150, easing = EaseOutStrong))
                        .togetherWith(fadeOut(tween(120, easing = EaseOutStrong)))
                } else {
                    (fadeIn(tween(200, easing = EaseOutStrong)) +
                        scaleIn(initialScale = 0.96f, animationSpec = tween(200, easing = EaseOutStrong)))
                        .togetherWith(fadeOut(tween(140, easing = EaseOutStrong)))
                }
            },
            label = "routeTransition",
        ) { route ->
            when (route) {
                is Route.Onboarding -> OnboardingScreen(appState)
                is Route.Tab -> {
                    when (route.tab) {
                        MainTab.MAP -> MapScreen(appState)
                        MainTab.MUSHAF -> MushafScreen(appState)
                    }
                }
                is Route.WorldAtlas -> WorldAtlasScreen(appState)
                is Route.Island -> IslandScreen(appState)
                is Route.Progress -> ProgressScreen(appState)
                is Route.SurahDetail -> SurahDetailScreen(appState, route.surahIndex)
                is Route.Mission -> MissionScreen(appState, route)
                is Route.Reward -> RewardScreen(appState, route.surahIndex, route.fresh)
                is Route.Reader -> ReaderScreen(appState, route.surahIndex)
                is Route.Quiz -> QuizScreen(appState, route.surahIndex)
                is Route.Cloze -> ClozeScreen(appState, route.surahIndex, route.startVerse)
            }
        }
    }
}
