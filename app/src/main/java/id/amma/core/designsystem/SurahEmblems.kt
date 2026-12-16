package id.amma.core.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.amma.data.local.WorldCatalogDataSource

@Composable
fun SurahIconMedallion(
    surahIndex: Int,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    borderWidth: Dp = 0.dp,
    borderColor: Color = Color.Transparent,
    alpha: Float = 1f,
) {
    val catalog = WorldCatalogDataSource.surahCatalog
    val idx = surahIndex.coerceIn(0, catalog.lastIndex)
    val item = catalog[idx]
    val clippedModifier = if (borderWidth > 0.dp) {
        modifier
            .clip(shape)
            .background(SurahHeroTints[idx])
            .border(borderWidth, borderColor, shape)
            .padding(borderWidth)
    } else {
        modifier
            .clip(shape)
            .background(SurahHeroTints[idx])
    }

    Box(
        modifier = clippedModifier,
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(item.tokenResId),
            contentDescription = item.emblemDescription,
            modifier = Modifier
                .fillMaxSize(0.84f)
                .alpha(alpha),
            contentScale = ContentScale.Fit,
        )
    }
}
