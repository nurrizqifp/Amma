package id.amma.feature.gameplay.gesture

import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import id.amma.domain.TraceValidator
import id.amma.domain.badgeAligned
import id.amma.feature.onboarding.NuriAvatar
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.amma.R
import id.amma.core.designsystem.*
import id.amma.core.feedback.Cue
import id.amma.core.feedback.LocalFeedback
import id.amma.core.locale.tr
import id.amma.domain.GestureTraining
import id.amma.domain.TracePoint
import id.amma.domain.model.Surah
import kotlin.math.abs

enum class GestureActivity(val titleKey: String) {
    TRACE("Telusuri huruf"), HARAKAT("Kenali harakat"), SCRATCH("Gosok awan"), ROTATE("Putar lencana"), RHYTHM("Ketuk berirama"), FLING("Geser cepat ayat"), DRAW("Kanvas kreatif")
}

/** Only completion of the host mission advances the checkpoint. These activities never award XP. */
@Composable
fun GestureChallenge(mode: GestureActivity, surah: Surah, easy: Boolean, onComplete: () -> Unit, modifier: Modifier = Modifier, age: id.amma.domain.model.AgeGroup = if(easy) id.amma.domain.model.AgeGroup.KECIL else id.amma.domain.model.AgeGroup.TUMBUH, writingSelection:String?=null, artMode:ArtMode=ArtMode.FREE) {
    val cue = LocalFeedback.current
    val haptic = LocalHapticFeedback.current
    val guidance = id.amma.domain.LocalGuidanceEngine.current
    var done by rememberSaveable(mode, surah.index) { mutableStateOf(false) }
    val promptText = tr(when(mode){
        GestureActivity.TRACE -> "Ikuti titik dari awal hingga akhir"
        GestureActivity.HARAKAT -> "Pilih tanda baca yang sama"
        GestureActivity.SCRATCH -> "Usap awan untuk membuka pesan"
        GestureActivity.ROTATE -> "Putar dan cubit lencana hingga pas"
        GestureActivity.RHYTHM -> "Ketuk {0} kali"
        GestureActivity.FLING -> "Geser ayat ke atas sesuai urutan"
        GestureActivity.DRAW -> "Gambar bebas"
    },surah.totalVerses)
    fun success() {
        if (!done) {
            done = true
            cue?.play(if (mode == GestureActivity.ROTATE) Cue.MATCH else Cue.CORRECT)
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            val mech = when (mode) {
                GestureActivity.TRACE -> id.amma.domain.MechanicId.WRITING
                GestureActivity.SCRATCH -> id.amma.domain.MechanicId.SCRATCH
                GestureActivity.ROTATE -> id.amma.domain.MechanicId.ROTATE
                GestureActivity.RHYTHM -> id.amma.domain.MechanicId.RHYTHM
                GestureActivity.FLING -> id.amma.domain.MechanicId.FLING
                GestureActivity.DRAW -> id.amma.domain.MechanicId.DRAWING_GUIDED
                GestureActivity.HARAKAT -> null
            }
            if (mech != null) guidance?.recordSuccess(mech)
        }
    }
    Column(modifier.fillMaxSize().padding(horizontal=14.dp,vertical=6.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        if (mode != GestureActivity.TRACE && mode != GestureActivity.DRAW) {
            Text(tr(mode.titleKey), color = AmmaInk, style = MaterialTheme.typography.titleLarge, modifier = Modifier.fillMaxWidth())
        }
        if (mode == GestureActivity.DRAW) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                CreativeCanvas(surah, onDrawn=::success, initialMode=artMode, age=age)
            }
        } else {
            SectionCard(Modifier.weight(1f).fillMaxWidth(),borderColor=if(done)AmmaSuccess else AmmaOutline) {
                Box(Modifier.fillMaxSize().padding(10.dp),contentAlignment=Alignment.Center) {
                    when(mode) {
                        GestureActivity.TRACE -> WritingPractice(surah,age,done,::success,writingSelection)
                        GestureActivity.HARAKAT -> HarakatMatch(surah,easy,done,::success)
                        GestureActivity.SCRATCH -> ScratchReveal(surah,done,::success)
                        GestureActivity.ROTATE -> RotateMedallion(surah,done,::success)
                        GestureActivity.RHYTHM -> RhythmTaps(surah,done,::success)
                        GestureActivity.FLING -> FlingVerses(surah,easy,done,::success)
                        GestureActivity.DRAW -> Unit
                    }
                }
            }
        }
        if(done) InlineFeedbackBanner(tr("Hebat!"),true)
        PrimaryButton(tr("Lanjut"),onComplete,Modifier.fillMaxWidth(),enabled=done,trailingIcon=AmmaIcons.ChevronRight)
    }
}

