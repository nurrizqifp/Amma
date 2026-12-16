package id.amma.feature.onboarding

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned

val LocalOnboardingController = compositionLocalOf<OnboardingController?> { null }

fun Modifier.coachMarkTarget(id: CoachMarkTargetId): Modifier = composed {
    val controller = LocalOnboardingController.current

    DisposableEffect(controller, id) {
        onDispose {
            controller?.unregisterTarget(id)
        }
    }

    if (controller == null) {
        this
    } else {
        this.onGloballyPositioned { coords ->
            if (coords.isAttached) {
                controller.registerTarget(id, coords.boundsInRoot())
            }
        }
    }
}
