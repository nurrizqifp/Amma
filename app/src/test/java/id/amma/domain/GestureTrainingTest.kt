package id.amma.domain

import id.amma.domain.model.AgeGroup
import id.amma.domain.model.UserProgress
import org.junit.Assert.*
import org.junit.Test

class GestureTrainingTest {
    @Test fun traceRequiresOrderedPoints() {
        for (pattern in GestureTraining.letters) {
            assertEquals(0, GestureTraining.advance(pattern,0,pattern.points.last(),.08f))
            var next=0
            pattern.points.forEach { next=GestureTraining.advance(pattern,next,it,.08f) }
            assertEquals(pattern.points.size,next)
            assertEquals(next,GestureTraining.advance(pattern,next,pattern.points.last(),.08f))
        }
    }
    @Test fun scratchGridBoundsAreSafe() {
        assertEquals(0,GestureTraining.scratchCell(0f,0f,8,6))
        assertEquals(47,GestureTraining.scratchCell(1f,1f,8,6))
        assertNull(GestureTraining.scratchCell(-.1f,.5f,8,6))
        assertNull(GestureTraining.scratchCell(.5f,1.1f,8,6))
    }
    @Test fun rotationWrapsCorrectly() {
        assertTrue(GestureTraining.rotationAligned(-5f))
        assertTrue(GestureTraining.rotationAligned(360f))
        assertFalse(GestureTraining.rotationAligned(90f))
    }
    @Test fun ageMigrationKeepsOriginalPreferenceKeysAndCheckpoint() {
        assertEquals(AgeGroup.KECIL,AgeGroup.fromKey("3_5"))
        assertEquals(AgeGroup.TUMBUH,AgeGroup.fromKey("6_8"))
        val progress=UserProgress(completedCount=8,missionCheckpoint=3)
        val changed=progress.copy(ageGroup=AgeGroup.MANDIRI)
        assertEquals(3,changed.missionCheckpoint)
        assertEquals(240,changed.xp)
        assertFalse(MissionJourney.canFinish(changed,8))
        assertTrue(MissionJourney.canFinish(changed,7))
    }
}
