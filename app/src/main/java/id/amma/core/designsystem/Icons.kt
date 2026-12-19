package id.amma.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object AmmaIcons {
    private fun strokeIcon(
        name: String,
        strokeWidth: Float = 2f,
        block: PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }.build()

    private fun fillIcon(
        name: String,
        block: PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = SolidColor(Color.Black),
            pathFillType = PathFillType.NonZero,
            pathBuilder = block,
        )
    }.build()

    val Globe: ImageVector by lazy {
        strokeIcon("Globe", 1.9f) {
            moveTo(12f, 2f)
            curveTo(17.5f, 2f, 22f, 6.5f, 22f, 12f)
            curveTo(22f, 17.5f, 17.5f, 22f, 12f, 22f)
            curveTo(6.5f, 22f, 2f, 17.5f, 2f, 12f)
            curveTo(2f, 6.5f, 6.5f, 2f, 12f, 2f)
            moveTo(2f, 12f); lineTo(22f, 12f)
            moveTo(12f, 2f); curveTo(6f, 6f, 6f, 18f, 12f, 22f)
            moveTo(12f, 2f); curveTo(18f, 6f, 18f, 18f, 12f, 22f)
        }
    }

    val ArrowBack: ImageVector by lazy {
        strokeIcon("ArrowBack", 2.2f) {
            moveTo(15f, 18f)
            lineTo(9f, 12f)
            lineTo(15f, 6f)
        }
    }

    val ChevronRight: ImageVector by lazy {
        strokeIcon("ChevronRight", 2.2f) {
            moveTo(9f, 6f)
            lineTo(15f, 12f)
            lineTo(9f, 18f)
        }
    }

    val ChevronDown: ImageVector by lazy {
        strokeIcon("ChevronDown", 2.2f) {
            moveTo(6f, 9f)
            lineTo(12f, 15f)
            lineTo(18f, 9f)
        }
    }

    val Close: ImageVector by lazy {
        strokeIcon("Close", 2.2f) {
            moveTo(18f, 6f)
            lineTo(6f, 18f)
            moveTo(6f, 6f)
            lineTo(18f, 18f)
        }
    }

    val MapExplore: ImageVector by lazy {
        strokeIcon("MapExplore") {
            moveTo(3f, 6f)
            lineTo(9f, 3f)
            lineTo(15f, 6f)
            lineTo(21f, 3f)
            lineTo(21f, 18f)
            lineTo(15f, 21f)
            lineTo(9f, 18f)
            lineTo(3f, 21f)
            close()
            moveTo(9f, 3f)
            lineTo(9f, 18f)
            moveTo(15f, 6f)
            lineTo(15f, 21f)
        }
    }

    val BookOpen: ImageVector by lazy {
        strokeIcon("BookOpen") {
            moveTo(2f, 5f)
            curveTo(2f, 4f, 3f, 3f, 4f, 3f)
            lineTo(9f, 3f)
            curveTo(10.6f, 3f, 12f, 4.3f, 12f, 6f)
            lineTo(12f, 20f)
            curveTo(12f, 18.8f, 10.6f, 18f, 9f, 18f)
            lineTo(4f, 18f)
            curveTo(3f, 18f, 2f, 17.2f, 2f, 16f)
            close()
            moveTo(22f, 5f)
            curveTo(22f, 4f, 21f, 3f, 20f, 3f)
            lineTo(15f, 3f)
            curveTo(13.4f, 3f, 12f, 4.3f, 12f, 6f)
            lineTo(12f, 20f)
            curveTo(12f, 18.8f, 13.4f, 18f, 15f, 18f)
            lineTo(20f, 18f)
            curveTo(21f, 18f, 22f, 17.2f, 22f, 16f)
            close()
        }
    }

    val IslandPark: ImageVector by lazy {
        strokeIcon("IslandPark") {
            moveTo(12f, 3f)
            curveTo(8.5f, 3f, 6f, 5.7f, 6f, 9f)
            curveTo(6f, 11.4f, 7.6f, 13.5f, 10f, 14.3f)
            lineTo(14f, 14.3f)
            curveTo(16.4f, 13.5f, 18f, 11.4f, 18f, 9f)
            curveTo(18f, 5.7f, 15.5f, 3f, 12f, 3f)
            close()
            moveTo(12f, 14.3f)
            lineTo(12f, 20f)
            moveTo(5f, 20f)
            lineTo(19f, 20f)
        }
    }

    val ProgressTrophy: ImageVector by lazy {
        strokeIcon("ProgressTrophy") {
            moveTo(8f, 4f)
            lineTo(16f, 4f)
            lineTo(16f, 10f)
            curveTo(16f, 12.2f, 14.2f, 14f, 12f, 14f)
            curveTo(9.8f, 14f, 8f, 12.2f, 8f, 10f)
            close()
            moveTo(8f, 6f)
            lineTo(4.5f, 6f)
            curveTo(4.5f, 9f, 6f, 10.5f, 8f, 10.5f)
            moveTo(16f, 6f)
            lineTo(19.5f, 6f)
            curveTo(19.5f, 9f, 18f, 10.5f, 16f, 10.5f)
            moveTo(12f, 14f)
            lineTo(12f, 18f)
            moveTo(8f, 20f)
            lineTo(16f, 20f)
        }
    }

    val Play: ImageVector by lazy {
        fillIcon("Play") {
            moveTo(8f, 5.5f)
            lineTo(19f, 12f)
            lineTo(8f, 18.5f)
            close()
        }
    }

    val Pause: ImageVector by lazy {
        fillIcon("Pause") {
            moveTo(7f, 5f)
            lineTo(10.5f, 5f)
            lineTo(10.5f, 19f)
            lineTo(7f, 19f)
            close()
            moveTo(13.5f, 5f)
            lineTo(17f, 5f)
            lineTo(17f, 19f)
            lineTo(13.5f, 19f)
            close()
        }
    }

    val Stop: ImageVector by lazy {
        fillIcon("Stop") {
            moveTo(6.5f, 6.5f)
            lineTo(17.5f, 6.5f)
            lineTo(17.5f, 17.5f)
            lineTo(6.5f, 17.5f)
            close()
        }
    }

    val Repeat: ImageVector by lazy {
        strokeIcon("Repeat") {
            moveTo(17f, 2f)
            lineTo(21f, 6f)
            lineTo(17f, 10f)
            moveTo(3f, 11f)
            verticalLineTo(9f)
            curveTo(3f, 7.3f, 4.3f, 6f, 6f, 6f)
            lineTo(21f, 6f)
            moveTo(7f, 22f)
            lineTo(3f, 18f)
            lineTo(7f, 14f)
            moveTo(21f, 13f)
            verticalLineTo(15f)
            curveTo(21f, 16.7f, 19.7f, 18f, 18f, 18f)
            lineTo(3f, 18f)
        }
    }

    val VolumeUp: ImageVector by lazy {
        strokeIcon("VolumeUp") {
            moveTo(11f, 5f)
            lineTo(6f, 9f)
            lineTo(2f, 9f)
            lineTo(2f, 15f)
            lineTo(6f, 15f)
            lineTo(11f, 19f)
            close()
            moveTo(15.5f, 8.5f)
            curveTo(16.8f, 9.8f, 16.8f, 14.2f, 15.5f, 15.5f)
            moveTo(18.5f, 6f)
            curveTo(21f, 8.8f, 21f, 15.2f, 18.5f, 18f)
        }
    }

    val BookmarkOutline: ImageVector by lazy {
        strokeIcon("BookmarkOutline") {
            moveTo(6f, 3f)
            lineTo(18f, 3f)
            lineTo(18f, 21f)
            lineTo(12f, 16.5f)
            lineTo(6f, 21f)
            close()
        }
    }

    val BookmarkFilled: ImageVector by lazy {
        fillIcon("BookmarkFilled") {
            moveTo(6f, 3f)
            lineTo(18f, 3f)
            lineTo(18f, 21f)
            lineTo(12f, 16.5f)
            lineTo(6f, 21f)
            close()
        }
    }

    val Check: ImageVector by lazy {
        strokeIcon("Check", 2.5f) {
            moveTo(5f, 13f)
            lineTo(9.5f, 17.5f)
            lineTo(19f, 7.5f)
        }
    }

    val Lock: ImageVector by lazy {
        strokeIcon("Lock") {
            moveTo(5f, 11f)
            lineTo(19f, 11f)
            lineTo(19f, 20f)
            lineTo(5f, 20f)
            close()
            moveTo(8f, 11f)
            verticalLineTo(7.5f)
            curveTo(8f, 5.2f, 9.8f, 3.5f, 12f, 3.5f)
            curveTo(14.2f, 3.5f, 16f, 5.2f, 16f, 7.5f)
            verticalLineTo(11f)
        }
    }

    val Search: ImageVector by lazy {
        strokeIcon("Search") {
            moveTo(11f, 4f)
            curveTo(14.9f, 4f, 18f, 7.1f, 18f, 11f)
            curveTo(18f, 14.9f, 14.9f, 18f, 11f, 18f)
            curveTo(7.1f, 18f, 4f, 14.9f, 4f, 11f)
            curveTo(4f, 7.1f, 7.1f, 4f, 11f, 4f)
            close()
            moveTo(16.5f, 16.5f)
            lineTo(20.5f, 20.5f)
        }
    }

    val Flame: ImageVector by lazy {
        fillIcon("Flame") {
            moveTo(12.5f, 2.5f)
            curveTo(12.5f, 6.5f, 17f, 8.2f, 17f, 13.2f)
            curveTo(17f, 17.2f, 14.8f, 20.5f, 12f, 20.5f)
            curveTo(9f, 20.5f, 6.5f, 17.8f, 6.5f, 14f)
            curveTo(6.5f, 11.2f, 8f, 8.5f, 9.5f, 7f)
            curveTo(9.3f, 9f, 10.4f, 10.4f, 11.4f, 10.6f)
            curveTo(10.6f, 8.2f, 11.3f, 4.6f, 12.5f, 2.5f)
            close()
        }
    }

    val Star: ImageVector by lazy {
        fillIcon("Star") {
            moveTo(12f, 2.5f)
            lineTo(14.9f, 8.6f)
            lineTo(21.6f, 9.5f)
            lineTo(16.7f, 14.1f)
            lineTo(17.9f, 20.7f)
            lineTo(12f, 17.5f)
            lineTo(6.1f, 20.7f)
            lineTo(7.3f, 14.1f)
            lineTo(2.4f, 9.5f)
            lineTo(9.1f, 8.6f)
            close()
        }
    }

    val Refresh: ImageVector by lazy {
        strokeIcon("Refresh") {
            moveTo(20f, 5f)
            verticalLineTo(10f)
            horizontalLineTo(15f)
            moveTo(19.5f, 14f)
            curveTo(18.5f, 17.5f, 15.2f, 19.8f, 11.5f, 19.5f)
            curveTo(7.5f, 19.2f, 4.5f, 15.8f, 4.5f, 12f)
            curveTo(4.5f, 8f, 7.8f, 4.5f, 12f, 4.5f)
            curveTo(15f, 4.5f, 17.6f, 6f, 19.2f, 8.6f)
        }
    }

    val Quiz: ImageVector by lazy {
        strokeIcon("Quiz") {
            moveTo(9.2f, 9f)
            curveTo(9.4f, 7.3f, 10.6f, 6.2f, 12.1f, 6.2f)
            curveTo(13.8f, 6.2f, 15f, 7.3f, 15f, 8.8f)
            curveTo(15f, 10.5f, 12.2f, 11.2f, 12.2f, 13.8f)
            moveTo(12.2f, 17.5f)
            lineTo(12.2f, 17.7f)
            moveTo(12f, 2.5f)
            curveTo(17.2f, 2.5f, 21.5f, 6.8f, 21.5f, 12f)
            curveTo(21.5f, 17.2f, 17.2f, 21.5f, 12f, 21.5f)
            curveTo(6.8f, 21.5f, 2.5f, 17.2f, 2.5f, 12f)
            curveTo(2.5f, 6.8f, 6.8f, 2.5f, 12f, 2.5f)
            close()
        }
    }

    val Info: ImageVector by lazy {
        strokeIcon("Info") {
            moveTo(12f, 2.5f)
            curveTo(17.2f, 2.5f, 21.5f, 6.8f, 21.5f, 12f)
            curveTo(21.5f, 17.2f, 17.2f, 21.5f, 12f, 21.5f)
            curveTo(6.8f, 21.5f, 2.5f, 17.2f, 2.5f, 12f)
            curveTo(2.5f, 6.8f, 6.8f, 2.5f, 12f, 2.5f)
            close()
            moveTo(12f, 11f)
            verticalLineTo(16.5f)
            moveTo(12f, 7.8f)
            verticalLineTo(8f)
        }
    }

    val Eye: ImageVector by lazy {
        strokeIcon("Eye") {
            moveTo(2f, 12f)
            curveTo(4.5f, 7.5f, 8f, 5.5f, 12f, 5.5f)
            curveTo(16f, 5.5f, 19.5f, 7.5f, 22f, 12f)
            curveTo(19.5f, 16.5f, 16f, 18.5f, 12f, 18.5f)
            curveTo(8f, 18.5f, 4.5f, 16.5f, 2f, 12f)
            close()
            moveTo(12f, 9.2f)
            curveTo(13.5f, 9.2f, 14.8f, 10.5f, 14.8f, 12f)
            curveTo(14.8f, 13.5f, 13.5f, 14.8f, 12f, 14.8f)
            curveTo(10.5f, 14.8f, 9.2f, 13.5f, 9.2f, 12f)
            curveTo(9.2f, 10.5f, 10.5f, 9.2f, 12f, 9.2f)
            close()
        }
    }

    val Sparkle: ImageVector by lazy {
        fillIcon("Sparkle") {
            moveTo(12f, 2.5f)
            lineTo(14.2f, 9.8f)
            lineTo(21.5f, 12f)
            lineTo(14.2f, 14.2f)
            lineTo(12f, 21.5f)
            lineTo(9.8f, 14.2f)
            lineTo(2.5f, 12f)
            lineTo(9.8f, 9.8f)
            close()
        }
    }

    val BlankFill: ImageVector by lazy {
        strokeIcon("BlankFill") {
            moveTo(4f, 7f)
            lineTo(20f, 7f)
            moveTo(4f, 12f)
            lineTo(8.5f, 12f)
            moveTo(15.5f, 12f)
            lineTo(20f, 12f)
            moveTo(10.5f, 10.2f)
            lineTo(13.5f, 10.2f)
            lineTo(13.5f, 13.8f)
            lineTo(10.5f, 13.8f)
            close()
            moveTo(4f, 17f)
            lineTo(16f, 17f)
        }
    }

    val Translate: ImageVector by lazy {
        strokeIcon("Translate") {
            moveTo(4f, 5f)
            lineTo(14f, 5f)
            moveTo(9f, 3f)
            lineTo(9f, 5f)
            moveTo(6.5f, 5f)
            curveTo(6.8f, 9f, 9.2f, 12.2f, 13f, 14f)
            moveTo(12f, 5f)
            curveTo(11.4f, 9.2f, 8.8f, 12.4f, 4.5f, 14.5f)
            moveTo(13.5f, 20f)
            lineTo(17f, 11f)
            lineTo(20.5f, 20f)
            moveTo(14.7f, 17.3f)
            lineTo(19.3f, 17.3f)
        }
    }

    val TextSize: ImageVector by lazy {
        strokeIcon("TextSize") {
            moveTo(3f, 18f)
            lineTo(7.5f, 6f)
            lineTo(12f, 18f)
            moveTo(4.6f, 14.2f)
            lineTo(10.4f, 14.2f)
            moveTo(14.5f, 18f)
            lineTo(17.5f, 10.5f)
            lineTo(20.5f, 18f)
            moveTo(15.6f, 15.6f)
            lineTo(19.4f, 15.6f)
        }
    }

    val Undo: ImageVector by lazy {
        strokeIcon("Undo") {
            moveTo(9f, 7f)
            lineTo(4f, 11f)
            lineTo(9f, 15f)
            moveTo(4f, 11f)
            lineTo(14.5f, 11f)
            curveTo(17.8f, 11f, 20f, 13.2f, 20f, 16f)
            curveTo(20f, 17.5f, 19.2f, 18.8f, 18f, 19.5f)
        }
    }

    val Redo: ImageVector by lazy {
        strokeIcon("Redo") {
            moveTo(15f, 7f)
            lineTo(20f, 11f)
            lineTo(15f, 15f)
            moveTo(20f, 11f)
            lineTo(9.5f, 11f)
            curveTo(6.2f, 11f, 4f, 13.2f, 4f, 16f)
            curveTo(4f, 17.5f, 4.8f, 18.8f, 6f, 19.5f)
        }
    }

    val Brush: ImageVector by lazy {
        strokeIcon("Brush") {
            moveTo(18.5f, 3.5f)
            lineTo(20.5f, 5.5f)
            lineTo(10f, 16f)
            lineTo(8f, 14f)
            close()
            moveTo(8f, 14f)
            curveTo(5.5f, 14.3f, 4f, 16f, 4f, 18.5f)
            curveTo(4f, 19.6f, 3.3f, 20.3f, 2.5f, 20.5f)
            curveTo(5f, 21f, 7.8f, 20.3f, 9.5f, 18.5f)
            curveTo(10.2f, 17.8f, 10.3f, 16.8f, 10f, 16f)
        }
    }

    val Eraser: ImageVector by lazy {
        strokeIcon("Eraser") {
            moveTo(14f, 4f)
            lineTo(20f, 10f)
            lineTo(10.5f, 19.5f)
            lineTo(5.5f, 19.5f)
            lineTo(3.5f, 17.5f)
            lineTo(14f, 4f)
            close()
            moveTo(8.5f, 11f)
            lineTo(14.5f, 17f)
            moveTo(11f, 19.5f)
            lineTo(20.5f, 19.5f)
        }
    }

    val Pen: ImageVector by lazy {
        strokeIcon("Pen") {
            moveTo(16.5f, 3.5f)
            lineTo(20.5f, 7.5f)
            lineTo(8f, 20f)
            lineTo(3.5f, 20.5f)
            lineTo(4f, 16f)
            close()
            moveTo(14f, 6f)
            lineTo(18f, 10f)
        }
    }

    val Person: ImageVector by lazy {
        strokeIcon("Person") {
            moveTo(12f, 4f)
            curveTo(14.2f, 4f, 16f, 5.8f, 16f, 8f)
            curveTo(16f, 10.2f, 14.2f, 12f, 12f, 12f)
            curveTo(9.8f, 12f, 8f, 10.2f, 8f, 8f)
            curveTo(8f, 5.8f, 9.8f, 4f, 12f, 4f)
            close()
            moveTo(5f, 20f)
            curveTo(5f, 16.5f, 8.1f, 14.2f, 12f, 14.2f)
            curveTo(15.9f, 14.2f, 19f, 16.5f, 19f, 20f)
        }
    }

    val Settings: ImageVector by lazy {
        strokeIcon("Settings") {
            moveTo(12f, 8.8f)
            curveTo(13.8f, 8.8f, 15.2f, 10.2f, 15.2f, 12f)
            curveTo(15.2f, 13.8f, 13.8f, 15.2f, 12f, 15.2f)
            curveTo(10.2f, 15.2f, 8.8f, 13.8f, 8.8f, 12f)
            curveTo(8.8f, 10.2f, 10.2f, 8.8f, 12f, 8.8f)
            close()
            moveTo(10.6f, 2.2f); lineTo(13.4f, 2.2f); lineTo(14f, 4.8f)
            lineTo(16.1f, 5.7f); lineTo(18.2f, 4.3f); lineTo(20.1f, 6.2f)
            lineTo(18.7f, 8.3f); lineTo(19.6f, 10.4f); lineTo(21.8f, 10.8f)
            lineTo(21.8f, 13.2f); lineTo(19.6f, 13.6f); lineTo(18.7f, 15.7f)
            lineTo(20.1f, 17.8f); lineTo(18.2f, 19.7f); lineTo(16.1f, 18.3f)
            lineTo(14f, 19.2f); lineTo(13.4f, 21.8f); lineTo(10.6f, 21.8f)
            lineTo(10f, 19.2f); lineTo(7.9f, 18.3f); lineTo(5.8f, 19.7f)
            lineTo(3.9f, 17.8f); lineTo(5.3f, 15.7f); lineTo(4.4f, 13.6f)
            lineTo(2.2f, 13.2f); lineTo(2.2f, 10.8f); lineTo(4.4f, 10.4f)
            lineTo(5.3f, 8.3f); lineTo(3.9f, 6.2f); lineTo(5.8f, 4.3f)
            lineTo(7.9f, 5.7f); lineTo(10f, 4.8f)
            close()
        }
    }
}
