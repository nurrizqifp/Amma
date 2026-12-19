package id.amma.feature.gameplay.gesture

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.amma.R
import id.amma.core.designsystem.AmiriFont
import id.amma.core.designsystem.AmmaBackground
import id.amma.core.designsystem.AmmaIconButton
import id.amma.core.designsystem.AmmaIcons
import id.amma.core.designsystem.AmmaInk
import id.amma.core.designsystem.AmmaInkSecondary
import id.amma.core.designsystem.AmmaOnPrimaryContainer
import id.amma.core.designsystem.AmmaOutline
import id.amma.core.designsystem.AmmaPeachDark
import id.amma.core.designsystem.AmmaPrimary
import id.amma.core.designsystem.AmmaPrimaryContainer
import id.amma.core.designsystem.AmmaProgressBar
import id.amma.core.designsystem.AmmaSkyBlueDark
import id.amma.core.designsystem.AmmaSuccess
import id.amma.core.designsystem.AmmaSuccessContainer
import id.amma.core.designsystem.AmmaSuccessOnContainer
import id.amma.core.designsystem.AmmaSunshineDark
import id.amma.core.designsystem.AmmaSurface
import id.amma.core.designsystem.AmmaSurfaceSubtle
import id.amma.core.designsystem.AppTopBar
import id.amma.core.designsystem.ArabText
import id.amma.core.designsystem.PillShape
import id.amma.core.designsystem.PrimaryButton
import id.amma.core.designsystem.SectionCard
import id.amma.core.designsystem.SurahIconMedallion
import id.amma.core.designsystem.TileShape
import id.amma.core.designsystem.pressScale
import id.amma.core.feedback.Cue
import id.amma.core.feedback.LocalFeedback
import id.amma.core.locale.tr
import id.amma.domain.DrawingCurriculum
import id.amma.domain.DrawingHistory
import id.amma.domain.DrawingMode
import id.amma.domain.DrawingValidator
import id.amma.domain.HintLevel
import id.amma.domain.MechanicId
import id.amma.domain.TracePoint
import id.amma.domain.WritingCurriculum
import id.amma.domain.model.AgeGroup
import id.amma.domain.model.Surah
import id.amma.feature.nuri.NuriCompanionBar
import id.amma.feature.nuri.NuriState
import id.amma.feature.onboarding.AdaptiveHintCompanion
import id.amma.feature.onboarding.AnimatedGestureHand
import id.amma.feature.onboarding.GestureDemoType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class ArtMode(val key: String) {
    FREE("Gambar bebas"),
    COLOR("Warnai ilustrasi"),
    STAMP("Stempel");
}

private data class InkSegment(
    val strokeGroupId: Int,
    val from: Offset,
    val to: Offset,
    val ink: Color,
    val stamp: Int = -1,
    val width: Float = 8f,
)

