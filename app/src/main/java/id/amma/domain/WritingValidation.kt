package id.amma.domain

import id.amma.domain.model.AgeGroup
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

enum class WritingAssistLevel(val stepIndex: Int, private val rawLabel: String) {
    GUIDED_TRACE(0, "Panduan"),
    GHOST_TRACE(1, "Bayangan"),
    PARTIAL_REFERENCE(2, "Titik"),
    INDEPENDENT(3, "Mandiri");

    val label: String get() = id.amma.core.locale.tr(rawLabel)
}

enum class StrokeFeedback(private val rawMessage: String) {
    GOOD("Bagus! Goresan tepat."),
    TOO_SHORT("Tarik garisnya sampai selesai."),
    WRONG_START("Mulai dari titik awal berwarna."),
    WRONG_DIRECTION("Ikuti arah panah ya!"),
    OFF_PATH("Dekatkan goresan ke jalur huruf."),
    INCOMPLETE("Lanjutkan hingga ujung garis."),
    TOO_MESSY("Tulis satu goresan yang rapi.");

    val message: String get() = id.amma.core.locale.tr(rawMessage)
}

data class StrokeValidationResult(
    val accepted: Boolean,
    val coverage: Float,
    val meanError: Float,
    val feedback: StrokeFeedback,
)

/**
 * Pure Kotlin geometry validation engine for children's Arabic writing.
 * Balances developmental motor tolerance against rejecting single dots/scribbles on multi-point strokes.
 */
object WritingValidator {
    private const val RESAMPLE_COUNT = 32

    fun pathLength(points: List<TracePoint>): Float {
        if (points.size < 2) return 0f
        var sum = 0f
        for (i in 1 until points.size) {
            sum += points[i - 1].distance(points[i])
        }
        return sum
    }

    fun resample(points: List<TracePoint>, count: Int = RESAMPLE_COUNT): List<TracePoint> {
        if (points.isEmpty()) return emptyList()
        if (points.size == 1 || count <= 1) return listOf(points.first())
        val total = pathLength(points)
        if (total < 1e-5f) return List(count) { points.first() }
        val step = total / (count - 1)
        val out = ArrayList<TracePoint>(count)
        out.add(points.first())
        var acc = 0f
        var idx = 1
        var prev = points.first()
        while (idx < points.size && out.size < count - 1) {
            val cur = points[idx]
            val seg = prev.distance(cur)
            if (acc + seg >= step) {
                val ratio = ((step - acc) / max(seg, 1e-6f)).coerceIn(0f, 1f)
                val interp = TracePoint(
                    prev.x + (cur.x - prev.x) * ratio,
                    prev.y + (cur.y - prev.y) * ratio,
                )
                out.add(interp)
                prev = interp
                acc = 0f
            } else {
                acc += seg
                prev = cur
                idx++
            }
        }
        while (out.size < count) {
            out.add(points.last())
        }
        return out
    }

