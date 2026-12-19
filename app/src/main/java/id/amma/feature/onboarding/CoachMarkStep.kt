package id.amma.feature.onboarding

enum class CoachMarkTargetId {
    MAP_ADVENTURE,
    ACTIVE_LEVEL_NODE,
    XP_INDICATOR,
    MISSION_DOCK,
    ISLAND_TAB,
    PROFILE_TAB,
    WORLD_ATLAS,
    MUSHAF_TAB,
}

sealed interface CoachMarkShape {
    data object Circle : CoachMarkShape
    data class RoundedRect(val cornerRadiusDp: Float = 20f) : CoachMarkShape
    data object Rect : CoachMarkShape
}

enum class CoachMarkInteraction {
    SWIPE,
    TAP,
    TAP_OR_NEXT,
}

enum class CoachMarkCue {
    NONE,
    PULSE,
    SWIPE_HAND,
}

enum class NuriExpression {
    WAVING,
    THINKING,
    HAPPY,
    CELEBRATING,
}

data class CoachMarkStep(
    val id: CoachMarkTargetId,
    val title: String,
    val message: String,
    val shape: CoachMarkShape,
    val interaction: CoachMarkInteraction,
    val cue: CoachMarkCue = CoachMarkCue.NONE,
    val nuriExpression: NuriExpression = NuriExpression.THINKING,
    val paddingDp: Float = 8f,
)
