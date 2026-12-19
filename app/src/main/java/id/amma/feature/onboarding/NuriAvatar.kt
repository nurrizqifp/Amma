package id.amma.feature.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.res.painterResource
import id.amma.R
import id.amma.core.designsystem.AmmaMidnightBlue
import id.amma.core.locale.tr

/**
 * Renders transparent Nuri pose sprites with a soft contact shadow and clean ear-base costume accessories
 * that complement the character art without overlapping Nuri's scarf.
 */
@Composable
fun NuriAvatar(
    modifier: Modifier = Modifier,
    style: Int = LocalLearnerProfile.current.avatar,
    pose: Int = R.drawable.rabbit,
    contentDescription: String? = tr("Nuri"),
    showContactShadow: Boolean = true,
) {
    Box(modifier) {
        if (showContactShadow) {
            Canvas(Modifier.matchParentSize()) {
                if (size.width <= 1f || size.height <= 1f) return@Canvas
                val ovalW = size.width * 0.56f
                val ovalH = (size.height * 0.085f).coerceAtLeast(4f)
                val cx = size.width * 0.50f
                val cy = size.height * 0.93f
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AmmaMidnightBlue.copy(alpha = 0.16f),
                            AmmaMidnightBlue.copy(alpha = 0.04f),
                            Color.Transparent,
                        ),
                        center = Offset(cx, cy),
                        radius = (ovalW * 0.55f).coerceAtLeast(1f),
                    ),
                    topLeft = Offset(cx - ovalW / 2f, cy - ovalH / 2f),
                    size = Size(ovalW, ovalH),
                )
            }
        }

        Image(
            painter = painterResource(pose),
            contentDescription = contentDescription,
            modifier = Modifier.matchParentSize(),
        )

        if (style != 0) {
            Canvas(Modifier.matchParentSize()) {
                if (size.width <= 1f || size.height <= 1f) return@Canvas
                val side = minOf(size.width, size.height)
                val unit = side / 256f
                // Anchor accessory cleanly onto Nuri's ear base so it never collides with the scarf.
                val earAnchor = when (pose) {
                    R.drawable.nuri_celebrating -> Offset(104f, 64f)
                    R.drawable.nuri_waving -> Offset(96f, 68f)
                    R.drawable.nuri_thinking -> Offset(94f, 70f)
                    R.drawable.nuri_happy -> Offset(102f, 68f)
                    R.drawable.royal -> Offset(76f, 78f)
                    R.drawable.happy -> Offset(90f, 64f)
                    else -> Offset(96f, 68f)
                }
                val shade = if (style == 1) Color(0xFF168B80) else Color(0xFF6948B4)
                val light = if (style == 1) Color(0xFF8BE7C7) else Color(0xFFC9A9FF)
                withTransform({
                    translate((size.width - side) / 2f, (size.height - side) / 2f)
                    scale(unit, unit, Offset.Zero)
                    translate(earAnchor.x, earAnchor.y)
                    rotate(-18f, Offset.Zero)
                }) {
                    if (style == 1) {
                        val bow = Path().apply {
                            moveTo(-2f, 0f)
                            cubicTo(-12f, -9f, -23f, -10f, -22f, 0f)
                            cubicTo(-22f, 10f, -12f, 8f, -2f, 2f)
                            cubicTo(9f, 9f, 21f, 11f, 21f, 0f)
                            cubicTo(21f, -9f, 9f, -8f, -2f, 0f)
                            close()
                        }
                        drawPath(bow, shade)
                        drawPath(
                            Path().apply {
                                moveTo(-4f, 0f)
                                quadraticTo(-18f, -11f, -17f, 1f)
                                quadraticTo(-12f, 5f, -4f, 0f)
                                close()
                            },
                            light,
                        )
                        drawPath(
                            Path().apply {
                                moveTo(3f, 0f)
                                quadraticTo(17f, -10f, 16f, 1f)
                                quadraticTo(11f, 6f, 3f, 0f)
                                close()
                            },
                            light,
                        )
                        drawCircle(shade, 6f, Offset.Zero)
                        drawCircle(light, 4f, Offset(0f, -0.8f))
                    } else {
                        // Lavender star clip charm with golden gem center
                        val star = Path().apply {
                            for (i in 0 until 10) {
                                val r = if (i % 2 == 0) 15f else 7f
                                val ang = Math.toRadians((i * 36 - 90).toDouble())
                                val px = (kotlin.math.cos(ang) * r).toFloat()
                                val py = (kotlin.math.sin(ang) * r).toFloat()
                                if (i == 0) moveTo(px, py) else lineTo(px, py)
                            }
                            close()
                        }
                        drawPath(star, shade)
                        drawCircle(light, 6.5f, Offset.Zero)
                        drawCircle(Color(0xFFFFD064), 3.5f, Offset.Zero)
                    }
                }
            }
        }
    }
}
