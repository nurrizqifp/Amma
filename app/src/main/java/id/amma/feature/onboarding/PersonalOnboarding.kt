package id.amma.feature.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.amma.R
import id.amma.core.designsystem.*
import id.amma.core.feedback.Cue
import id.amma.core.feedback.LocalFeedback
import id.amma.core.locale.tr
import id.amma.domain.model.AgeGroup
import kotlinx.coroutines.launch
import java.io.IOException

private val costumeLabels = listOf("Syal jingga", "Pita mint", "Pita ungu")

@Composable
fun PersonalOnboarding(initial: LearnerProfile, currentAge: AgeGroup, store: LearnerProfileStore,
                       onApplyAge: (AgeGroup) -> Unit, onFinish: () -> Unit, editing: Boolean, onCancel: () -> Unit, onBeginFinish: () -> Unit = {}, onFinishFailed: () -> Unit = {}) {
    var step by rememberSaveable { mutableIntStateOf(if (editing) 0 else initial.step) }
    var name by rememberSaveable { mutableStateOf(initial.nickname) }
    var groupKey by rememberSaveable { mutableStateOf(if(editing) currentAge.prefKey else initial.group.prefKey) }
    var avatar by rememberSaveable { mutableIntStateOf(initial.avatar) }
    var goal by rememberSaveable { mutableIntStateOf(initial.dailyGoal) }
    var greeted by rememberSaveable { mutableStateOf(false) }
    var greetings by rememberSaveable { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var finished by rememberSaveable { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var lastTapMs by remember { mutableLongStateOf(0L) }
    val question = listOf("Nama kamu siapa?", "Kamu masih TK atau sudah SD?", "Pilih gaya Nuri favoritmu!",
        "Mau main dan belajar berapa lama?", "Coba Sapa Nuri!")
    val safeStep = step.coerceIn(0, question.lastIndex)
    val group = AgeGroup.fromKey(groupKey)
    val scope = rememberCoroutineScope()
    val feedback = LocalFeedback.current
    val reduce = rememberReduceMotion()
    val direction = LocalLayoutDirection.current
    val focusManager = LocalFocusManager.current
    fun move(next: Int, complete: Boolean = false) {
        if (busy || finished) return
        busy = true
        if (complete) finished = true
        if (complete && !editing) onBeginFinish()
        status = ""
        val clampedStep = next.coerceIn(0, question.lastIndex)
        val draft = LearnerProfile(name, group, avatar, goal, clampedStep, complete)
        scope.launch {
            try {
                // Editing an existing profile remains cancellable until final confirmation.
                if (complete) onApplyAge(group)
                if (!editing || complete) store.save(draft)
                if (complete) onFinish() else { step = clampedStep; if (clampedStep != 4) greeted = false }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
                if (complete) finished = false
                onFinishFailed()
                status = tr("Pengaturan tidak dapat diakses")
            } finally {
                busy = false
            }
        }
    }
    LaunchedEffect(safeStep, greeted, greetings, editing) {
        if (safeStep == 4 && greeted && !editing && !finished) {
            kotlinx.coroutines.delay(900)
            move(4, true)
        }
    }
    BackHandler { if (safeStep > 0) move(safeStep - 1) else if (editing) onCancel() }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(AmmaPrimaryContainer, AmmaBackground)))
        .safeDrawingPadding().imePadding().padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if(safeStep>0 || editing) AmmaIconButton(AmmaIcons.ArrowBack,tr("Kembali"),onClick={if(safeStep>0) move(safeStep-1) else onCancel()})
            else Spacer(Modifier.size(48.dp))
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center) {
                repeat(5) { i ->
                    Icon(AmmaIcons.Star, contentDescription = null, tint = if(i<safeStep || (safeStep==4 && greeted)) AmmaSunshineDark else if(i==safeStep) AmmaPrimary else AmmaOutline,
                        modifier = Modifier.padding(horizontal=3.dp).size(if(i==safeStep) 24.dp else 19.dp))
                }
            }
            TextButton(onClick={move(4,true)}, enabled=!busy && !finished) { Text(tr("Lewati")) }
        }
        SectionCard(Modifier.weight(1f).fillMaxWidth()) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
                horizontalAlignment=Alignment.CenterHorizontally, verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Text(tr(question[safeStep]), style=MaterialTheme.typography.headlineSmall, color=AmmaInk,
                    textAlign=TextAlign.Center)
                AnimatedContent(targetState=safeStep, transitionSpec={fadeIn(tween(if(reduce)0 else 180)).togetherWith(fadeOut(tween(if(reduce)0 else 100)))}, label="setup") { page ->
                    Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(10.dp)) {
                        when(page) {
                            0 -> {
                                NuriAvatar(Modifier.size(164.dp).pressScale { feedback?.play(Cue.POP) },avatar,R.drawable.nuri_waving,tr("Nuri menyapa"))
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it.take(24) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); move(1) }),
                                    label = { Text(tr("Nama panggilan")) },
                                )
                            }
                            1 -> AgeGroup.entries.forEachIndexed { index, age ->
                                SetupOption(age.rangeLabel, age.tagline, listOf("🧸","🎒","📚")[index], group==age) { groupKey=age.prefKey;feedback?.play(Cue.POP) }
                            }
                            2 -> {
                                NuriAvatar(Modifier.fillMaxWidth().height(200.dp).pointerInput(direction) {
                                    var dx=0f
                                    detectHorizontalDragGestures(onDragStart={dx=0f},onDragEnd={
                                        if(kotlin.math.abs(dx)>40.dp.toPx()) { val delta=if(dx<0)1 else -1;avatar=(avatar+(if(direction==LayoutDirection.Rtl)-delta else delta)+3)%3;feedback?.play(Cue.SWIPE) }
                                    }) { change,drag -> change.consume();dx+=drag }
                                }.pressScale { avatar=(avatar+1)%3; feedback?.play(Cue.POP) }.revealMotion(avatar),avatar)
                                Text(tr(costumeLabels[avatar]),style=MaterialTheme.typography.titleMedium,color=AmmaInk)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                    costumeLabels.forEachIndexed { i, label ->
                                        Surface(color=if(avatar==i) AmmaPrimaryContainer else AmmaSurfaceSubtle,shape=TileShape,
                                            modifier=Modifier.weight(1f).border(2.dp,if(avatar==i) AmmaPrimary else AmmaOutline,TileShape)
                                                .semantics{selected=avatar==i}.pressScale{avatar=i;feedback?.play(Cue.POP)}) {
                                            NuriAvatar(Modifier.height(84.dp).padding(6.dp),i,contentDescription=tr(label))
                                        }
                                    }
                                }
                            }
                            3 -> (1..3).forEach { n ->
                                SetupOption(tr(listOf("Santai","Semangat","Juara")[n-1]),tr("{0} menit / {1} misi",n*5,n),"★".repeat(n),goal==n){goal=n;feedback?.play(Cue.POP)}
                            }
                            4 -> {
                                val triggerGreet = {
                                    val now = android.os.SystemClock.elapsedRealtime()
                                    if (now - lastTapMs > 300L) {
                                        lastTapMs = now
                                        greeted = true
                                        greetings++
                                        feedback?.play(Cue.FINISH)
                                    }
                                }
                                NuriAvatar(Modifier.size(224.dp).revealMotion(greetings).activePulse(!greeted).pressScale(onClick = triggerGreet),avatar,if(greeted) R.drawable.nuri_celebrating else R.drawable.nuri_waving,tr("Coba Sapa Nuri!"))
                                Text(if(greeted) tr("Halo, {0}!",name.ifBlank{tr("Teman")}) else tr("Ketuk Nuri"),textAlign=TextAlign.Center,color=AmmaInk,style=MaterialTheme.typography.titleLarge)
                            }
                        }
                    }
                }
                if(status.isNotEmpty()) Text(status,style=MaterialTheme.typography.bodyMedium,color=AmmaInkSecondary)
            }
        }
        PrimaryButton(label=if(safeStep==4)tr("Selesai") else tr("Lanjut"), enabled=!busy && !finished && (safeStep!=4 || greeted),
            onClick={move(safeStep+1,safeStep==4)},modifier=Modifier.fillMaxWidth(),
            trailingIcon=if(safeStep==4)AmmaIcons.Check else AmmaIcons.ChevronRight)
    }
}

@Composable
private fun SetupOption(title: String, subtitle: String, symbol: String, selected: Boolean, onClick: () -> Unit) {
    SectionCard(Modifier.fillMaxWidth().semantics{this.selected=selected},
        containerColor=if(selected) AmmaPrimaryContainer else AmmaSurface,
        borderColor=if(selected) AmmaPrimary else AmmaOutline,onClick=onClick) {
        Row(Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=16.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(48.dp).clip(CircleShape).background(AmmaSunshineSoft), contentAlignment=Alignment.Center) {
                Text(symbol,color=AmmaWarm,style=MaterialTheme.typography.titleMedium)
            }
            Column(Modifier.weight(1f)) {
                Text(title,style=MaterialTheme.typography.titleMedium,color=AmmaInk)
                Text(subtitle,style=MaterialTheme.typography.bodyMedium.copy(lineHeight=22.sp),color=AmmaInkSecondary)
            }
            if(selected) Icon(AmmaIcons.Check,null,tint=AmmaSuccess,modifier=Modifier.size(24.dp))
        }
    }
}
