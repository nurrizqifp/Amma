package id.amma.domain

import org.junit.Assert.*
import org.junit.Test

class GesturePolishTest {
    @Test fun correctDirectionAndContinuousStrokeCompletesAllPatterns() {
        for(pattern in GestureTraining.letters) {
            var attempt=TraceValidator.begin(pattern,0,pattern.points.first(),.065f)
            for((a,b) in pattern.points.zipWithNext()) {
                for(i in 1..16) {
                    val t=i/16f
                    attempt=TraceValidator.step(pattern,attempt,TracePoint(a.x+(b.x-a.x)*t,a.y+(b.y-a.y)*t),.065f)
                }
            }
            assertEquals(pattern.letter,pattern.points.size,attempt.next)
        }
    }
    @Test fun incorrectStartsAndOffPathAndBackwardStrokeRejected() {
        val p=GestureTraining.letters.first()
        assertNull(TraceValidator.begin(p,0,p.points.last(),.065f).previous)
        val a=TraceValidator.begin(p,0,p.points.first(),.065f)
        assertNull(TraceValidator.step(p,a,TracePoint(.8f,.2f),.065f).previous)
        assertNull(TraceValidator.step(p,a,p.points.last(),.065f).previous)
        val progressed=TraceValidator.step(p,a,TracePoint(.5f,.27f),.065f)
        assertNull(TraceValidator.step(p,progressed,TracePoint(.5f,.19f),.065f).previous)
    }
    @Test fun snappingRequiresAllThreeConditions() {
        assertTrue(badgeAligned(358f,1f,.02f,.02f))
        assertFalse(badgeAligned(90f,1f,0f,0f))
        assertFalse(badgeAligned(0f,.65f,0f,0f))
        assertFalse(badgeAligned(0f,1f,.09f,.09f))
    }
    @Test fun wholeGestureUndoRedoAndClearAreAtomic() {
        val h=DrawingHistory<Int>(3)
        h.commit(listOf(1,2,3));h.commit(listOf(1,2,3,4,5))
        h.undo();assertEquals(listOf(1,2,3),h.current);assertTrue(h.canRedo)
        h.redo();assertEquals(listOf(1,2,3,4,5),h.current)
        h.commit(emptyList());assertTrue(h.current.isEmpty())
        h.undo();assertEquals(listOf(1,2,3,4,5),h.current)
        h.commit(listOf(8));assertFalse(h.canRedo)
    }
    @Test fun historyBounded() {
        val h=DrawingHistory<Int>(2)
        for(i in 1..5)h.commit(listOf(i))
        h.undo();h.undo();assertEquals(listOf(3),h.current);assertFalse(h.canUndo)
    }
}
