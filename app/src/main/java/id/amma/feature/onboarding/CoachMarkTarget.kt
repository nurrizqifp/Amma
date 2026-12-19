package id.amma.feature.onboarding

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.layout.boundsInWindow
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
                val rect = coords.boundsInWindow()
                if (!rect.isEmpty &&
                    rect.left.isFinite() && rect.top.isFinite() &&
                    rect.right.isFinite() && rect.bottom.isFinite() &&
                    rect.width > 1f && rect.height > 1f
                ) {
                    controller.registerTarget(id, rect)
                }
            }
        }
    }
}