private fun DrawScope.drawCreativeStamp(
    stamp: Int,
    center: Offset,
    radius: Float,
    ink: Color,
    image: ImageBitmap?,
) {
    if (image != null) {
        val scale = radius * 2 / maxOf(image.width, image.height)
        val width = (image.width * scale).toInt().coerceAtLeast(1)
        val height = (image.height * scale).toInt().coerceAtLeast(1)
        drawImage(
            image,
            dstOffset = IntOffset((center.x - width / 2f).toInt(), (center.y - height / 2f).toInt()),
            dstSize = IntSize(width, height),
        )
        return
    }

    if (stamp == 3) {
        val petals = Brush.radialGradient(
            listOf(androidx.compose.ui.graphics.lerp(ink, Color.White, 0.55f), ink),
            center = center - Offset(radius * 0.21f, radius * 0.28f),
            radius = radius * 1.2f,
        )
        repeat(5) { index ->
            val angle = index * 2 * PI / 5 - PI / 2
            val offset = Offset(cos(angle).toFloat(), sin(angle).toFloat()) * (radius * 0.51f)
            drawCircle(petals, radius * 0.45f, center + offset)
        }
        drawCircle(AmmaSunshineDark, radius * 0.33f, center)
        drawCircle(Color(0xFFFFD064), radius * 0.25f, center - Offset(radius * 0.04f, radius * 0.06f))
        return
    }

    val path = Path().apply {
        if (stamp == 0) {
            val points = List(10) { index ->
                val angle = index * PI / 5 - PI / 2
                val length = radius * if (index % 2 == 0) 1f else 0.49f
                center + Offset(cos(angle).toFloat(), sin(angle).toFloat()) * length
            }
            val start = points.first() + (points.last() - points.first()) * 0.23f
            moveTo(start.x, start.y)
            points.forEachIndexed { index, point ->
                val previous = points[(index + points.lastIndex) % points.size]
                val next = points[(index + 1) % points.size]
                val before = point + (previous - point) * 0.23f
                val after = point + (next - point) * 0.23f
                lineTo(before.x, before.y)
                quadraticTo(point.x, point.y, after.x, after.y)
            }
        } else {
            val (x, y) = center
            moveTo(x + radius * 0.25f, y - radius * 0.95f)
            cubicTo(x - radius, y - radius * 1.10f, x - radius * 1.36f, y + radius * 0.46f, x - radius * 0.55f, y + radius * 0.83f)
            cubicTo(x - radius * 0.05f, y + radius * 1.12f, x + radius * 0.72f, y + radius * 0.91f, x + radius * 0.90f, y + radius * 0.36f)
            cubicTo(x + radius * 0.20f, y + radius * 0.63f, x - radius * 0.32f, y - radius * 0.04f, x + radius * 0.25f, y - radius * 0.95f)
        }
        close()
    }
    drawPath(path, Brush.verticalGradient(
        colors = listOf(androidx.compose.ui.graphics.lerp(ink, Color.White, 0.44f), ink),
        startY = center.y - radius,
        endY = center.y + radius,
    ))
    drawPath(path, ink, style = Stroke(width = radius * 0.07f, join = StrokeJoin.Round))
}