    fun validateStroke(
        drawn: List<TracePoint>,
        target: List<TracePoint>,
        age: AgeGroup,
        assistLevel: WritingAssistLevel = WritingAssistLevel.GUIDED_TRACE,
    ): StrokeValidationResult {
        if (target.isEmpty() || drawn.isEmpty()) {
            return StrokeValidationResult(false, 0f, 1f, StrokeFeedback.TOO_SHORT)
        }

        // Single-point target (dot / nuqtah): allow tap/short dot near target center, reject wide scribble.
        if (target.size == 1) {
            val center = target.first()
            val dotLen = pathLength(drawn)
            if (dotLen > 0.28f) {
                return StrokeValidationResult(false, 0f, dotLen, StrokeFeedback.TOO_MESSY)
            }
            val cx = drawn.map { it.x }.average().toFloat()
            val cy = drawn.map { it.y }.average().toFloat()
            val dist = TracePoint(cx, cy).distance(center)
            val dotTol = when (age) {
                AgeGroup.KECIL -> 0.145f
                AgeGroup.TUMBUH -> 0.115f
                AgeGroup.MANDIRI -> 0.095f
            } + if (assistLevel == WritingAssistLevel.INDEPENDENT) 0.03f else 0f
            return if (dist <= dotTol) {
                StrokeValidationResult(true, 1f, dist, StrokeFeedback.GOOD)
            } else {
                StrokeValidationResult(false, 0f, dist, StrokeFeedback.OFF_PATH)
            }
        }

        // Multi-point stroke: single touch or tiny dot must NEVER complete it.
        val targetLen = pathLength(target)
        val drawnLen = pathLength(drawn)
        if (drawn.size < 4 || drawnLen < targetLen * 0.45f || drawnLen < 0.08f) {
            return StrokeValidationResult(false, 0f, 1f, StrokeFeedback.TOO_SHORT)
        }
        if (drawnLen > targetLen * 2.65f + 0.15f) {
            return StrokeValidationResult(false, 0f, 1f, StrokeFeedback.TOO_MESSY)
        }

        val baseTol = when (age) {
            AgeGroup.KECIL -> 0.125f
            AgeGroup.TUMBUH -> 0.100f
            AgeGroup.MANDIRI -> 0.082f
        }
        val modeBonus = when (assistLevel) {
            WritingAssistLevel.GUIDED_TRACE -> 0f
            WritingAssistLevel.GHOST_TRACE -> 0.012f
            WritingAssistLevel.PARTIAL_REFERENCE -> 0.022f
            WritingAssistLevel.INDEPENDENT -> 0.045f
        }
        val tol = baseTol + modeBonus

        // In Independent mode, allow mild translation/scale shift relative to target centroid.
        val normalizedDrawn = if (assistLevel == WritingAssistLevel.INDEPENDENT) {
            alignTranslationForIndependent(drawn, target)
        } else {
            drawn
        }

        val rsDrawn = resample(normalizedDrawn, RESAMPLE_COUNT)
        val rsTarget = resample(target, RESAMPLE_COUNT)

        // Start point check
        val startDist = normalizedDrawn.first().distance(target.first())
        val startTol = tol * 1.35f
        if (startDist > startTol) {
            // Distinguish reversed stroke vs wrong start
            val endDistFromTargetStart = normalizedDrawn.last().distance(target.first())
            val startDistFromTargetEnd = normalizedDrawn.first().distance(target.last())
            val fb = if (startDistFromTargetEnd <= startTol && endDistFromTargetStart <= startTol) {
                StrokeFeedback.WRONG_DIRECTION
            } else {
                StrokeFeedback.WRONG_START
            }
            return StrokeValidationResult(false, 0f, startDist, fb)
        }

        // Direction similarity: average local tangent cosine across resampled curve + net end-to-end alignment
        var dotSum = 0f
        for (i in 0 until RESAMPLE_COUNT - 1) {
            val ax = rsDrawn[i + 1].x - rsDrawn[i].x
            val ay = rsDrawn[i + 1].y - rsDrawn[i].y
            val bx = rsTarget[i + 1].x - rsTarget[i].x
            val by = rsTarget[i + 1].y - rsTarget[i].y
            val aLen = hypot(ax, ay)
            val bLen = hypot(bx, by)
            if (aLen > 1e-5f && bLen > 1e-5f) {
                dotSum += (ax * bx + ay * by) / (aLen * bLen)
            }
        }
        val meanCos = dotSum / (RESAMPLE_COUNT - 1)
        if (meanCos < 0.08f) {
            return StrokeValidationResult(false, 0f, 1f, StrokeFeedback.WRONG_DIRECTION)
        }

        // Bidirectional shape proximity & coverage
        var targetCovered = 0
        var targetErrSum = 0f
        for (tp in rsTarget) {
            var minD = Float.MAX_VALUE
            for (dp in rsDrawn) {
                val d = tp.distance(dp)
                if (d < minD) minD = d
            }
            targetErrSum += minD
            if (minD <= tol) targetCovered++
        }
        val coverage = targetCovered.toFloat() / RESAMPLE_COUNT

        var drawnOnTrack = 0
        var drawnErrSum = 0f
        for (dp in rsDrawn) {
            var minD = Float.MAX_VALUE
            for (tp in rsTarget) {
                val d = dp.distance(tp)
                if (d < minD) minD = d
            }
            drawnErrSum += minD
            if (minD <= tol * 1.15f) drawnOnTrack++
        }
        val onTrackRatio = drawnOnTrack.toFloat() / RESAMPLE_COUNT
        val meanErr = (targetErrSum + drawnErrSum) / (2f * RESAMPLE_COUNT)

        val requiredCoverage = when (age) {
            AgeGroup.KECIL -> 0.72f
            AgeGroup.TUMBUH -> 0.78f
            AgeGroup.MANDIRI -> 0.82f
        }
        val requiredOnTrack = when (age) {
            AgeGroup.KECIL -> 0.68f
            AgeGroup.TUMBUH -> 0.74f
            AgeGroup.MANDIRI -> 0.78f
        }

        if (onTrackRatio < requiredOnTrack) {
            return StrokeValidationResult(false, coverage, meanErr, StrokeFeedback.OFF_PATH)
        }
        if (coverage < requiredCoverage) {
            return StrokeValidationResult(false, coverage, meanErr, StrokeFeedback.INCOMPLETE)
        }
        return StrokeValidationResult(true, coverage, meanErr, StrokeFeedback.GOOD)
    }

    private fun alignTranslationForIndependent(
        drawn: List<TracePoint>,
        target: List<TracePoint>,
    ): List<TracePoint> {
        val dcx = drawn.map { it.x }.average().toFloat()
        val dcy = drawn.map { it.y }.average().toFloat()
        val tcx = target.map { it.x }.average().toFloat()
        val tcy = target.map { it.y }.average().toFloat()
        // Allow gentle offset shift (clamped to 0.14) so huge displacement still fails
        val shiftX = (tcx - dcx).coerceIn(-0.14f, 0.14f)
        val shiftY = (tcy - dcy).coerceIn(-0.14f, 0.14f)
        return drawn.map { TracePoint(it.x + shiftX, it.y + shiftY) }
    }

    fun boundingBox(points: List<TracePoint>): Float {
        if (points.size < 2) return 0f
        var minX = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        for (p in points) {
            minX = min(minX, p.x)
            maxX = max(maxX, p.x)
            minY = min(minY, p.y)
            maxY = max(maxY, p.y)
        }
        return max(maxX - minX, maxY - minY)
    }
}
