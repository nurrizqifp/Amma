package id.amma.feature.onboarding

data class OnboardingState(
    val isActive: Boolean = false,
    val currentStep: Int = 0,
    val totalSteps: Int = 0,
    val isCompleted: Boolean = false,
    val showGestureSuccess: Boolean = false,
)
