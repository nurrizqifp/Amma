package id.amma.feature.gameplay.gesture

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.amma.core.audio.LocalAudioCoordinator
import id.amma.core.designsystem.AmmaIcons
import id.amma.core.designsystem.AmmaInk
import id.amma.core.designsystem.AmmaInkSecondary
import id.amma.core.designsystem.AmmaOnPrimaryContainer
import id.amma.core.designsystem.AmmaOutline
import id.amma.core.designsystem.AmmaPrimary
import id.amma.core.designsystem.AmmaPrimaryContainer
import id.amma.core.designsystem.AmmaProgressBar
import id.amma.core.designsystem.AmmaSuccess
import id.amma.core.designsystem.AmmaSuccessDark
import id.amma.core.designsystem.AmmaSurface
import id.amma.core.designsystem.AmmaWarmAccent
import id.amma.core.designsystem.PillShape
import id.amma.core.designsystem.TileShape
import id.amma.core.designsystem.pressScale
import id.amma.core.designsystem.shakeOnError
import id.amma.core.feedback.Cue
import id.amma.core.feedback.LocalFeedback
import id.amma.core.locale.tr
import id.amma.domain.HintLevel
import id.amma.domain.MechanicId
import id.amma.domain.StrokeFeedback
import id.amma.domain.TracePoint
import id.amma.domain.WritingAssistLevel
import id.amma.domain.WritingCurriculum
import id.amma.domain.WritingExercise
import id.amma.domain.WritingValidator
import id.amma.domain.model.AgeGroup
import id.amma.domain.model.Surah
import id.amma.core.designsystem.ArabText
import id.amma.feature.onboarding.AdaptiveHintCompanion
import id.amma.feature.onboarding.AnimatedGestureHand
import id.amma.feature.onboarding.GestureDemoType

private val LETTER_SPOKEN_NAMES = mapOf(
    'ا' to "Alif", 'ب' to "Ba", 'ت' to "Ta", 'ث' to "Tsa", 'ج' to "Jim", 'ح' to "Ha",
    'خ' to "Kho", 'د' to "Dal", 'ذ' to "Dzal", 'ر' to "Ra", 'ز' to "Zai", 'س' to "Sin",
    'ش' to "Syin", 'ص' to "Shad", 'ض' to "Dhad", 'ط' to "Tha", 'ظ' to "Zha", 'ع' to "Ain",
    'غ' to "Ghain", 'ف' to "Fa", 'ق' to "Qaf", 'ك' to "Kaf", 'ل' to "Lam", 'م' to "Mim",
    'ن' to "Nun", 'ه' to "Ha", 'و' to "Wau", 'ي' to "Ya",
)

private val HARAKAT_SPOKEN_NAMES = mapOf(
    "َ" to "Fathah", "ِ" to "Kasrah", "ُ" to "Dammah", "ْ" to "Sukun", "ّ" to "Syaddah",
)

/**
 * Unified age-adaptive Arabic writing screen with square distortion-free canvas, live ink trail,
 * progressive scaffolding levels, animated stroke direction cue, and geometry validation.
 */
