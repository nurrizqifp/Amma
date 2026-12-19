package id.amma.feature.onboarding

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.geometry.Rect
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Stable
class OnboardingController(
    val steps: List<CoachMarkStep>,
    private val preferences: OnboardingPreferences,
    private val scope: CoroutineScope,
    private val onEnsureTargetVisible: (CoachMarkTargetId) -> Unit = {},
    private val gestureCelebrationDelayMs: Long = 220L,
) {
    private val _state = MutableStateFlow(
        OnboardingState(
            isActive = false,
            currentStep = 0,
            totalSteps = steps.size,
            isCompleted = false,
            showGestureSuccess = false,
        )
    )
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    private val _walkthroughDone = MutableStateFlow(false)
    val walkthroughDone = _walkthroughDone.asStateFlow()

    val targetBounds = mutableStateMapOf<CoachMarkTargetId, Rect>()

    private var prefsLoaded = false
    private var homeVisible = false
    private var advancingGesture = false

    init {
        scope.launch {
            val snap = preferences.snapshot.first()
            prefsLoaded = true
            val safeStep = snap.currentStep.coerceIn(0, (steps.size - 1).coerceAtLeast(0))
            _state.update {
                it.copy(
                    currentStep = safeStep,
                    totalSteps = steps.size,
                    isCompleted = snap.isCompleted,
                    isActive = homeVisible && !snap.isCompleted && steps.isNotEmpty(),
                )
            }
            if (_state.value.isActive) {
                steps.getOrNull(safeStep)?.let { onEnsureTargetVisible(it.id) }
            }
        }
    }

    fun registerTarget(id: CoachMarkTargetId, boundsInWindow: Rect) {
        if (boundsInWindow.isEmpty || boundsInWindow.width <= 1f || boundsInWindow.height <= 1f) return
        val existing = targetBounds[id]
        if (existing != null &&
            abs(existing.left - boundsInWindow.left) < 1.0f &&
            abs(existing.top - boundsInWindow.top) < 1.0f &&
            abs(existing.right - boundsInWindow.right) < 1.0f &&
            abs(existing.bottom - boundsInWindow.bottom) < 1.0f
        ) {
            return
        }
        targetBounds[id] = boundsInWindow
    }

    fun unregisterTarget(id: CoachMarkTargetId) {
        targetBounds.remove(id)
    }

    fun onHomeScreenVisible() {
        homeVisible = true
        val cur = _state.value
        if (prefsLoaded && !cur.isCompleted && steps.isNotEmpty() && !cur.isActive) {
            _state.update { it.copy(isActive = true) }
            steps.getOrNull(cur.currentStep)?.let { onEnsureTargetVisible(it.id) }
        }
    }

    fun onHomeScreenHidden() {
        homeVisible = false
        if (_state.value.isActive) {
            _state.update { it.copy(isActive = false, showGestureSuccess = false) }
        }
    }

    fun currentStepOrNull(): CoachMarkStep? {
        val cur = _state.value
        if (!cur.isActive || cur.isCompleted || steps.isEmpty()) return null
        return steps.getOrNull(cur.currentStep)
    }

    fun currentTargetRectOrNull(): Rect? {
        val step = currentStepOrNull() ?: return null
        return targetBounds[step.id]
    }

    fun completeGesture(reduceMotion: Boolean = false) {
        if (!_state.value.isActive || advancingGesture) return
        if (reduceMotion || gestureCelebrationDelayMs <= 0L) {
            advance()
            return
        }
        advancingGesture = true
        _state.update { it.copy(showGestureSuccess = true) }
        scope.launch {
            delay(gestureCelebrationDelayMs)
            advancingGesture = false
            _state.update { it.copy(showGestureSuccess = false) }
            advance()
        }
    }

    fun advance() {
        val cur = _state.value
        if (advancingGesture || !cur.isActive || steps.isEmpty()) return
        val next = cur.currentStep + 1
        if (next >= steps.size) {
            _walkthroughDone.value = true
            finish()
        } else {
            _state.update { it.copy(currentStep = next, showGestureSuccess = false) }
            steps.getOrNull(next)?.let { onEnsureTargetVisible(it.id) }
            scope.launch {
                preferences.setCurrentStep(next)
            }
        }
    }

    fun skip() {
        _walkthroughDone.value = false
        finish()
    }

    fun finish() {
        advancingGesture = false
        _state.update {
            it.copy(
                isCompleted = true,
                isActive = false,
                currentStep = 0,
                showGestureSuccess = false,
            )
        }
        scope.launch {
            preferences.markCompleted(HOME_ONBOARDING_VERSION)
        }
    }

    fun replay() {
        _walkthroughDone.value = false
        advancingGesture = false
        prefsLoaded = true
        _state.update {
            it.copy(
                isCompleted = false,
                currentStep = 0,
                totalSteps = steps.size,
                isActive = steps.isNotEmpty(),
                showGestureSuccess = false,
            )
        }
        steps.firstOrNull()?.let { onEnsureTargetVisible(it.id) }
        scope.launch {
            preferences.reset(HOME_ONBOARDING_VERSION)
        }
    }
}
