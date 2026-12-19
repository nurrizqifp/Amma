package id.amma
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import id.amma.app.*
import id.amma.core.designsystem.*
import id.amma.feature.onboarding.*
import id.amma.feature.gameplay.gesture.*
import id.amma.feature.gameplay.ClozeScreen
import id.amma.core.feedback.LocalReduceMotion
import id.amma.core.locale.AppLocale
import id.amma.core.navigation.*
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import id.amma.domain.model.AgeGroup
import id.amma.core.audio.AudioPlaybackState

class CaptureActivity : ComponentActivity() {
 var page by mutableIntStateOf(0)
 var lang by mutableStateOf(AppLocale.code)
 override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    page=intent.getIntExtra("page",0)
    enableEdgeToEdge()
    val c=(application as AmmaApplication).container
    val s=c.surahRepository.getAllSurahs()
    setContent {
        CompositionLocalProvider(LocalReduceMotion provides true, LocalLayoutDirection provides (if(lang=="ar")LayoutDirection.Rtl else LayoutDirection.Ltr), LocalLearnerProfile provides LearnerProfile(nickname="Alya",avatar=1)) {
            AmmaTheme {
                key(page,lang) {
                    if(page<5) PersonalOnboarding(LearnerProfile(nickname="Alya",group=AgeGroup.KECIL,step=page,avatar=1),AgeGroup.KECIL,c.learnerProfile,{}, {},false,{})
                    else if(page in 5..8){
                        val age=when(page){5,6->AgeGroup.KECIL;7->AgeGroup.TUMBUH;else->AgeGroup.MANDIRI}
                        val verse=when(page){6,7->1;8->2;else->0}
                        ClozeScreen(s,0,verse,age,true,AudioPlaybackState(),{},{},{},{})
                    }else if(page in 9..11)Column(Modifier.fillMaxSize().safeDrawingPadding().background(AmmaBackground)){
                        AppTopBar("An-Nas");GestureChallenge(GestureActivity.TRACE,s[0],page==9,{},age=AgeGroup.entries[page-9])
                    }else if(page in 12..14)Column(Modifier.fillMaxSize().safeDrawingPadding().background(AmmaBackground)){
                        AppTopBar("Al-Falaq");GestureChallenge(GestureActivity.DRAW,s[1],true,{},artMode=ArtMode.entries[page-12])
                    }else if(page in 15..18)Column(Modifier.fillMaxSize().safeDrawingPadding().background(AmmaBackground)){
                        AppTopBar("An-Nas");GestureChallenge(listOf(GestureActivity.SCRATCH,GestureActivity.ROTATE,GestureActivity.RHYTHM,GestureActivity.FLING)[page-15],s[0],true,{})
                    }else if(page==19) GestureStudio(s[0],true,{})
                }
            }
        }
    }
 }
}
