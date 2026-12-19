package id.amma.domain

import id.amma.domain.model.AgeGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WritingValidationTest {
    @Test
    fun validStrokesForAll28LettersAnd5HarakatAreAccepted() {
        val allExercises = WritingCurriculum.letters.values + WritingCurriculum.harakat.values
        for (strokes in allExercises) {
            for (stroke in strokes) {
                val drawn = if (stroke.size == 1) {
                    listOf(stroke.first())
                } else {
                    WritingValidator.resample(stroke, 28)
                }
                val res = WritingValidator.validateStroke(
                    drawn = drawn,
                    target = stroke,
                    age = AgeGroup.MANDIRI,
                    assistLevel = WritingAssistLevel.GUIDED_TRACE,
                )
                assertTrue("Expected valid stroke acceptance for $stroke but got ${res.feedback}", res.accepted)
            }
        }
    }

    @Test
    fun singleDotOrTapNeverCompletesMultiPointLetterStroke() {
        val alif = WritingCurriculum.letters.getValue('ا').first()
        val singleTouch = listOf(alif.first())
        val twoPoints = listOf(alif.first(), TracePoint(alif.first().x, alif.first().y + 0.01f))
        assertFalse(WritingValidator.validateStroke(singleTouch, alif, AgeGroup.KECIL).accepted)
        assertFalse(WritingValidator.validateStroke(twoPoints, alif, AgeGroup.KECIL).accepted)
    }

    @Test
    fun reversedOrWrongStartOrOffPathStrokesAreRejected() {
        val alif = WritingCurriculum.letters.getValue('ا').first()
        val reversed = WritingValidator.resample(alif.reversed(), 24)
        val resRev = WritingValidator.validateStroke(reversed, alif, AgeGroup.TUMBUH)
        assertFalse(resRev.accepted)

        val wrongStartSameLen = (0 until 20).map { i -> TracePoint(0.20f, 0.17f + i * 0.03f) }
        val resWrongStart = WritingValidator.validateStroke(wrongStartSameLen, alif, AgeGroup.KECIL)
        assertFalse(resWrongStart.accepted)
        assertEquals(StrokeFeedback.WRONG_START, resWrongStart.feedback)

        val wildZigZag = List(24) { i -> TracePoint(0.15f + i * 0.02f, 0.2f + (i % 3) * 0.15f) }
        val resMessy = WritingValidator.validateStroke(wildZigZag, alif, AgeGroup.KECIL)
        assertFalse(resMessy.accepted)
        assertEquals(StrokeFeedback.TOO_MESSY, resMessy.feedback)
    }

    @Test
    fun independentModeAllowsMildShiftButStillRejectsRandomScribbles() {
        val ba = WritingCurriculum.letters.getValue('ب').first()
        val slightlyShifted = WritingValidator.resample(ba, 24).map { TracePoint(it.x - 0.06f, it.y + 0.05f) }
        assertTrue(
            WritingValidator.validateStroke(
                drawn = slightlyShifted,
                target = ba,
                age = AgeGroup.MANDIRI,
                assistLevel = WritingAssistLevel.INDEPENDENT,
            ).accepted,
        )

        val randomZigZag = (0 until 40).map { i ->
            TracePoint(if (i % 2 == 0) 0.1f else 0.9f, 0.1f + (i / 40f) * 0.8f)
        }
        assertFalse(
            WritingValidator.validateStroke(
                drawn = randomZigZag,
                target = ba,
                age = AgeGroup.KECIL,
                assistLevel = WritingAssistLevel.INDEPENDENT,
            ).accepted,
        )
    }
}
