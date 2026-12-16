package id.amma.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import id.amma.core.designsystem.AmmaBackground
import id.amma.core.designsystem.AmmaBottomNavigation
import id.amma.core.designsystem.EaseOutStrong
import id.amma.core.designsystem.rememberReduceMotion
import id.amma.core.navigation.AmmaDestination
import id.amma.core.navigation.MainTab
import id.amma.feature.explore.MapScreen
import id.amma.feature.explore.WorldAtlasScreen
import id.amma.feature.gameplay.ClozeScreen
import id.amma.feature.gameplay.QuizScreen
import id.amma.feature.island.IslandScreen
import id.amma.feature.mission.MissionScreen
import id.amma.feature.mission.SurahDetailScreen
import id.amma.feature.onboarding.CoachMarkOverlay
import id.amma.feature.onboarding.CoachMarkTargetId
import id.amma.feature.onboarding.LocalOnboardingController
import id.amma.feature.onboarding.coachMarkTarget
import id.amma.feature.profile.ProgressScreen
import id.amma.feature.reader.MushafScreen
import id.amma.feature.reader.ReaderScreen
import id.amma.feature.reward.RewardScreen

@Composable
fun AmmaApp(container: AppContainer) {
    val snackbarHostState = remember { SnackbarHostState() }
    val navigator = container.navigator
    val currentDestination by navigator.currentDestination.collectAsState()
    val backStack by navigator.backStack.collectAsState()
    val snackbarMessage by container.snackbarMessage.collectAsState()

    val exploreState by container.exploreViewModel.uiState.collectAsState()
    val readerState by container.readerViewModel.uiState.collectAsState()
    val missionState by container.missionViewModel.uiState.collectAsState()
    val islandState by container.islandViewModel.uiState.collectAsState()
    val profileState by container.profileViewModel.uiState.collectAsState()
    val progress by container.progressRepository.progress.collectAsState()
    val unlockEvent by container.progressRepository.unlockEvent.collectAsState()
    val onboardingState by container.onboardingController.state.collectAsState()

    val reduceMotion = rememberReduceMotion()
    val canHandleBack = remember(backStack) { navigator.canHandleBack() }

    LaunchedEffect(currentDestination) {
        if (currentDestination == AmmaDestination.Tab(MainTab.MAP)) {
            container.onboardingController.onHomeScreenVisible()
        } else {
            container.onboardingController.onHomeScreenHidden()
        }
    }

    BackHandler(enabled = onboardingState.isActive || canHandleBack) {
        if (onboardingState.isActive) {
            container.onboardingController.skip()
            return@BackHandler
        }
        val current = currentDestination
        if (current is AmmaDestination.Mission) {
            container.missionViewModel.stepBackward(current)
        } else {
            navigator.popBack()
        }
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            container.consumeMessage()
        }
    }

    CompositionLocalProvider(LocalOnboardingController provides container.onboardingController) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = AmmaBackground,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (currentDestination is AmmaDestination.Tab) {
                        AmmaBottomNavigation(
                            selectedTab = (currentDestination as AmmaDestination.Tab).tab,
                            onSelectTab = navigator::switchTab,
                            tabModifier = { tab ->
                                if (tab == MainTab.MUSHAF) Modifier.coachMarkTarget(CoachMarkTargetId.MUSHAF_TAB)
                                else Modifier
                            },
                        )
                    }
                },
            ) { innerPadding ->
                AnimatedContent(
                    targetState = currentDestination,
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentKey = { dest ->
                        when (dest) {
                            is AmmaDestination.Mission -> "Mission-${dest.surahIndex}-${dest.standaloneReview}"
                            else -> dest::class.simpleName + "-" + dest.hashCode()
                        }
                    },
                    transitionSpec = {
                        val isTabSwitch = initialState is AmmaDestination.Tab && targetState is AmmaDestination.Tab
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
                ) { dest ->
                    when (dest) {
                        is AmmaDestination.Tab -> {
                            when (dest.tab) {
                                MainTab.MAP -> MapScreen(
                                    uiState = exploreState,
                                    onWorldSelected = container.exploreViewModel::onWorldSelected,
                                    onOpenAtlas = container.exploreViewModel::openAtlas,
                                    onOpenIsland = container.exploreViewModel::openIsland,
                                    onOpenProgress = container.exploreViewModel::openProgress,
                                    onOpenSurah = container.exploreViewModel::openSurah,
                                    onOpenReader = container.exploreViewModel::openReader,
                                    onDismissUnlockBanner = container.exploreViewModel::dismissUnlockBanner,
                                    onOpenUnlockedSurah = container.exploreViewModel::openUnlockedSurah,
                                )
                                MainTab.MUSHAF -> MushafScreen(
                                    uiState = readerState,
                                    onOpenReader = container.readerViewModel::openReader,
                                )
                            }
                        }
                        is AmmaDestination.WorldAtlas -> WorldAtlasScreen(
                            uiState = exploreState,
                            onSelectWorld = { w ->
                                container.exploreViewModel.onWorldSelected(w)
                                container.exploreViewModel.popBack()
                            },
                            onBack = container.exploreViewModel::popBack,
                        )
                        is AmmaDestination.Island -> IslandScreen(
                            uiState = islandState,
                            onToggleDecor = container.islandViewModel::toggleDecor,
                            onToggleCrown = container.islandViewModel::toggleCrown,
                            onDismissGuide = container.islandViewModel::dismissGuide,
                            onLockedTap = container.islandViewModel::notifyLocked,
                            onBack = container.islandViewModel::popBack,
                        )
                        is AmmaDestination.Progress -> ProgressScreen(
                            uiState = profileState,
                            onSelectAgeGroup = container.profileViewModel::selectAgeGroup,
                            onOpenSurah = container.profileViewModel::openSurah,
                            onStartReview = container.profileViewModel::openRandomReview,
                            onReplayTutorial = container.profileViewModel::replayTutorial,
                            onBack = container.profileViewModel::popBack,
                        )
                        is AmmaDestination.SurahDetail -> SurahDetailScreen(
                            uiState = missionState,
                            surahIndex = dest.surahIndex,
                            onStartMission = { container.missionViewModel.startMission(dest.surahIndex) },
                            onOpenReader = { container.missionViewModel.openReader(dest.surahIndex) },
                            onOpenCloze = { container.missionViewModel.openCloze(dest.surahIndex) },
                            onOpenReview = { container.missionViewModel.openStandaloneReview(dest.surahIndex) },
                            onOpenQuiz = { container.missionViewModel.openQuiz(dest.surahIndex) },
                            onDismissGuide = container.missionViewModel::dismissDetailGuide,
                            onBack = container.missionViewModel::popBack,
                        )
                        is AmmaDestination.Mission -> MissionScreen(
                            destination = dest,
                            missionState = missionState,
                            readerState = readerState,
                            onStepForward = { container.missionViewModel.stepForward(dest) },
                            onStepBackward = { container.missionViewModel.stepBackward(dest) },
                            onClose = container.missionViewModel::popBack,
                            onDismissExploreGuide = container.missionViewModel::dismissExploreGuide,
                            onToggleVerseAudio = container.missionViewModel::toggleVerseAudio,
                            onStopAudio = container.missionViewModel::stopAudio,
                            onToggleSurahChain = container.readerViewModel::toggleSurahChain,
                            onCycleRepeat = container.readerViewModel::cycleRepeat,
                            onToggleTranslation = container.readerViewModel::toggleTranslation,
                            onCycleArabicSize = container.readerViewModel::cycleArabicSize,
                            onToggleBookmark = container.readerViewModel::toggleBookmark,
                        )
                        is AmmaDestination.Reward -> RewardScreen(
                            surahs = exploreState.surahs,
                            surahIndex = dest.surahIndex,
                            fresh = dest.fresh,
                            unlockEvent = unlockEvent,
                            onGoHomeToMap = { w ->
                                container.exploreViewModel.onWorldSelected(w)
                                navigator.goHomeToMap()
                            },
                            onOpenNextSurah = { nextIdx ->
                                container.progressRepository.consumeUnlockEvent()
                                container.exploreViewModel.focusWorldForSurah(nextIdx)
                                navigator.replaceTop(AmmaDestination.SurahDetail(nextIdx))
                            },
                            onOpenQuiz = { idx ->
                                container.progressRepository.consumeUnlockEvent()
                                navigator.replaceTop(AmmaDestination.Quiz(idx))
                            },
                        )
                        is AmmaDestination.Reader -> ReaderScreen(
                            uiState = readerState,
                            surahIndex = dest.surahIndex,
                            onOpenCloze = container.readerViewModel::openCloze,
                            onToggleSurahChain = container.readerViewModel::toggleSurahChain,
                            onToggleVerse = container.readerViewModel::toggleVerse,
                            onStopAudio = container.readerViewModel::stopAudio,
                            onCycleRepeat = container.readerViewModel::cycleRepeat,
                            onToggleTranslation = container.readerViewModel::toggleTranslation,
                            onCycleArabicSize = container.readerViewModel::cycleArabicSize,
                            onToggleBookmark = container.readerViewModel::toggleBookmark,
                            onBack = container.readerViewModel::popBack,
                        )
                        is AmmaDestination.Quiz -> QuizScreen(
                            surahs = exploreState.surahs,
                            initialSurahIndex = dest.surahIndex,
                            completedCount = progress.completedCount,
                            ageGroup = progress.ageGroup,
                            onBack = navigator::popBack,
                        )
                        is AmmaDestination.Cloze -> ClozeScreen(
                            surahs = exploreState.surahs,
                            surahIndex = dest.surahIndex,
                            startVerse = dest.startVerse,
                            ageGroup = progress.ageGroup,
                            seenClozeGuide = progress.seenClozeGuide,
                            audioState = missionState.audioState,
                            onDismissGuide = { container.progressRepository.markGuideSeen("guide_cloze") },
                            onToggleVerseAudio = { v -> container.readerViewModel.toggleVerse(dest.surahIndex, v) },
                            onStopAudio = container.readerViewModel::stopAudio,
                            onBack = navigator::popBack,
                        )
                    }
                }
            }

            CoachMarkOverlay(controller = container.onboardingController)
        }
    }
}