@Composable
fun CreativeCanvas(
    surah: Surah,
    onDrawn: () -> Unit,
    initialMode: ArtMode = ArtMode.FREE,
    age: AgeGroup = AgeGroup.TUMBUH,
) {
    val context = LocalContext.current
    val feedback = LocalFeedback.current
    val haptic = LocalHapticFeedback.current
    val history = remember(surah.index) { DrawingHistory<InkSegment>() }
    var strokes by remember(surah.index) { mutableStateOf<List<InkSegment>>(emptyList()) }
    val pending = remember(surah.index) { mutableStateListOf<InkSegment>() }
    var nextGroupId by remember(surah.index) { mutableIntStateOf(1) }
    var confirmClear by remember { mutableStateOf(false) }

    fun sync() {
        strokes = history.current
    }

    fun commit() {
        if (pending.isNotEmpty()) {
            history.commit(strokes + pending)
            pending.clear()
            sync()
        }
    }

    var paletteIndex by remember { mutableIntStateOf(0) }
    var mode by remember(surah.index, initialMode) { mutableStateOf(initialMode) }
    var stamp by remember { mutableIntStateOf(0) }
    var brush by remember { mutableIntStateOf(1) }
    var eraser by remember { mutableStateOf(false) }
    var completedTriggered by remember(surah.index, initialMode) { mutableStateOf(false) }
    var wrongCheckCount by remember { mutableIntStateOf(0) }
    var hintLevel by remember { mutableStateOf(HintLevel.NONE) }

    val stampImages = remember(context) {
        mapOf(
            2 to ImageBitmap.imageResource(context.resources, R.drawable.nuri_happy),
        )
    }
    val prompt = remember(surah.index) { DrawingCurriculum.promptFor(surah.index) }

    var shake by remember { mutableStateOf(false) }
    val palette = listOf(AmmaPrimary, AmmaSuccess, AmmaSunshineDark, AmmaPeachDark, AmmaSkyBlueDark)
    val manager = remember(context) { context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager }
    val accelerometer = remember(manager) { manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }

    fun requestClear() {
        if (strokes.isNotEmpty() || pending.isNotEmpty()) confirmClear = true
    }

    val latestClear by rememberUpdatedState<() -> Unit>(::requestClear)
    val latestDrawn by rememberUpdatedState(onDrawn)

    // Evaluate current canvas strokes against guided or free rules
    val evaluation = remember(strokes, mode, surah.index, age) {
        val groupedStrokes = strokes
            .filter { it.stamp < 0 && it.ink != AmmaSurfaceSubtle }
            .groupBy { it.strokeGroupId }
            .values
            .map { segs ->
                buildList {
                    segs.forEachIndexed { i, seg ->
                        if (i == 0) add(TracePoint(seg.from.x, seg.from.y))
                        add(TracePoint(seg.to.x, seg.to.y))
                    }
                }
            }
        val stampCount = strokes.count { it.stamp >= 0 }
        when (mode) {
            ArtMode.COLOR -> DrawingValidator.evaluateGuided(groupedStrokes, prompt, age)
            ArtMode.FREE, ArtMode.STAMP -> DrawingValidator.evaluateFree(groupedStrokes, stampCount)
        }
    }

    LaunchedEffect(evaluation.accepted) {
        if (evaluation.accepted && !completedTriggered) {
            completedTriggered = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            latestDrawn()
        }
    }

    DisposableEffect(shake, accelerometer, confirmClear) {
        var last = 0L
        val listener = object : SensorEventListener {
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            override fun onSensorChanged(event: SensorEvent) {
                val v = event.values
                val magnitude = sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2])
                val now = SystemClock.elapsedRealtime()
                if (magnitude > 24f && now - last > 1000) {
                    last = now
                    latestClear()
                }
            }
        }
        if (shake && accelerometer != null && !confirmClear) {
            manager?.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        }
        onDispose { manager?.unregisterListener(listener) }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Minimal top context header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SurahIconMedallion(surah.index, Modifier.size(42.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (mode == ArtMode.COLOR) tr(prompt.titleKey) else surah.transliteration,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = AmmaInk,
                )
                if (mode == ArtMode.COLOR) {
                    Text(
                        text = surah.arabicName,
                        fontFamily = AmiriFont,
                        fontSize = 20.sp,
                        lineHeight = 26.sp,
                        color = AmmaInkSecondary,
                    )
                } else {
                    Text(
                        text = tr(mode.key),
                        style = MaterialTheme.typography.labelSmall,
                        color = AmmaInkSecondary,
                    )
                }
            }
            if (mode == ArtMode.COLOR) {
                val pct = (evaluation.regionCoverage * 100).toInt().coerceIn(0, 100)
                Surface(
                    shape = PillShape,
                    color = if (evaluation.accepted) AmmaSuccessContainer else AmmaPrimaryContainer,
                ) {
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (evaluation.accepted) AmmaSuccessOnContainer else AmmaOnPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }

        if (mode == ArtMode.COLOR) {
            AmmaProgressBar(
                progress = evaluation.regionCoverage,
                modifier = Modifier.fillMaxWidth(),
                fillColor = if (evaluation.accepted) AmmaSuccess else AmmaPrimary,
            )
            AdaptiveHintCompanion(
                mechanic = MechanicId.DRAWING_GUIDED,
                age = age,
                wrongAttempts = wrongCheckCount,
                teachingMessage = tr(prompt.hintKey),
                assistMessage = tr(evaluation.feedbackKey),
                demoType = GestureDemoType.FIRST_STROKE,
                onDemoVisibilityChanged = { hintLevel = it },
            )
        } else if (completedTriggered) {
            NuriCompanionBar(message = tr(evaluation.feedbackKey), state = NuriState.CORRECT)
        }

        // Main Drawing Surface
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(TileShape)
                .background(AmmaSurfaceSubtle)
                .border(1.5.dp, AmmaOutline, TileShape),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .semantics {
                        contentDescription = tr("Kanvas kreatif")
                        onClick(tr("Stempel")) {
                            if (!confirmClear && strokes.size < 2500) {
                                val center = Offset(0.5f, 0.5f)
                                val gid = nextGroupId++
                                history.commit(strokes + InkSegment(gid, center, center, palette[paletteIndex], stamp))
                                sync()
                                feedback?.play(Cue.POP)
                                true
                            } else false
                        }
                    }
                    .pointerInput(paletteIndex, stamp, brush, eraser, mode, surah.index, confirmClear) {
                        if (confirmClear) return@pointerInput
                        fun norm(p: Offset) = Offset(
                            (p.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f),
                            (p.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f),
                        )
                        val active = mutableMapOf<PointerId, Pair<Int, MutableList<InkSegment>>>()
                        val inkColor = if (eraser) AmmaSurfaceSubtle else palette[paletteIndex]
                        val strokeWidth = if (eraser) 20f else listOf(4f, 9f, 17f)[brush]

                        fun add(id: PointerId, from: Offset, to: Offset, isStamp: Boolean) {
                            if (strokes.size + pending.size >= 2500) return
                            val entry = active[id] ?: return
                            val line = InkSegment(
                                strokeGroupId = entry.first,
                                from = norm(from),
                                to = norm(to),
                                ink = inkColor,
                                stamp = if (isStamp && !eraser) stamp else -1,
                                width = strokeWidth,
                            )
                            entry.second.add(line)
                            pending.add(line)
                        }

                        fun finish(id: PointerId) {
                            val entry = active.remove(id) ?: return
                            val lines = entry.second
                            if (lines.isNotEmpty()) {
                                history.commit(history.current + lines)
                                pending.removeAll(lines.toSet())
                                sync()
                                if (mode == ArtMode.COLOR && !evaluation.accepted && strokes.isNotEmpty()) {
                                    wrongCheckCount++
                                }
                            }
                        }

                        awaitEachGesture {
                            commit()
                            val first = awaitFirstDown(requireUnconsumed = false)
                            first.consume()
                            active[first.id] = (nextGroupId++) to mutableListOf()
                            add(first.id, first.position, first.position, mode == ArtMode.STAMP)
                            if (mode == ArtMode.STAMP) feedback?.play(Cue.POP)
                            try {
                                do {
                                    val event = awaitPointerEvent()
                                    event.changes.forEach { c ->
                                        if (c.pressed) {
                                            if (!c.previousPressed && active.size < 5) {
                                                active[c.id] = (nextGroupId++) to mutableListOf()
                                                add(c.id, c.position, c.position, mode == ArtMode.STAMP)
                                                if (mode == ArtMode.STAMP) feedback?.play(Cue.POP)
                                            } else if (c.id in active && mode != ArtMode.STAMP &&
                                                (c.position - c.previousPosition).getDistance() > 1f
                                            ) {
                                                add(c.id, c.previousPosition, c.position, false)
                                            }
                                            c.consume()
                                        } else if (c.id in active) {
                                            finish(c.id)
                                        }
                                    }
                                } while (event.changes.any { it.pressed })
                            } finally {
                                active.keys.toList().forEach(::finish)
                            }
                        }
                    },
            ) {
                fun pixel(p: Offset) = Offset(p.x * size.width, p.y * size.height)

                // Render thematic vector silhouette for all 37 surahs in COLOR mode
                if (mode == ArtMode.COLOR) {
                    val outlineColor = AmmaInk.copy(alpha = 0.76f)
                    prompt.guideLines.forEach { line ->
                        if (line.size >= 2) {
                            val closed = line.first() == line.last()
                            val path = Path().apply {
                                val points = line.map { pixel(Offset(it.x, it.y)) }
                                moveTo(points.first().x, points.first().y)
                                for (i in 1 until points.lastIndex) {
                                    val before = points[i] + (points[i - 1] - points[i]) * 0.13f
                                    val after = points[i] + (points[i + 1] - points[i]) * 0.13f
                                    lineTo(before.x, before.y)
                                    quadraticTo(points[i].x, points[i].y, after.x, after.y)
                                }
                                lineTo(points.last().x, points.last().y)
                                if (closed) close()
                            }
                            if (closed) drawPath(path, AmmaPrimary.copy(alpha = 0.06f))
                            drawPath(
                                path = path,
                                color = outlineColor,
                                style = Stroke(
                                    width = 2.3.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round,
                                ),
                            )
                        }
                    }
                }

                // Render user strokes and stamps
                (strokes + pending).forEach { s ->
                    if (s.stamp >= 0) {
                        drawCreativeStamp(s.stamp, pixel(s.to), 23.dp.toPx(), s.ink, stampImages[s.stamp])
                    } else {
                        if (s.from == s.to) {
                            drawCircle(s.ink, s.width.dp.toPx() / 2f, pixel(s.to))
                        } else {
                            drawLine(s.ink, pixel(s.from), pixel(s.to), s.width.dp.toPx(), StrokeCap.Round)
                        }
                    }
                }
            }

            if (mode == ArtMode.COLOR && prompt.motifKey == "tawhid_book") {
                ArabText(
                    text = "اللَّهُ",
                    modifier = Modifier.align(Alignment.TopCenter),
                    fontSizeSp = 34,
                )
            }

            if (mode == ArtMode.COLOR && strokes.isEmpty() && pending.isEmpty() && hintLevel >= HintLevel.ANIMATED_GESTURE) {
                val firstLine = prompt.guideLines.firstOrNull().orEmpty()
                if (firstLine.size >= 2) {
                    AnimatedGestureHand(
                        demo = GestureDemoType.FIRST_STROKE,
                        tracePoints = firstLine.take(4),
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

        // Thumb-zone compact bottom dock: Mode switcher, Palette, Tools (Undo/Redo/Eraser/Brush/Clear)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ArtMode.entries.forEach { m ->
                val selected = mode == m
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .pressScale {
                            commit()
                            mode = m
                            eraser = false
                            feedback?.play(Cue.POP)
                        },
                    shape = TileShape,
                    color = if (selected) AmmaPrimaryContainer else AmmaSurface,
                    border = BorderStroke(1.5.dp, if (selected) AmmaPrimary else AmmaOutline),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)) {
                        Text(
                            text = tr(m.key),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (selected) AmmaOnPrimaryContainer else AmmaInkSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 5 large color swatches (>=48dp touch targets)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                palette.forEachIndexed { i, c ->
                    val chosen = !eraser && i == paletteIndex
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(c)
                            .border(if (chosen) 3.dp else 1.5.dp, if (chosen) AmmaInk else Color.White, CircleShape)
                            .semantics {
                                contentDescription = tr("Warna {0}", i + 1)
                                selected = chosen
                            }
                            .pressScale {
                                eraser = false
                                paletteIndex = i
                                feedback?.play(Cue.POP)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (chosen) Icon(AmmaIcons.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }

        }

        if (mode == ArtMode.STAMP) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Bintang", "Bulan", "Nuri", "Bunga").forEachIndexed { index, label ->
                    Surface(
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            .semantics {
                                contentDescription = tr(label)
                                selected = stamp == index
                            }
                            .pressScale {
                                commit()
                                stamp = index
                                eraser = false
                                feedback?.play(Cue.POP)
                            },
                        shape = TileShape,
                        color = if (stamp == index) AmmaPrimaryContainer else AmmaSurface,
                        border = BorderStroke(1.5.dp, if (stamp == index) AmmaPrimary else AmmaOutline),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Canvas(Modifier.size(30.dp)) {
                                drawCreativeStamp(index, center, size.minDimension * 0.44f, palette[paletteIndex], stampImages[index])
                            }
                        }
                    }
                }
            }
        }

        // Ergonomic bottom action buttons with distinct icons (Brush/Eraser/Undo/Redo/Clear)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AmmaIconButton(
                icon = AmmaIcons.Brush,
                contentDescription = tr("Ukuran kuas {0}", brush + 1),
                onClick = {
                    commit()
                    eraser = false
                    brush = (brush + 1) % 3
                    feedback?.play(Cue.POP)
                },
                size = 48.dp,
                containerColor = if (!eraser) AmmaPrimaryContainer else AmmaSurface,
                iconTint = AmmaOnPrimaryContainer,
            )
            AmmaIconButton(
                icon = AmmaIcons.Eraser,
                contentDescription = tr("Penghapus"),
                onClick = {
                    commit()
                    eraser = !eraser
                    feedback?.play(Cue.POP)
                },
                size = 48.dp,
                containerColor = if (eraser) AmmaPrimaryContainer else AmmaSurface,
                iconTint = if (eraser) AmmaOnPrimaryContainer else AmmaInk,
            )
            AmmaIconButton(
                icon = AmmaIcons.Undo,
                contentDescription = tr("Urungkan goresan"),
                onClick = { commit(); history.undo(); sync() },
                enabled = history.canUndo,
                size = 48.dp,
            )
            AmmaIconButton(
                icon = AmmaIcons.Redo,
                contentDescription = tr("Ulangi goresan"),
                onClick = { commit(); history.redo(); sync() },
                enabled = history.canRedo,
                size = 48.dp,
            )
            AmmaIconButton(
                icon = AmmaIcons.Close,
                contentDescription = tr("Hapus gambar"),
                onClick = ::requestClear,
                enabled = strokes.isNotEmpty(),
                size = 48.dp,
            )
        }

        if (confirmClear) {
            AlertDialog(
                onDismissRequest = { confirmClear = false },
                title = { Text(tr("Hapus gambar?")) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(tr("Seluruh gambar akan dihapus. Kamu masih bisa mengurungkannya."))
                        if (accelerometer != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = tr("Goyang untuk hapus"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AmmaInkSecondary,
                                    modifier = Modifier.weight(1f),
                                )
                                Switch(
                                    checked = shake,
                                    onCheckedChange = { shake = it },
                                    modifier = Modifier.semantics { contentDescription = tr("Goyang untuk hapus") },
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        pending.clear()
                        history.commit(emptyList())
                        sync()
                        confirmClear = false
                        completedTriggered = false
                        feedback?.play(Cue.SWIPE)
                    }) { Text(tr("Hapus gambar")) }
                },
                dismissButton = {
                    TextButton(onClick = { confirmClear = false }) { Text(tr("Kembali")) }
                },
            )
        }
    }
}