@Composable
private fun ScratchReveal(surah:Surah,done:Boolean,onComplete:()->Unit) {
    val cols=8;val rows=6
    var mask by rememberSaveable(surah.index){mutableLongStateOf(0L)}
    val count=java.lang.Long.bitCount(mask)
    val reduce = rememberReduceMotion()
    val coverAlpha by animateFloatAsState(if(done)0f else 1f,tween(if(reduce)0 else 240),label="cloudReveal")
    fun reveal(cell:Int) {
        mask=mask or (1L shl cell)
        if(java.lang.Long.bitCount(mask)>=29)onComplete()
    }
    val latestReveal by rememberUpdatedState<(Int)->Unit>(::reveal)
    Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text(tr("Usap awan untuk membuka pesan"),color=AmmaInkSecondary,textAlign=TextAlign.Center)
        Box(Modifier.weight(1f).fillMaxWidth().clip(TileShape).background(AmmaSurfaceSubtle),contentAlignment=Alignment.Center) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(10.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)) {
                SurahIconMedallion(surah.index,Modifier.size(80.dp))
                ArabText(surah.verses.first().text,fontSizeSp=28)
                Text(surah.verses.first().translation,style=MaterialTheme.typography.bodyMedium,textAlign=TextAlign.Center)
            }
            if(coverAlpha>0f) Canvas(Modifier.fillMaxSize().graphicsLayer{compositingStrategy=CompositingStrategy.Offscreen;alpha=coverAlpha}.semantics {
                contentDescription=tr("Gosok awan")
                onClick(tr("Buka satu awan")) { (0 until cols*rows).firstOrNull { mask and (1L shl it)==0L }?.let(::reveal);true }
            }.pointerInput(surah.index){
                fun apply(pos:Offset) { GestureTraining.scratchCell(pos.x/size.width,pos.y/size.height,cols,rows)?.let(latestReveal) }
                detectDragGestures(onDragStart={apply(it)}) { change,drag ->
                    val start=change.position-drag
                    val samples=(drag.getDistance()/10.dp.toPx()).toInt().coerceIn(1,30)
                    for(i in 0..samples)apply(start+drag*(i.toFloat()/samples))
                    change.consume()
                }
            }) {
                val w=size.width/cols;val h=size.height/rows
                drawRect(Brush.verticalGradient(listOf(AmmaSkyBlueSoft,AmmaPrimaryContainer,AmmaSkyBlueSoft)))
                // Irregular cloud clusters; the base remains opaque, only swiping reveals the verse.
                val clusters=listOf(Offset(.16f,.12f),Offset(.75f,.30f),Offset(.22f,.57f),Offset(.70f,.84f))
                clusters.forEachIndexed { i, c ->
                    val center=Offset(c.x*size.width,c.y*size.height)
                    val r=size.minDimension*(if(i%2==0).24f else .29f)
                    listOf(Offset(-.70f,.19f) to .57f,Offset(-.22f,-.32f) to .72f,
                        Offset(.36f,-.16f) to .81f,Offset(.82f,.26f) to .48f,Offset(.05f,.32f) to .74f).forEach { (p, f) ->
                        val pos=center+p*r
                        val radius=r*f
                        drawCircle(Brush.radialGradient(0f to AmmaCloudWhite, .65f to AmmaCloudWhite.copy(alpha=.93f),1f to AmmaCloudWhite.copy(alpha=0f),center=pos,radius=radius),radius,pos)
                    }
                }
                repeat(cols*rows) { i ->
                    if(mask and (1L shl i)!=0L) {
                        val center=Offset((i%cols+.5f)*w,(i/cols+.5f)*h)
                        val radius=kotlin.math.sqrt(w*w+h*h)*.77f
                        drawCircle(Brush.radialGradient(0f to Color.Black, .8f to Color.Black,1f to Color.Transparent,center=center,radius=radius),radius,center,blendMode=BlendMode.DstOut)
                    }
                }
            }
            if(!done && count == 0) id.amma.feature.onboarding.AnimatedGestureHand(id.amma.feature.onboarding.GestureDemoType.RUB_SCRATCH, Modifier.fillMaxSize())
        }
        AmmaProgressBar((count/29f).coerceAtMost(1f),modifier=Modifier.fillMaxWidth(),fillColor=AmmaSuccess)
        if(!done) SecondaryButton(tr("Buka satu awan"),onClick={(0 until 48).firstOrNull{mask and (1L shl it)==0L}?.let(::reveal)},leadingIcon=AmmaIcons.Sparkle)
    }
}

