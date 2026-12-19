package id.amma.domain

import kotlin.math.hypot

/** Normalized geometry, independently testable; no scripture is drawn from approximated paths. */
data class TracePoint(val x: Float, val y: Float) {
    fun distance(other: TracePoint) = hypot(x-other.x, y-other.y)
}
data class LetterPattern(val letter: String, val points: List<TracePoint>)
object GestureTraining {
    private fun p(x: Float,y: Float)=TracePoint(x,y)
    val letters = listOf(
        LetterPattern("ا", listOf(p(.5f,.18f),p(.5f,.32f),p(.5f,.46f),p(.5f,.60f),p(.5f,.74f))),
        LetterPattern("ل", listOf(p(.65f,.16f),p(.65f,.31f),p(.65f,.46f),p(.64f,.61f),p(.57f,.76f),p(.42f,.81f),p(.29f,.76f),p(.24f,.65f))),
        LetterPattern("د", listOf(p(.54f,.29f),p(.62f,.40f),p(.68f,.53f),p(.64f,.62f),p(.50f,.68f),p(.35f,.68f))),
        LetterPattern("ر", listOf(p(.65f,.40f),p(.65f,.53f),p(.60f,.66f),p(.49f,.77f),p(.33f,.82f)))
    )
    fun letterFor(text: String): LetterPattern =
        letters.firstOrNull { it.letter in text } ?: letters.first()

    /** Waypoints must be visited in order; jumping past required points never earns completion. */
    fun advance(pattern: LetterPattern,next:Int,point:TracePoint,tolerance:Float): Int =
        if(next in pattern.points.indices && pattern.points[next].distance(point) <= tolerance) next+1 else next

    fun scratchCell(x:Float,y:Float,cols:Int,rows:Int):Int? =
        if(x in 0f..1f && y in 0f..1f) (y*rows).toInt().coerceAtMost(rows-1)*cols+(x*cols).toInt().coerceAtMost(cols-1) else null

    fun rotationAligned(degrees:Float):Boolean {
        val angle=((degrees%360)+360)%360
        return angle<=12 || angle>=348
    }
}

/** In-progress stroke can only follow the current directed segment. */
data class TraceAttempt(val next: Int = 0, val previous: TracePoint? = null, val fraction: Float = 0f)
object TraceValidator {
    fun begin(pattern: LetterPattern, next: Int, point: TracePoint, tolerance: Float): TraceAttempt {
        if (next >= pattern.points.size) return TraceAttempt(next)
        val start = pattern.points[(next - 1).coerceAtLeast(0)]
        return if (start.distance(point) <= tolerance * .65f)
            TraceAttempt(next.coerceAtLeast(1), start) else TraceAttempt(next)
    }

    fun step(pattern: LetterPattern, attempt: TraceAttempt, point: TracePoint, tolerance: Float): TraceAttempt {
        val previous = attempt.previous ?: return attempt
        val i = attempt.next
        if (i !in 1 until pattern.points.size) return attempt
        val a = pattern.points[i-1]
        val b = pattern.points[i]
        val dx = b.x-a.x; val dy = b.y-a.y
        val lenSq = dx*dx+dy*dy
        if (lenSq < 1e-6f) return if (point.distance(b) <= tolerance) TraceAttempt(i+1, point) else TraceAttempt(i)
        val t = ((point.x-a.x)*dx+(point.y-a.y)*dy)/lenSq
        val projected = TracePoint(a.x+dx*t.coerceIn(0f,1f),a.y+dy*t.coerceIn(0f,1f))
        if (point.distance(projected) > tolerance || t < attempt.fraction-.16f ||
            previous.distance(point) > .13f || t < -.2f || t > 1.35f) return TraceAttempt(i)
        return if (t >= .85f && point.distance(b) < tolerance*.6f)
            TraceAttempt(i+1, point) else TraceAttempt(i,point,maxOf(attempt.fraction,t))
    }
}

/** Bounded snapshot history: one undo/redo per completed gesture, including confirmed clear. */
class DrawingHistory<T>(private val limit: Int = 24) {
    private val past = ArrayDeque<List<T>>()
    private val future = ArrayDeque<List<T>>()
    var current: List<T> = emptyList()
        private set
    val canUndo get() = past.isNotEmpty()
    val canRedo get() = future.isNotEmpty()
    fun commit(next: List<T>) {
        if (next == current) return
        past.addLast(current)
        if (past.size > limit) past.removeFirst()
        current = next.toList()
        future.clear()
    }
    fun undo() { if (canUndo) { future.addLast(current); current=past.removeLast() } }
    fun redo() { if (canRedo) { past.addLast(current); current=future.removeLast() } }
}

fun badgeAligned(angle: Float, scale: Float, x: Float, y: Float): Boolean =
    GestureTraining.rotationAligned(angle) && scale in .88f..1.12f && hypot(x,y) <= .085f
