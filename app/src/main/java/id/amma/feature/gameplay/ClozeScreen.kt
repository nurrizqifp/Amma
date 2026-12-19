package id.amma.feature.gameplay

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.zIndex
import id.amma.R
import id.amma.core.audio.AudioPlaybackState
import id.amma.core.designsystem.*
import id.amma.core.feedback.*
import id.amma.core.locale.tr
import id.amma.domain.AdaptiveCloze
import id.amma.domain.ClozeMode
import id.amma.domain.HintLevel
import id.amma.domain.LocalGuidanceEngine
import id.amma.domain.MechanicId
import id.amma.domain.model.*
import id.amma.feature.nuri.NuriCompanionBar
import id.amma.feature.nuri.NuriState
import id.amma.feature.onboarding.AdaptiveHintCompanion
import id.amma.feature.onboarding.AnimatedGestureHand
import id.amma.feature.onboarding.GestureDemoType
import kotlinx.coroutines.launch
import kotlin.math.abs

/** The same exercise serves mission and quick practice. Completion alone invokes the host. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClozeScreen(surahs:List<Surah>,surahIndex:Int,startVerse:Int,ageGroup:AgeGroup,
    seenClozeGuide:Boolean,audioState:AudioPlaybackState,onDismissGuide:()->Unit,
    onToggleVerseAudio:(Int)->Unit,onStopAudio:()->Unit,onBack:()->Unit,onMissionComplete:(()->Unit)?=null) {
    val surah=surahs[surahIndex]
    var seed by rememberSaveable(surahIndex){mutableIntStateOf(0)}
    val questions=remember(surahIndex,ageGroup,seed){AdaptiveCloze.build(surahs,surahIndex,ageGroup,seed)}
    var page by rememberSaveable(surahIndex,seed){mutableIntStateOf(startVerse.coerceIn(questions.indices))}
    var counts by rememberSaveable(surahIndex,seed,ageGroup){mutableStateOf(ArrayList(List(questions.size){0}))}
    val q=questions[page];val count=counts[page];val complete=count>=q.blanks.size
    val solved=questions.indices.count{counts[it]>=questions[it].blanks.size}
    var error by remember(page,seed){mutableIntStateOf(0)}
    var bad by remember(page,seed){mutableStateOf("")}
    var clue by rememberSaveable(page,seed){mutableStateOf(ageGroup==AgeGroup.KECIL)}
    var target by remember(page,count){mutableStateOf(Rect.Zero)}
    var hovering by remember(page,count){mutableStateOf(false)}
    val cue=LocalFeedback.current;val haptic=LocalHapticFeedback.current;val guidance=LocalGuidanceEngine.current
    val instruction=tr(when(q.mode){ClozeMode.MARK->"Lengkapi harakat";ClozeMode.END_SOUND->"Dengar dan pilih akhir ayat";ClozeMode.CONTINUE->"Sambungkan ayat";else->"Lengkapi kata yang hilang"})
    var hintLevel by remember { mutableStateOf(HintLevel.NONE) }
    fun answer(word:String){
        val next=AdaptiveCloze.accept(q,count,word)
        if(next>count){counts=ArrayList(counts).apply{set(page,next)};bad="";cue?.play(Cue.CORRECT);haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)}
        else if(!complete){bad=word;error++;cue?.play(Cue.RETRY)}
    }
    fun advance(){
        if(!complete)return
        onStopAudio()
        val next=(1..questions.size).map{(page+it)%questions.size}.firstOrNull{counts[it]<questions[it].blanks.size}
        if(next!=null)page=next else {guidance?.recordSuccess(MechanicId.CLOZE);(onMissionComplete?:onBack)()}
    }
    Column(Modifier.fillMaxSize().background(AmmaBackground).padding(horizontal=12.dp,vertical=6.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
        if(onMissionComplete==null)AppTopBar(surah.transliteration,tr("Rumpang · {0}/{1}",solved,questions.size),onBack=onBack)
        AmmaProgressBar(solved.toFloat()/questions.size,modifier=Modifier.fillMaxWidth(),fillColor=AmmaSuccess)
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Text(tr("Ayat {0}",page+1),style=MaterialTheme.typography.titleMedium,color=AmmaInk)
            Text(instruction,style=MaterialTheme.typography.bodyMedium,color=AmmaInkSecondary,modifier=Modifier.weight(1f))
            Surface(shape=PillShape,color=AmmaPrimaryContainer){
                Text("${solved}/${questions.size}",style=MaterialTheme.typography.labelLarge,color=AmmaOnPrimaryContainer,modifier=Modifier.padding(horizontal=10.dp,vertical=4.dp))
            }
        }
        if(!seenClozeGuide) {
            NuriCompanionBar(
                message = tr("Seret atau ketuk kata Arab di bawah ke kotak kosong!"),
                state = NuriState.TEACHING,
                onDismiss = onDismissGuide,
            )
        } else if (complete) {
            NuriCompanionBar(message = tr("Hebat!"), state = NuriState.CORRECT)
        } else {
            AdaptiveHintCompanion(
                mechanic = MechanicId.CLOZE,
                age = ageGroup,
                wrongAttempts = error,
                teachingMessage = instruction,
                assistMessage = tr("Seret atau ketuk kata Arab di bawah ke kotak kosong!"),
                interactionSerial = page * 10 + count,
                audioAllowed = !audioState.isPlaying,
                onDemoVisibilityChanged = { hintLevel = it },
            )
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
                SectionCard(Modifier.fillMaxWidth(),borderColor=if(complete||hovering)AmmaSuccess else AmmaOutline){
                    Column(Modifier.padding(12.dp).fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(10.dp)){
                        if(q.mode==ClozeMode.CONTINUE&&page>0) ArabText(surah.verses[page-1].text,fontSizeSp=20)
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl){
                            FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp,Alignment.CenterHorizontally),verticalArrangement=Arrangement.spacedBy(6.dp)){
                                q.words.forEachIndexed{j,w->
                                    val bIdx=q.blanks.indexOfFirst{it.wordIndex==j}
                                    if(bIdx<0||bIdx<count) ClozeArabic(w,fontSizeSp=if(ageGroup==AgeGroup.KECIL)36 else 29)
                                    else Surface(Modifier.heightIn(min=50.dp).widthIn(min=58.dp).then(if(bIdx==count)Modifier.onGloballyPositioned{target=it.boundsInRoot()} else Modifier),shape=TileShape,
                                        color=if(bIdx==count)AmmaPrimaryContainer else AmmaSurfaceSubtle,border=androidx.compose.foundation.BorderStroke(2.dp,if(bIdx==count)AmmaPrimary else AmmaOutline)){
                                        Box(Modifier.padding(horizontal=8.dp,vertical=4.dp),contentAlignment=Alignment.Center){ClozeArabic(if(q.mode==ClozeMode.MARK)q.blanks[bIdx].prefix+"◌"+q.blanks[bIdx].suffix else "•••",fontSizeSp=30)}
                                    }
                                }
                            }
                        }
                        if(clue)Text(q.translation,style=MaterialTheme.typography.bodyMedium,textAlign=TextAlign.Center,color=AmmaInkSecondary)
                    }
                }
                if(!complete) key(page,count,seed){
                    val blank=q.blanks[count]
                    Column(Modifier.shakeOnError(error),verticalArrangement=Arrangement.spacedBy(8.dp)){
                        blank.options.chunked(2).forEach{options->
                            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                                options.forEach{word->
                                    Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)){
                                        RumpangChip(if(q.mode==ClozeMode.MARK)"◌"+word else word,target,ageGroup,word==bad,{hovering=it},{answer(word)},Modifier.fillMaxWidth())
                                        if(ageGroup==AgeGroup.KECIL){
                                            if(q.mode==ClozeMode.MARK){
                                                val name=listOf("Fathah","Kasrah","Dammah","Sukun","Syaddah")[AdaptiveCloze.marks.indexOf(word)]
                                                Text(tr(name),style=MaterialTheme.typography.labelSmall,color=AmmaInkSecondary)
                                            }else{
                                                val source=surah.verses.indexOfFirst{it.text.trim().split(Regex("\\s+")).last()==word}
                                                if(source>=0)AmmaIconButton(AmmaIcons.VolumeUp,tr("Dengar ayat {0}",source+1),{onToggleVerseAudio(source)})
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if(!complete && count == 0 && error == 0 && hintLevel >= HintLevel.ANIMATED_GESTURE) {
                AnimatedGestureHand(demo = GestureDemoType.DRAG_TRAJECTORY, modifier = Modifier.fillMaxSize())
            }
        }
        // Ergonomic thumb-zone bottom bar: Translation + Verse Audio + Primary Action
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
            AmmaIconButton(
                icon = AmmaIcons.Translate,
                contentDescription = tr("Arti"),
                onClick = { clue = !clue },
                containerColor = if (clue) AmmaPrimaryContainer else AmmaSurface,
                iconTint = if (clue) AmmaOnPrimaryContainer else AmmaInkSecondary,
                size = 48.dp,
            )
            val playing = audioState.isVerseActive(surahIndex, page) && audioState.isPlaying
            AmmaIconButton(
                icon = if (playing) AmmaIcons.Pause else AmmaIcons.VolumeUp,
                contentDescription = tr("Dengar ayat {0}", page + 1),
                onClick = { onToggleVerseAudio(page) },
                containerColor = if (playing) AmmaSuccessContainer else AmmaSurface,
                iconTint = if (playing) AmmaSuccessOnContainer else AmmaOnPrimaryContainer,
                size = 48.dp,
            )
            PrimaryButton(
                label = if(solved==questions.size) tr("Selesai") else tr("Berikutnya"),
                onClick = ::advance,
                modifier = Modifier.weight(1f),
                enabled = complete,
                trailingIcon = if(solved==questions.size) AmmaIcons.Check else AmmaIcons.ChevronRight,
            )
        }
    }
}

@Composable
private fun RumpangChip(word:String,target:Rect,age:AgeGroup,wrong:Boolean,onHover:(Boolean)->Unit,onChoose:()->Unit,modifier:Modifier){
    var origin by remember{mutableStateOf(Offset.Zero)}
    var dragging by remember{mutableStateOf(false)}
    var delta by remember{mutableStateOf(Offset.Zero)}
    val snap=remember{Animatable(Offset.Zero,Offset.VectorConverter)}
    val scope=rememberCoroutineScope()
    val reduce=rememberReduceMotion()
    val cue=LocalFeedback.current
    val latestTarget by rememberUpdatedState(target)
    val choose by rememberUpdatedState(onChoose)
    SectionCard(modifier.zIndex(if(dragging)5f else 0f).onGloballyPositioned{if(!dragging&&snap.value==Offset.Zero)origin=it.boundsInRoot().center}
        .graphicsLayer{translationX=delta.x+snap.value.x;translationY=delta.y+snap.value.y}
        .semantics{contentDescription=word}
        .pointerInput(word){
            var started=0L
            detectDragGestures(onDragStart={dragging=true;delta=Offset.Zero;started=android.os.SystemClock.elapsedRealtime();cue?.play(Cue.PICKUP)},onDragCancel={dragging=false;delta=Offset.Zero;onHover(false)},onDragEnd={
                val old=delta;val rect=latestTarget
                val movedToward=old.y < -44.dp.toPx() && abs(old.y)>abs(old.x) && android.os.SystemClock.elapsedRealtime()-started<350
                val hit=rect!=Rect.Zero&&(rect.inflate(26.dp.toPx()*age.snapMultiplier).contains(origin+old)||movedToward)
                delta=Offset.Zero;dragging=false;onHover(false)
                scope.launch{
                    snap.snapTo(old)
                    if(hit){if(!reduce)snap.animateTo(rect.center-origin,tween(100));choose()}
                    else if(!reduce)snap.animateTo(Offset.Zero,tween(150))
                    snap.snapTo(Offset.Zero)
                }
            }){change,amount->change.consume();delta+=amount;onHover(latestTarget.inflate(26.dp.toPx()).contains(origin+delta))}
        },borderColor=if(wrong)AmmaError else if(dragging)AmmaPrimary else AmmaOutline,onClick=onChoose){
        Box(Modifier.fillMaxWidth().heightIn(min=if(age==AgeGroup.KECIL)76.dp else 62.dp).padding(8.dp),contentAlignment=Alignment.Center){ClozeArabic(word,fontSizeSp=if(age==AgeGroup.KECIL)34 else 26,highlight=age==AgeGroup.TUMBUH)}
    }
}

@Composable
private fun ClozeArabic(text:String,fontSizeSp:Int,highlight:Boolean=false){val styled=buildAnnotatedString{append(text);if(highlight)text.forEachIndexed{i,c->if(c.toString() in AdaptiveCloze.marks)addStyle(SpanStyle(color=AmmaPrimary),i,i+1)}};Text(styled,modifier=Modifier.padding(vertical=2.dp),fontFamily=AmiriFont,fontSize=fontSizeSp.sp,lineHeight=(fontSizeSp*2.45f).sp,style=TextStyle(textDirection=TextDirection.Rtl,platformStyle=PlatformTextStyle(includeFontPadding=false),lineHeightStyle=LineHeightStyle(alignment=LineHeightStyle.Alignment.Center,trim=LineHeightStyle.Trim.None)),textAlign=TextAlign.Center,color=AmmaInk)}
