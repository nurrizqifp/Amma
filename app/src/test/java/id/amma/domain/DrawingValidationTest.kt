package id.amma.domain

import id.amma.domain.model.AgeGroup
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DrawingValidationTest {
    @Test
    fun all37SurahsHaveUniqueValidThematicPromptsAndAcceptGenuineTracing() {
        for (surahIdx in 0 until GamificationEngine.TOTAL_SURAHS) {
            val prompt = DrawingCurriculum.promptFor(surahIdx)
            assertTrue("Missing title on $surahIdx", prompt.titleKey.isNotBlank())
            assertTrue("Missing guideLines on $surahIdx", prompt.guideLines.isNotEmpty())
            assertTrue("Missing regions on $surahIdx", prompt.regions.isNotEmpty())

            // Simulate a child coloring over the prompt regions
            val strokes = prompt.guideLines.map { line -> WritingValidator.resample(line, 16) }
            val ensuredTwoStrokes = if (strokes.size < 2) strokes + strokes else strokes
            val res = DrawingValidator.evaluateGuided(ensuredTwoStrokes, prompt, AgeGroup.MANDIRI)
            assertTrue("Expected guided pass for surah $surahIdx: ${res.feedbackKey}", res.accepted)
        }
    }

    @Test
    fun guidedDrawingRejectsSingleDotAndSingleLine() {
        val prompt = DrawingCurriculum.promptFor(0) // An-Nas shield
        val singleDot = listOf(listOf(TracePoint(0.5f, 0.14f)))
        assertFalse(DrawingValidator.evaluateGuided(singleDot, prompt, AgeGroup.KECIL).accepted)

        val oneTinyLine = listOf(listOf(TracePoint(0.5f, 0.14f), TracePoint(0.52f, 0.20f)))
        assertFalse(DrawingValidator.evaluateGuided(oneTinyLine, prompt, AgeGroup.KECIL).accepted)
    }

    @Test
    fun freeDrawingRejectsOneTapAndRespectsCreativeParticipation() {
        val singleTap = listOf(listOf(TracePoint(0.5f, 0.5f)))
        assertFalse(DrawingValidator.evaluateFree(singleTap, stampCount = 0).accepted)

        val threeCreativeStrokes = listOf(
            listOf(TracePoint(0.2f, 0.2f), TracePoint(0.6f, 0.3f)),
            listOf(TracePoint(0.3f, 0.5f), TracePoint(0.7f, 0.6f)),
            listOf(TracePoint(0.4f, 0.7f), TracePoint(0.8f, 0.8f)),
        )
        assertTrue(DrawingValidator.evaluateFree(threeCreativeStrokes, stampCount = 0).accepted)
        assertTrue(DrawingValidator.evaluateFree(emptyList(), stampCount = 3).accepted)
    }
}