@Composable
private fun RotateMedallion(surah:Surah,done:Boolean,onComplete:()->Unit) {
    var angle by rememberSaveable(surah.index){mutableFloatStateOf(90f)}
    var scale by rememberSaveable(surah.index){mutableFloatStateOf(.8f)}
    var x by rememberSaveable(surah.index){mutableFloatStateOf(.18f)}
    var y by rememberSaveable(surah.index){mutableFloatStateOf(.12f)}
    val reduce=rememberReduceMotion()
    val animatedAngle by animateFloatAsState(if(done)0f else angle,tween(if(reduce||!done)0 else 200),label="snapAngle")
    val animatedScale by animateFloatAsState(if(done)1f else scale,tween(if(reduce||!done)0 else 200),label="snapScale")
    val animatedX by animateFloatAsState(if(done)0f else x,tween(if(reduce||!done)0 else 240),label="snapX")
    val animatedY by animateFloatAsState(if(done)0f else y,tween(if(reduce||!done)0 else 240),label="snapY")
    fun check(){if(!done && badgeAligned(angle,scale,x,y)){onComplete()}}
    val latestCheck by rememberUpdatedState<()->Unit>(::check)
    Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)){
        Text(tr("Putar, cubit, dan geser lencana hingga pas"),color=AmmaInkSecondary,textAlign=TextAlign.Center)
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().clip(TileShape).background(AmmaPrimaryContainer.copy(alpha=.4f))
            .pointerInput(surah.index,done){
                if(!done) detectTransformGestures{_,pan,zoom,rotation->
                    angle=((angle+rotation+180f)%360+360f)%360-180f;scale=(scale*zoom).coerceIn(.60f,1.35f)
                    x=(x+pan.x/size.width).coerceIn(-.35f,.35f);y=(y+pan.y/size.height).coerceIn(-.35f,.35f)
                    latestCheck()
                }
            },contentAlignment=Alignment.Center) {
            val diameter=minOf(maxWidth,maxHeight)*.55f
            val widthPx=with(androidx.compose.ui.platform.LocalDensity.current){maxWidth.toPx()}
            val heightPx=with(androidx.compose.ui.platform.LocalDensity.current){maxHeight.toPx()}
            Canvas(Modifier.size(diameter)){drawCircle(if(done)AmmaSuccess else AmmaPrimary,style=Stroke(3.dp.toPx(),pathEffect=PathEffect.dashPathEffect(floatArrayOf(12f,8f))))}
            SurahIconMedallion(surah.index,Modifier.size(diameter*.9f).graphicsLayer{rotationZ=animatedAngle;scaleX=animatedScale;scaleY=animatedScale;translationX=widthPx*animatedX;translationY=heightPx*animatedY})
            if(!done && angle == 90f) id.amma.feature.onboarding.AnimatedGestureHand(id.amma.feature.onboarding.GestureDemoType.PINCH_ROTATE,Modifier.fillMaxSize())
        }
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            AmmaIconButton(AmmaIcons.Refresh,tr("Putar lencana"),onClick={angle=((angle+90f+180f)%360+360f)%360-180f;check()},enabled=!done,size=48.dp)
            AmmaIconButton(AmmaIcons.TextSize,tr("Sesuaikan ukuran"),onClick={scale=1f;check()},enabled=!done,size=48.dp)
            AmmaIconButton(AmmaIcons.MapExplore,tr("Pusatkan lencana"),onClick={x=0f;y=0f;check()},enabled=!done,size=48.dp)
        }
    }
}

