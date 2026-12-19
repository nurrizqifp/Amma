package id.amma.feature.onboarding
import org.junit.Assert.*
import org.junit.Test
class LearnerProfileTest {
    @Test fun sanitizeDraftDoesNotMarkComplete() {
        val p=LearnerProfile("  "+"x".repeat(70),avatar=99,dailyGoal=-2,step=9).safe()
        assertEquals(24,p.nickname.length)
        assertEquals(2,p.avatar)
        assertEquals(1,p.dailyGoal)
        assertEquals(4,p.step)
        assertFalse(p.completed)
    }
}