@Composable
fun WritingPractice(
    surah: Surah,
    age: AgeGroup,
    done: Boolean,
    onComplete: () -> Unit,
    selection: String? = null,
) {
    val exercises = remember(surah.index, age, selection) {
        if (selection == null) {
            WritingCurriculum.plan(surah, age)
        } else {
            val strokes = WritingCurriculum.letters[selection.firstOrNull()]
                ?: WritingCurriculum.harakat[selection]
                ?: WritingCurriculum.letters.values.first()
            listOf(WritingExercise(selection, strokes, word = false, defaultAssist = WritingAssistLevel.GUIDED_TRACE))
        }
    }

    var exerciseIdx by rememberSaveable(surah.index, age, selection) { mutableIntStateOf(0) }
    val safeExIdx = exerciseIdx.coerceIn(0, exercises.lastIndex)
    val exercise = exercises[safeExIdx]

    var strokeIdx by rememberSaveable(surah.index, age, selection, safeExIdx) { mutableIntStateOf(0) }
    val safeStrokeIdx = strokeIdx.coerceIn(0, exercise.strokes.lastIndex)
    val activeStroke = exercise.strokes[safeStrokeIdx]

    var assistLevel by remember(surah.index, age, selection, safeExIdx) {
        mutableStateOf(exercise.defaultAssist)
    }
    var wrongCount by remember(surah.index, selection, safeExIdx, safeStrokeIdx) { mutableIntStateOf(0) }
    var feedbackMsg by remember(surah.index, selection, safeExIdx, safeStrokeIdx) {
        mutableStateOf<String?>(null)
    }
    var currentHintLevel by remember { mutableStateOf(HintLevel.NONE) }

    val activeInkPoints = remember { mutableStateListOf<TracePoint>() }
    val cue = LocalFeedback.current
    val audioCoord = LocalAudioCoordinator.current
    val latestOnComplete by rememberUpdatedState(onComplete)

    val spokenTarget = remember(exercise.label) {
        HARAKAT_SPOKEN_NAMES[exercise.label]
            ?: LETTER_SPOKEN_NAMES[exercise.label.firstOrNull()]
            ?: exercise.label
    }

    LaunchedEffect(safeExIdx, selection) {
        activeInkPoints.clear()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Centered target prompt (no dead TTS speaker button)
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ArabText(
                text = if (exercise.label in WritingCurriculum.harakat) "◌${exercise.label}" else exercise.label,
                fontSizeSp = if (exercise.word) 38 else 48,
            )
            if (!exercise.word) {
                Text(
                    text = spokenTarget,
                    style = MaterialTheme.typography.labelMedium,
                    color = AmmaInkSecondary,
                )
            }
        }

        AmmaProgressBar(
            progress = (safeExIdx + (safeStrokeIdx.toFloat() / exercise.strokes.size)) / exercises.size,
            modifier = Modifier.fillMaxWidth(),
        )

        AdaptiveHintCompanion(
            mechanic = MechanicId.WRITING,
            age = age,
            wrongAttempts = wrongCount,
            teachingMessage = feedbackMsg ?: tr("Ikuti panah dari titik awal ke ujung."),
            assistMessage = feedbackMsg ?: tr("Mulai dari titik ungu lalu tarik perlahan mengikuti jalur."),
            interactionSerial = safeExIdx * 10 + safeStrokeIdx,
            audioAllowed = audioCoord?.isRecitationActive != true,
            onDemoVisibilityChanged = { currentHintLevel = it },
        )

        // Square distortion-free writing arena
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .aspectRatio(1f, matchHeightConstraintsFirst = true)
                    .fillMaxSize()
                    .clip(TileShape)
                    .background(AmmaPrimaryContainer.copy(alpha = 0.25f))
                    .border(1.5.dp, AmmaOutline, TileShape)
                    .semantics { contentDescription = tr("Area menulis huruf") },
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(safeExIdx, safeStrokeIdx, age, assistLevel, done) {
                            if (done) return@pointerInput
                            fun norm(p: Offset): TracePoint = TracePoint(
                                (p.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f),
                                (p.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f),
                            )
                            awaitEachGesture {
                                val first = awaitFirstDown(requireUnconsumed = false)
                                first.consume()
                                activeInkPoints.clear()
                                activeInkPoints.add(norm(first.position))

                                do {
                                    val event = awaitPointerEvent()
                                    val touch = event.changes.firstOrNull { it.id == first.id } ?: break
                                    if (touch.pressed) {
                                        if ((touch.position - touch.previousPosition).getDistance() >= 2.dp.toPx()) {
                                            activeInkPoints.add(norm(touch.position))
                                        }
                                        touch.consume()
                                    } else {
                                        touch.consume()
                                        break
                                    }
                                } while (true)

                                val res = WritingValidator.validateStroke(
                                    drawn = activeInkPoints.toList(),
                                    target = activeStroke,
                                    age = age,
                                    assistLevel = assistLevel,
                                )
                                if (res.accepted) {
                                    cue?.play(Cue.POP)
                                    feedbackMsg = null
                                    activeInkPoints.clear()
                                    if (safeStrokeIdx + 1 < exercise.strokes.size) {
                                        strokeIdx = safeStrokeIdx + 1
                                    } else if (safeExIdx + 1 < exercises.size) {
                                        exerciseIdx = safeExIdx + 1
                                        strokeIdx = 0
                                    } else {
                                        latestOnComplete()
                                    }
                                } else {
                                    wrongCount++
                                    cue?.play(Cue.RETRY)
                                    feedbackMsg = res.feedback.message
                                    // Keep bad trace briefly clear after feedback? Clear so child retries cleanly
                                    activeInkPoints.clear()
                                }
                            }
                        },
                ) {
                    fun px(p: TracePoint) = Offset(p.x * size.width, p.y * size.height)

                    // 1. Reference guide according to progressive assistLevel
                    val guideAlpha = when (assistLevel) {
                        WritingAssistLevel.GUIDED_TRACE -> 0.85f
                        WritingAssistLevel.GHOST_TRACE -> 0.35f
                        WritingAssistLevel.PARTIAL_REFERENCE -> 0.14f
                        WritingAssistLevel.INDEPENDENT -> 0f
                    }
                    exercise.strokes.forEachIndexed { idx, strokePts ->
                        val isCompleted = idx < safeStrokeIdx || done
                        val isActive = idx == safeStrokeIdx && !done
                        val drawGuide = isCompleted || guideAlpha > 0f || (assistLevel == WritingAssistLevel.PARTIAL_REFERENCE && isActive)
                        if (drawGuide) {
                            val strokeColor = if (isCompleted) AmmaSuccess else AmmaOutline.copy(alpha = guideAlpha.coerceAtLeast(if (isCompleted) 1f else 0f))
                            if (strokePts.size == 1) {
                                if (isCompleted || guideAlpha > 0f || isActive) {
                                    drawCircle(
                                        color = if (isCompleted) AmmaSuccess else AmmaPrimary.copy(alpha = guideAlpha.coerceAtLeast(0.4f)),
                                        radius = 9.dp.toPx(),
                                        center = px(strokePts.first()),
                                    )
                                }
                            } else if (isCompleted || guideAlpha > 0f) {
                                val path = Path().apply {
                                    strokePts.forEachIndexed { i, p ->
                                        val o = px(p)
                                        if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y)
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = strokeColor,
                                    style = Stroke(
                                        width = if (isCompleted) 8.dp.toPx() else 7.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round,
                                        pathEffect = if (!isCompleted && assistLevel != WritingAssistLevel.GUIDED_TRACE) {
                                            PathEffect.dashPathEffect(floatArrayOf(12f, 12f))
                                        } else null,
                                    ),
                                )
                            }
                        }
                    }

                    // 2. Start anchor dot + directional arrow for active stroke
                    if (!done) {
                        val startPt = px(activeStroke.first())
                        drawCircle(AmmaPrimary.copy(alpha = 0.24f), 14.dp.toPx(), startPt)
                        drawCircle(AmmaPrimary, 7.dp.toPx(), startPt)
                        if (activeStroke.size >= 2) {
                            val nextPt = px(activeStroke[1])
                            drawLine(
                                color = AmmaWarmAccent.copy(alpha = 0.85f),
                                start = startPt,
                                end = nextPt,
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            val endPt = px(activeStroke.last())
                            drawCircle(AmmaSuccessDark.copy(alpha = 0.55f), 5.dp.toPx(), endPt)
                        }
                    }

                    // 3. Real-time user ink trail
                    if (activeInkPoints.size >= 2) {
                        val inkPath = Path().apply {
                            activeInkPoints.forEachIndexed { i, p ->
                                val o = px(p)
                                if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y)
                            }
                        }
                        drawPath(
                            path = inkPath,
                            color = AmmaPrimary,
                            style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                    } else if (activeInkPoints.size == 1) {
                        drawCircle(AmmaPrimary, 6.dp.toPx(), px(activeInkPoints.first()))
                    }
                }

                // Animated trace hand cue when learner is unfamiliar or stuck on a multi-point stroke
                if (!done && activeStroke.size >= 2 && activeInkPoints.isEmpty() && currentHintLevel >= HintLevel.ANIMATED_GESTURE) {
                    AnimatedGestureHand(
                        demo = GestureDemoType.TRACE_STROKE,
                        tracePoints = activeStroke,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

        // Thumb-zone compact bottom bar: progressive assist selector + stroke counter (NO zero-trace cheat button)
        Row(
            modifier = Modifier.fillMaxWidth().shakeOnError(wrongCount),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "${safeExIdx + 1}/${exercises.size} · ${safeStrokeIdx + 1}/${exercise.strokes.size}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = AmmaInk,
            )

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
            ) {
                WritingAssistLevel.entries.forEach { lvl ->
                    val selected = assistLevel == lvl
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .pressScale { assistLevel = lvl },
                        shape = PillShape,
                        color = if (selected) AmmaPrimaryContainer else AmmaSurface,
                        border = BorderStroke(1.5.dp, if (selected) AmmaPrimary else AmmaOutline),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = lvl.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (selected) AmmaOnPrimaryContainer else AmmaInkSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}
