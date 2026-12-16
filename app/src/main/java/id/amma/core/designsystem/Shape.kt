package id.amma.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

object AmmaShapes {
    val Small = RoundedCornerShape(16.dp)
    val Medium = RoundedCornerShape(20.dp)
    val Large = RoundedCornerShape(24.dp)
    val Pill = RoundedCornerShape(50)
}

val CardShape = AmmaShapes.Medium
val ButtonShape = AmmaShapes.Small
val TileShape = AmmaShapes.Small
val PillShape = AmmaShapes.Pill
