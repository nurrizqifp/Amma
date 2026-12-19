package id.amma.feature.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import id.amma.core.designsystem.*
import id.amma.core.locale.tr
import kotlinx.coroutines.delay

/** Blocks gestures while the curtain opens; coach marks are armed only after dismissal. */
@Composable
fun CloudEntrance(profile: LearnerProfile, onDone: () -> Unit) {
    val reduce = rememberReduceMotion()
    val progress = remember { Animatable(0f) }
    val latestDone by rememberUpdatedState(onDone)
    BackHandler { }
    LaunchedEffect(reduce) {
        if (!reduce) { delay(620);progress.animateTo(1f,tween(780,easing=EaseOutStrong)) }
        latestDone()
    }
    Box(Modifier.fillMaxSize().pointerInput(Unit){awaitPointerEventScope{while(true){awaitPointerEvent().changes.forEach{it.consume()}}}}
        .clearAndSetSemantics{contentDescription=tr("Selamat datang di Negeri Awan")},contentAlignment=Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            if (size.width <= 1f || size.height <= 1f) return@Canvas
            val half=size.width/2
            val shift=progress.value*(half+size.width*.24f)
            val gradR=(half*.56f).coerceAtLeast(1f)
            for(side in listOf(-1,1)){
                val x=if(side<0)-shift else half+shift
                drawRect(AmmaPrimaryContainer,Offset(x,0f),androidx.compose.ui.geometry.Size(half,size.height))
                repeat(9){ i->
                    val y=size.height*(i-.3f)/8f
                    val cx=if(side<0)x+half*.78f else x+half*.22f
                    drawCircle(Brush.radialGradient(listOf(AmmaCloudWhite,AmmaPrimaryContainer),Offset(cx,y),gradR),gradR,Offset(cx,y))
                }
            }
        }
        Column(Modifier.graphicsLayer{alpha=(1f-progress.value*2f).coerceAtLeast(0f)},horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(10.dp)){
            NuriAvatar(Modifier.size(190.dp),profile.avatar,id.amma.R.drawable.nuri_celebrating,null)
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){repeat(5){Icon(AmmaIcons.Star,null,tint=AmmaSunshineDark,modifier=Modifier.size(30.dp))}}
            Text(tr("Selamat datang di Negeri Awan"),style=MaterialTheme.typography.titleLarge,color=AmmaInk)
        }
    }
}