@Composable
private fun RhythmTaps(surah:Surah,done:Boolean,onComplete:()->Unit) {
    // Counting practice, not an automated tajwid/mad assessment.
    val target=surah.totalVerses.coerceAtLeast(1)
    var count by rememberSaveable(surah.index){mutableIntStateOf(0)}
    val cue=LocalFeedback.current
    val reduce=rememberReduceMotion()
    val ripple=remember{Animatable(1f)}
    LaunchedEffect(count,reduce){if(count>0&&!reduce){ripple.snapTo(0f);ripple.animateTo(1f,tween(340))}else ripple.snapTo(1f)}
    Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(10.dp)){
        Text(tr("Ketuk {0} kali",target),style=MaterialTheme.typography.titleLarge,color=AmmaInk)
        Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){repeat(minOf(target,6)){i->Icon(AmmaIcons.Star,null,Modifier.size(26.dp),tint=if(i < count*minOf(target,6)/target)AmmaSunshineDark else AmmaOutline)}}
        Box(Modifier.weight(1f).fillMaxWidth().clip(TileShape).background(AmmaPrimaryContainer)
            .pressScale(enabled=!done){if(count<target){count++;cue?.play(Cue.POP,listOf(.85f,1f,1.15f,1.3f)[count%4]);if(count==target)onComplete()}},contentAlignment=Alignment.Center){
            Canvas(Modifier.fillMaxSize()){if(!reduce&&ripple.value<1f)drawCircle(AmmaPrimary.copy(alpha=(1f-ripple.value)*.5f),size.minDimension*(.22f+ripple.value*.33f),style=Stroke(6.dp.toPx()))}
            NuriAvatar(Modifier.size(168.dp).revealMotion(count),pose=R.drawable.nuri_happy,contentDescription=tr("Ketuk Nuri"))
        }
        Text("$count/$target",style=MaterialTheme.typography.headlineMedium,color=AmmaPrimary)
    }
}

@Composable
private fun FlingVerses(surah:Surah,easy:Boolean,done:Boolean,onComplete:()->Unit) {
    val limit=minOf(surah.totalVerses,if(easy)2 else 3)
    val order=remember(surah.index,limit){(0 until limit).toList().reversed()}
    var placed by rememberSaveable(surah.index){mutableIntStateOf(0)}
    val cue=LocalFeedback.current
    val reduce=rememberReduceMotion()
    val haptic=LocalHapticFeedback.current
    val scope=rememberCoroutineScope()
    var throwing by remember{mutableIntStateOf(-1)}
    fun select(i:Int){
        if(!done && throwing<0) {
            if(i==placed){
                throwing=i;cue?.play(Cue.SWIPE);haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                scope.launch {if(!reduce)delay(220);placed++;throwing=-1;if(placed==limit)onComplete()}
            } else cue?.play(Cue.RETRY)
        }
    }
    val selectLatest by rememberUpdatedState<(Int)->Unit>(::select)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
        Text(tr("Geser ayat ke atas sesuai urutan"),style=MaterialTheme.typography.titleMedium,color=AmmaInk)
        AmmaProgressBar(placed.toFloat()/limit,modifier=Modifier.fillMaxWidth())
        Text("$placed/$limit",style=MaterialTheme.typography.labelLarge,color=AmmaPrimary)
        order.filter{it>=placed}.forEach{i->
            var dy by remember(i){mutableFloatStateOf(0f)}
            val flight by animateFloatAsState(if(throwing==i)-1f else 0f,tween(if(reduce)0 else 210),label="fling")
            SectionCard(Modifier.fillMaxWidth().graphicsLayer{translationY=dy+flight*size.height*1.3f;alpha=1f+flight}.pointerInput(i,placed,throwing){
                var started=0L
                detectVerticalDragGestures(onDragStart={started=android.os.SystemClock.elapsedRealtime();dy=0f},onDragCancel={dy=0f},onDragEnd={
                    if(throwing<0 && (dy < -44.dp.toPx() || (dy < -20.dp.toPx() && android.os.SystemClock.elapsedRealtime()-started<230)))selectLatest(i)
                    dy=0f
                }){change,delta->change.consume();dy=(dy+delta).coerceAtMost(0f)}
            },onClick={select(i)}) {
                Column(Modifier.fillMaxWidth().padding(16.dp),horizontalAlignment=Alignment.CenterHorizontally){
                    ArabText(surah.verses[i].text,fontSizeSp=if(easy)34 else 28)
                    Icon(AmmaIcons.ChevronDown,null,Modifier.size(30.dp).graphicsLayer{rotationZ=180f},tint=AmmaPrimary)
                }
            }
        }
    }
}

