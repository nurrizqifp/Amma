package id.amma.app

import androidx.compose.foundation.background

import androidx.activity.compose.BackHandler
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import id.amma.core.feedback.*
import id.amma.feature.profile.LocalFeedbackSettings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import id.amma.core.designsystem.AmmaBackground
import id.amma.core.designsystem.AmmaBottomNavigation
import id.amma.core.designsystem.EaseOutStrong
import id.amma.core.designsystem.rememberReduceMotion
import id.amma.core.navigation.AmmaDestination
import id.amma.core.navigation.MainTab
import id.amma.core.navigation.contentBehindReward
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
import id.amma.feature.profile.SettingsScreen
import id.amma.feature.reader.MushafScreen
import id.amma.feature.reader.ReaderScreen
import id.amma.feature.reward.RewardScreen

@Composable
fun AmmaApp(container: AppContainer, allowOnboarding: Boolean = true) {
    val options by container.feedbackSettings.options.collectAsState()
    val nativeHaptic = LocalHapticFeedback.current
    val latestOptions = androidx.compose.runtime.rememberUpdatedState(options)
    val gatedHaptic = remember(nativeHaptic) {
        object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                if (latestOptions.value.haptics) nativeHaptic.performHapticFeedback(hapticFeedbackType)
            }
        }
    }
    androidx.compose.runtime.SideEffect {
        container.feedback.volume = if (options.sound) options.volume else 0f
    }
    CompositionLocalProvider(
        LocalFeedback provides container.feedback,
        LocalReduceMotion provides options.reduceMotion,
        LocalFeedbackSettings provides container.feedbackSettings,
        LocalHapticFeedback provides gatedHaptic,
        id.amma.core.audio.LocalAudioCoordinator provides container.audioCoordinator,
        id.amma.domain.LocalGuidanceEngine provides container.guidanceEngine,
    ) {
        val personal by container.learnerProfile.profile.collectAsState()
        val progress by container.progressRepository.progress.collectAsState()
        var editing by remember { mutableStateOf(false) }
        var finishing by remember { mutableStateOf(false) }
        var entrance by remember { mutableStateOf(false) }
        var guideToMission by remember { mutableStateOf(false) }
        val coachState by container.onboardingController.state.collectAsState()
        val walkthroughDone by container.onboardingController.walkthroughDone.collectAsState()
        LaunchedEffect(guideToMission, coachState.isCompleted, walkthroughDone, entrance) {
            if (guideToMission && !entrance && coachState.isCompleted) {
                guideToMission=false
                if (walkthroughDone && progress.completedCount<37) {
                    container.missionViewModel.startMission(progress.activeSurahIndex)
                }
            }
        }
        val profile = personal
        if (!allowOnboarding || profile == null) {
            androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().background(AmmaBackground),contentAlignment=androidx.compose.ui.Alignment.Center) { if(allowOnboarding) androidx.compose.material3.CircularProgressIndicator() }
        } else if (!profile.completed || editing || finishing) {
            id.amma.feature.onboarding.PersonalOnboarding(
                initial = profile, currentAge = progress.ageGroup, store = container.learnerProfile,
                onApplyAge = { group -> container.progressRepository.selectAgeGroup(group, applyFontDefault = group != progress.ageGroup) },
                onFinish = { if(!editing) { container.navigator.goHomeToMap();entrance=true;guideToMission=!coachState.isCompleted }; finishing=false;editing=false },
                onBeginFinish={finishing=true},onFinishFailed={finishing=false},
                editing = editing, onCancel = { editing = false },
            )
        } else CompositionLocalProvider(id.amma.feature.onboarding.LocalLearnerProfile provides profile.copy(group = progress.ageGroup)) {
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().then(if(entrance) Modifier.clearAndSetSemantics { } else Modifier)) {
                    AmmaContent(container, coachMarksEnabled=!entrance)
                }
                if(entrance) id.amma.feature.onboarding.CloudEntrance(profile){entrance=false}
            }
        }
    }
}

