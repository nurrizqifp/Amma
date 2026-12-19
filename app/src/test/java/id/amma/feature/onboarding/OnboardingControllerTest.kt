package id.amma.feature.onboarding

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeOnboardingPreferences(
    initial: OnboardingPrefsSnapshot = OnboardingPrefsSnapshot(),
) : OnboardingPreferences {
    private val flow = MutableStateFlow(initial)
    override val snapshot: Flow<OnboardingPrefsSnapshot> = flow

    val currentSnapshot: OnboardingPrefsSnapshot
        get() = flow.value

    override suspend fun setCurrentStep(stepIndex: Int) {
        flow.value = flow.value.copy(currentStep = stepIndex, version = HOME_ONBOARDING_VERSION)
    }

    override suspend fun markCompleted(version: Int) {
        flow.value = flow.value.copy(isCompleted = true, currentStep = 0, version = version)
    }

    override suspend fun reset(version: Int) {
        flow.value = flow.value.copy(isCompleted = false, currentStep = 0, version = version)
    }
}

class OnboardingControllerTest {
    private fun testScope(): CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

    @Test
    fun firstRunActivatesAtStepZeroAndAdvancesThroughAllSteps() = runBlocking {
        val prefs = FakeOnboardingPreferences()
        val controller = OnboardingController(
            steps = homeOnboardingSteps,
            preferences = prefs,
            scope = testScope(),
            gestureCelebrationDelayMs = 0L,
        )

        controller.onHomeScreenVisible()
        assertTrue(controller.state.value.isActive)
        assertEquals(0, controller.state.value.currentStep)
        assertEquals(7, controller.state.value.totalSteps)

        controller.advance()
        assertEquals(1, controller.state.value.currentStep)
        assertEquals(1, prefs.currentSnapshot.currentStep)
        assertFalse(prefs.currentSnapshot.isCompleted)

        controller.completeGesture(reduceMotion = true)
        assertEquals(2, controller.state.value.currentStep)
        assertEquals(2, prefs.currentSnapshot.currentStep)
    }

    @Test
    fun onlyFullWalkthroughSignalsGuidedMission() = runBlocking {
        val controller = OnboardingController(homeOnboardingSteps, FakeOnboardingPreferences(), testScope())
        controller.onHomeScreenVisible()
        repeat(7){controller.advance()}
        assertTrue(controller.walkthroughDone.value)
        controller.replay()
        assertFalse(controller.walkthroughDone.value)
        controller.skip()
        assertFalse(controller.walkthroughDone.value)
    }

    @Test
    fun midTutorialRestartResumesSavedStep() = runBlocking {
        val prefs = FakeOnboardingPreferences(
            OnboardingPrefsSnapshot(isCompleted = false, currentStep = 2, version = HOME_ONBOARDING_VERSION)
        )
        val controller = OnboardingController(
            steps = homeOnboardingSteps,
            preferences = prefs,
            scope = testScope(),
        )

        controller.onHomeScreenVisible()
        assertTrue(controller.state.value.isActive)
        assertEquals(2, controller.state.value.currentStep)
    }

    @Test
    fun skipAndFinishPersistCompletionAndReplayRestartsFromZero() = runBlocking {
        val prefs = FakeOnboardingPreferences()
        val ensuredTargets = mutableListOf<CoachMarkTargetId>()
        val controller = OnboardingController(
            steps = homeOnboardingSteps,
            preferences = prefs,
            scope = testScope(),
            onEnsureTargetVisible = { ensuredTargets.add(it) },
        )

        controller.onHomeScreenVisible()
        controller.skip()
        assertFalse(controller.state.value.isActive)
        assertTrue(controller.state.value.isCompleted)
        assertTrue(prefs.currentSnapshot.isCompleted)

        // Returning on home should stay hidden
        controller.onHomeScreenHidden()
        controller.onHomeScreenVisible()
        assertFalse(controller.state.value.isActive)

        // Replay resets onboarding only
        controller.replay()
        assertTrue(controller.state.value.isActive)
        assertFalse(controller.state.value.isCompleted)
        assertEquals(0, controller.state.value.currentStep)
        assertFalse(prefs.currentSnapshot.isCompleted)
        assertEquals(CoachMarkTargetId.MAP_ADVENTURE, ensuredTargets.last())
    }
}
