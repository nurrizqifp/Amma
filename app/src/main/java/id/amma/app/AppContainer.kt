package id.amma.app

import android.content.Context
import id.amma.core.audio.QuranAudioPlayer
import id.amma.core.navigation.AppNavigator
import id.amma.data.local.QuranAssetDataSource
import id.amma.data.local.UserPreferencesDataSource
import id.amma.data.repository.ProgressRepository
import id.amma.data.repository.SurahRepository
import id.amma.feature.explore.ExploreViewModel
import id.amma.feature.island.IslandViewModel
import id.amma.feature.mission.MissionViewModel
import id.amma.feature.onboarding.CoachMarkTargetId
import id.amma.feature.onboarding.DataStoreOnboardingPreferences
import id.amma.feature.onboarding.OnboardingController
import id.amma.feature.onboarding.homeOnboardingSteps
import id.amma.feature.profile.ProfileViewModel
import id.amma.feature.reader.ReaderViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppContainer(appContext: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val surahRepository: SurahRepository = SurahRepository(
        assetDataSource = QuranAssetDataSource(appContext.assets),
    ).apply { loadAllSurahs() }

    val progressRepository: ProgressRepository = ProgressRepository(
        prefsDataSource = UserPreferencesDataSource(
            appContext.getSharedPreferences("awan", Context.MODE_PRIVATE),
        ),
    )

    val audioPlayer: QuranAudioPlayer = QuranAudioPlayer(
        assets = appContext.assets,
        onError = { message -> showMessage(message) },
    )

    val navigator: AppNavigator = AppNavigator(
        onRouteChanged = { audioPlayer.stop() },
    )

    val exploreViewModel: ExploreViewModel = ExploreViewModel(
        surahRepository = surahRepository,
        progressRepository = progressRepository,
        navigator = navigator,
        scope = scope,
    )

    val readerViewModel: ReaderViewModel = ReaderViewModel(
        surahRepository = surahRepository,
        progressRepository = progressRepository,
        audioPlayer = audioPlayer,
        navigator = navigator,
        showMessage = ::showMessage,
        scope = scope,
    )

    val missionViewModel: MissionViewModel = MissionViewModel(
        surahRepository = surahRepository,
        progressRepository = progressRepository,
        audioPlayer = audioPlayer,
        navigator = navigator,
        showMessage = ::showMessage,
        onWorldFocused = { worldIndex -> exploreViewModel.onWorldSelected(worldIndex) },
        scope = scope,
    )

    val islandViewModel: IslandViewModel = IslandViewModel(
        progressRepository = progressRepository,
        navigator = navigator,
        showMessage = ::showMessage,
        scope = scope,
    )

    val onboardingController: OnboardingController by lazy {
        OnboardingController(
            steps = homeOnboardingSteps,
            preferences = DataStoreOnboardingPreferences(appContext),
            scope = scope,
            onEnsureTargetVisible = { target ->
                if (target == CoachMarkTargetId.ACTIVE_LEVEL_NODE || target == CoachMarkTargetId.MAP_ADVENTURE) {
                    exploreViewModel.focusWorldForSurah(progressRepository.progress.value.activeSurahIndex)
                }
            },
        )
    }

    val profileViewModel: ProfileViewModel = ProfileViewModel(
        surahRepository = surahRepository,
        progressRepository = progressRepository,
        navigator = navigator,
        onReplayTutorialRequested = {
            exploreViewModel.focusWorldForSurah(progressRepository.progress.value.activeSurahIndex)
            onboardingController.replay()
        },
        scope = scope,
    )

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun consumeMessage() {
        _snackbarMessage.value = null
    }

    fun shutdown() {
        audioPlayer.release()
        scope.cancel()
    }
}
