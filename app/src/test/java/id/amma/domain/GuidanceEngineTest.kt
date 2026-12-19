package id.amma.domain

import id.amma.domain.model.AgeGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GuidanceEngineTest {
    @Test
    fun unfamiliarLearnersReceiveDemosWhileFamiliarLearnersStayUncluttered() {
        assertEquals(
            HintLevel.NURI_DEMO,
            GuidanceLogic.computeHintLevel(familiarityCount = 0, idleSeconds = 0, wrongAttempts = 0, age = AgeGroup.KECIL),
        )
        assertEquals(
            HintLevel.NONE,
            GuidanceLogic.computeHintLevel(familiarityCount = 4, idleSeconds = 0, wrongAttempts = 0, age = AgeGroup.MANDIRI),
        )
    }

    @Test
    fun repeatedErrorsAndInactivityEscalateAndDismissResetsToNone() {
        val err1 = GuidanceLogic.computeHintLevel(familiarityCount = 4, idleSeconds = 0, wrongAttempts = 1, age = AgeGroup.TUMBUH)
        val err3 = GuidanceLogic.computeHintLevel(familiarityCount = 4, idleSeconds = 0, wrongAttempts = 3, age = AgeGroup.TUMBUH)
        assertTrue(err1 >= HintLevel.ANIMATED_GESTURE)
        assertEquals(HintLevel.EXPLICIT_ASSIST, err3)

        assertEquals(
            HintLevel.NONE,
            GuidanceLogic.computeHintLevel(familiarityCount = 0, idleSeconds = 20, wrongAttempts = 3, age = AgeGroup.KECIL, dismissed = true),
        )
    }
}