@Composable
private fun AmmaContent(container: AppContainer, coachMarksEnabled:Boolean=true) {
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

    LaunchedEffect(currentDestination, coachMarksEnabled) {
        if (coachMarksEnabled && currentDestination == AmmaDestination.Tab(MainTab.MAP)) {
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
                            onSelectTab = { container.feedback.play(Cue.POP); navigator.switchTab(it) },
                            tabModifier = { tab ->
                                when (tab) {
                                    MainTab.MUSHAF -> Modifier.coachMarkTarget(CoachMarkTargetId.MUSHAF_TAB)
                                    MainTab.ISLAND -> Modifier.coachMarkTarget(CoachMarkTargetId.ISLAND_TAB)
                                    MainTab.PROFILE -> Modifier.coachMarkTarget(CoachMarkTargetId.PROFILE_TAB)
                                    MainTab.MAP -> Modifier
                                }
                            },
                        )
                    }
                },
            ) { innerPadding ->
                AnimatedContent(
                    targetState = currentDestination.contentBehindReward(),
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentKey = { dest ->
                        when (dest) {
                            is AmmaDestination.Mission -> "Mission-${dest.surahIndex}-${dest.standaloneReview}"
                            else -> dest::class.simpleName + "-" + dest.hashCode()
                        }
                    },
                    transitionSpec = {
                        val isTabSwitch = initialState is AmmaDestination.Tab && targetState is AmmaDestination.Tab
                        if (isTabSwitch || reduceMotion) {
                            // New tab fades in over the old one; old one is removed only afterwards, so no brightness dip/flash.
                            fadeIn(tween(if (reduceMotion) 0 else 120, easing = EaseOutStrong))
                                .togetherWith(androidx.compose.animation.ExitTransition.None)
                        } else {
                            (fadeIn(tween(200, easing = EaseOutStrong)) +
                                scaleIn(initialScale = 0.985f, animationSpec = tween(240, easing = EaseOutStrong)) +
                                slideInVertically(tween(240, easing = EaseOutStrong)) { it / 45 })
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
                                MainTab.ISLAND -> IslandScreen(
                                    uiState = islandState,
                                    onToggleDecor = container.islandViewModel::toggleDecor,
                                    onToggleCrown = container.islandViewModel::toggleCrown,
                                    onDismissGuide = container.islandViewModel::dismissGuide,
                                    onLockedTap = container.islandViewModel::notifyLocked,
                                )
                                MainTab.PROFILE -> ProgressScreen(
                                    uiState = profileState,
                                    onOpenSettings = container.profileViewModel::openSettings,
                                    onOpenSurah = container.profileViewModel::openSurah,
                                    onStartReview = container.profileViewModel::openRandomReview,
                                    onOpenStudio = { navigator.navigate(AmmaDestination.Studio(progress.activeSurahIndex)) },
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
                        is AmmaDestination.Settings -> SettingsScreen(
                            uiState = profileState,
                            onSelectAgeGroup = container.profileViewModel::selectAgeGroup,
                            onSaveProfile = container.profileViewModel::saveProfile,
                            onToggleTranslation = container.profileViewModel::toggleTranslation,
                            onSelectArabicSize = container.profileViewModel::setArabicFontSize,
                            onReplayTutorial = container.profileViewModel::replayTutorial,
                            onBack = container.profileViewModel::popBack,
                        )
                        is AmmaDestination.Studio -> id.amma.feature.gameplay.gesture.GestureStudio(
                            surah = exploreState.surahs[dest.surahIndex], easy = progress.ageGroup == id.amma.domain.model.AgeGroup.KECIL, onBack = { navigator.popBack() }, age=progress.ageGroup,
                        )
                        is AmmaDestination.SurahDetail -> SurahDetailScreen(
                            uiState = missionState,
                            surahIndex = dest.surahIndex,
                            onStartMission = { container.missionViewModel.startMission(dest.surahIndex) },
                            onOpenActivity = { step -> container.missionViewModel.openActivity(dest.surahIndex, step) },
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
                            onStepForward = { step -> container.missionViewModel.stepForward(dest.copy(step = step)) },
                            onStepBackward = { container.missionViewModel.stepBackward(dest) },
                            onClose = container.missionViewModel::popBack,
                            onDismissExploreGuide = container.missionViewModel::dismissExploreGuide,
                            onDismissClozeGuide = container.missionViewModel::dismissClozeGuide,
                            onToggleVerseAudio = container.missionViewModel::toggleVerseAudio,
                            onStopAudio = container.missionViewModel::stopAudio,
                            onToggleSurahChain = container.readerViewModel::toggleSurahChain,
                            onCycleRepeat = container.readerViewModel::cycleRepeat,
                            onToggleTranslation = container.readerViewModel::toggleTranslation,
                            onCycleArabicSize = container.readerViewModel::cycleArabicSize,
                            onToggleBookmark = container.readerViewModel::toggleBookmark,
                        )
                        is AmmaDestination.Reward -> Unit // Rendered as a modal below.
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

            if(coachMarksEnabled) CoachMarkOverlay(controller = container.onboardingController)
            val dest = currentDestination as? AmmaDestination.Reward
            if (dest != null) {
                RewardScreen(
                            surahs = exploreState.surahs,
                            surahIndex = dest.surahIndex,
                            fresh = dest.fresh,
                            unlockEvent = unlockEvent,
                            onGoHomeToMap = { w ->
                                container.progressRepository.consumeUnlockEvent()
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
            }
        }
    }
}
