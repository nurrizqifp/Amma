package id.amma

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

val surahIdeaDescriptions = listOf(
    "An-Nas: Perisai perlindungan kepada Allah",
    "Al-Falaq: Fajar dan perlindungan dari gelap",
    "Al-Ikhlas: Lafaz Allah, keesaan Allah",
    "Al-Lahab: Api dan ranting pembawa kayu",
    "An-Nasr: Tasbih syukur atas pertolongan Allah",
    "Al-Kafirun: Masjid, keteguhan beribadah",
    "Al-Kautsar: Sungai nikmat yang melimpah",
    "Al-Ma'un: Berbagi makanan kepada sesama",
    "Quraisy: Kafilah unta dagang Quraisy",
    "Al-Fil: Pasukan gajah yang tertahan",
    "Al-Humazah: Hentikan ucapan yang menyakiti",
    "Al-'Asr: Waktu yang sangat berharga",
    "At-Takasur: Harta berlimpah dan rasa syukur",
    "Al-Qari'ah: Timbangan amal kebaikan",
    "Al-'Adiyat: Kuda perang yang berlari kencang",
    "Az-Zalzalah: Guncangan bumi di hari akhir",
    "Al-Bayyinah: Lembaran kitab suci yang nyata",
    "Al-Qadr: Lentera malam kemuliaan dan fajar",
    "Al-'Alaq: Bacalah (Iqra) dengan pena ilmu",
    "At-Tin: Buah tin sebagai sumpah mulia",
    "Asy-Syarh: Hati lapang diterangi kemudahan",
    "Ad-Duha: Cahaya pagi yang memberi harapan",
    "Al-Lail: Malam yang menutup siang",
    "Asy-Syams: Matahari yang bersinar terang",
    "Al-Balad: Negeri mulia dan jalan mendaki",
    "Al-Fajr: Terbit fajar di waktu subuh",
    "Al-Gasyiyah: Gurun, langit, dan ciptaan Allah",
    "Al-A'la: Al-A'la, Tuhan Yang Mahatinggi",
    "At-Tariq: Bintang malam yang menembus gelap",
    "Al-Buruj: Rasi bintang di langit",
    "Al-Insyiqaq: Langit yang terbelah oleh cahaya",
    "Al-Mutaffifin: Timbangan jujur dalam takaran",
    "Al-Infitar: Catatan amal saat bintang berjatuhan",
    "At-Takwir: Matahari yang digulung redup",
    "'Abasa: Mushaf pengingat dan keadilan sikap",
    "An-Nazi'at: Gunung yang terpancang teguh",
    "An-Naba': Berita besar tentang hari kebangkitan",
)

@Composable
fun SurahIconMedallion(
    surahIndex: Int,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    borderWidth: Dp = 0.dp,
    borderColor: Color = Color.Transparent,
    alpha: Float = 1f,
) {
    val idx = surahIndex.coerceIn(0, tokens.lastIndex)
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
            painter = painterResource(tokens[idx]),
            contentDescription = surahIdeaDescriptions.getOrElse(idx) { "" },
            modifier = Modifier
                .fillMaxSize(0.84f)
                .alpha(alpha),
            contentScale = ContentScale.Fit,
        )
    }
}