@Composable
fun GestureStudio(
    surah: Surah,
    easy: Boolean,
    onBack: () -> Unit,
    age: AgeGroup = if (easy) AgeGroup.KECIL else AgeGroup.TUMBUH,
) {
    var mode by remember { mutableStateOf<GestureActivity?>(null) }
    var selection by remember { mutableStateOf<String?>(null) }
    var chooseLetter by remember { mutableStateOf(false) }

    BackHandler(mode != null) { mode = null }

    Column(Modifier.fillMaxSize().background(AmmaBackground)) {
        AppTopBar(tr("Studio Nuri"), surah.transliteration, onBack = { if (mode != null) mode = null else onBack() })
        if (mode == null) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                listOf(
                    tr("Huruf & Ayat") to listOf(GestureActivity.TRACE, GestureActivity.HARAKAT, GestureActivity.FLING),
                    tr("Gerak & Kreatif") to listOf(GestureActivity.SCRATCH, GestureActivity.ROTATE, GestureActivity.RHYTHM, GestureActivity.DRAW),
                ).forEach { (groupTitle, items) ->
                    Text(
                        text = groupTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = AmmaInk,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    items.forEach { activity ->
                        SectionCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                if (activity == GestureActivity.TRACE) {
                                    selection = null
                                    chooseLetter = true
                                } else {
                                    mode = activity
                                }
                            },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = when (activity) {
                                        GestureActivity.TRACE -> AmmaIcons.Pen
                                        GestureActivity.HARAKAT -> AmmaIcons.Translate
                                        GestureActivity.SCRATCH -> AmmaIcons.Sparkle
                                        GestureActivity.ROTATE -> AmmaIcons.Refresh
                                        GestureActivity.RHYTHM -> AmmaIcons.VolumeUp
                                        GestureActivity.FLING -> AmmaIcons.ChevronDown
                                        GestureActivity.DRAW -> AmmaIcons.Brush
                                    },
                                    contentDescription = null,
                                    tint = AmmaPrimary,
                                )
                                Text(tr(activity.titleKey), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                Icon(AmmaIcons.ChevronRight, contentDescription = null)
                            }
                        }
                    }
                }
            }
        } else {
            GestureChallenge(
                mode = mode!!,
                surah = surah,
                easy = easy,
                onComplete = { mode = null },
                modifier = Modifier.weight(1f),
                age = age,
                writingSelection = selection,
                artMode = if (mode == GestureActivity.DRAW) ArtMode.FREE else ArtMode.COLOR,
            )
        }

        if (chooseLetter) {
            AlertDialog(
                onDismissRequest = { chooseLetter = false },
                title = { Text(tr("Pilih huruf")) },
                text = {
                    Column(
                        modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PrimaryButton(
                            label = tr("Latihan surah"),
                            onClick = {
                                selection = null
                                chooseLetter = false
                                mode = GestureActivity.TRACE
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        (WritingCurriculum.letters.keys.map { it.toString() } + WritingCurriculum.harakat.keys).chunked(4).forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                row.forEach { letter ->
                                    SectionCard(
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            selection = letter
                                            chooseLetter = false
                                            mode = GestureActivity.TRACE
                                        },
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            ArabText(
                                                text = if (letter in WritingCurriculum.harakat) "◌$letter" else letter,
                                                fontSizeSp = 28,
                                            )
                                        }
                                    }
                                }
                                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { chooseLetter = false }) { Text(tr("Kembali")) }
                },
            )
        }
    }
}