/** Introductory vowel-mark recognition; examples are isolated letters, not invented Qur'an text. */
@Composable
private fun HarakatMatch(surah:Surah,easy:Boolean,done:Boolean,onComplete:()->Unit) {
    val signs=listOf("َ","ِ","ُ","ْ","ّ")
    val names=listOf("Fathah","Kasrah","Dammah","Sukun","Syaddah")
    val explanations=listOf("Bunyi a","Bunyi i","Bunyi u","Tanpa vokal","Huruf rangkap")
    val limit=signs.size
    val target=surah.index%limit
    // The source sign is copied as standard Arabic combining marks; never altered scripture.
    val cue=LocalFeedback.current
    val options=remember(target,limit){(listOf(target)+ (0 until limit).filter{it!=target}.take(if(easy)1 else 2)).shuffled()}
    var wrong by remember{mutableIntStateOf(0)}
    var selected by remember{mutableIntStateOf(-1)}
    var taps by remember{mutableIntStateOf(0)}
    val reduce=rememberReduceMotion()
    val bounce=remember{Animatable(1f)}
    LaunchedEffect(taps,reduce){if(taps>0&&!reduce){bounce.snapTo(1.08f);bounce.animateTo(1f,tween(220))}else bounce.snapTo(1f)}
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp)){
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min=176.dp)
                .background(AmmaPrimaryContainer, TileShape)
                .border(AmmaSpacing.border, AmmaPrimary.copy(alpha=0.25f), TileShape)
                .padding(vertical=18.dp, horizontal=16.dp),
            contentAlignment=Alignment.Center
        ){
            Box(Modifier.graphicsLayer{scaleX=bounce.value;scaleY=bounce.value}){ArabText("ب"+signs[target],fontSizeSp=68)}
        }
        Text(tr(names[target]),style=MaterialTheme.typography.titleLarge,color=AmmaInk)
        Text(tr(explanations[target]),style=MaterialTheme.typography.bodyMedium,color=AmmaInkSecondary)
        Row(Modifier.fillMaxWidth().shakeOnError(wrong),horizontalArrangement=Arrangement.spacedBy(8.dp)){
            options.forEach{i->
                SectionCard(Modifier.weight(1f),containerColor=if(done&&i==target)AmmaSuccessContainer else AmmaSurface,
                    borderColor=if(done&&i==target)AmmaSuccess else AmmaOutline,onClick={
                        if(!done){selected=i;taps++;if(i==target)onComplete() else {wrong++;cue?.play(Cue.RETRY)}}
                    }){
                    Column(Modifier.fillMaxWidth().heightIn(min=96.dp).padding(vertical=10.dp, horizontal=4.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
                        ArabText("ب"+signs[i],fontSizeSp=42)
                        if(!easy)Text(tr(names[i]),style=MaterialTheme.typography.labelSmall,color=AmmaInkSecondary)
                    }
                }
            }
        }
    }
}
