package id.amma.domain

import id.amma.domain.model.AgeGroup
import id.amma.domain.model.Surah
import kotlin.math.abs
import kotlin.random.Random

enum class ClozeMode { END_SOUND, MARK, WORDS, CONTINUE }
data class Blank(val wordIndex:Int,val answer:String,val options:List<String>,val prefix:String="",val suffix:String="")
data class AdaptiveQuestion(val verseIndex:Int,val words:List<String>,val blanks:List<Blank>,val mode:ClozeMode,val translation:String)
object AdaptiveCloze {
    val marks=listOf("َ","ِ","ُ","ْ","ّ")
    fun build(surahs:List<Surah>, surahIndex:Int, age:AgeGroup, seed:Int=0):List<AdaptiveQuestion> {
        val surah=surahs[surahIndex]
        fun words(s:String)=s.trim().split(Regex("\\s+")).filter{it.isNotBlank()}
        val pool=(surah.verses.flatMap{words(it.text)}+surahs.flatMap{it.verses}.flatMap{words(it.text)}).distinct()
        return surah.verses.mapIndexed { i,v ->
            val w=words(v.text)
            val random=Random(surahIndex*1009+i*37+seed*131)
            val markIndices=w.flatMapIndexed{wi,word->word.mapIndexedNotNull{ci,c->if(c.toString() in marks)wi to ci else null}}
            val mode=when(age){
                AgeGroup.KECIL->if((i+seed)%2==1&&markIndices.isNotEmpty())ClozeMode.MARK else ClozeMode.END_SOUND
                AgeGroup.TUMBUH->ClozeMode.WORDS
                AgeGroup.MANDIRI->if(i>0&&i%3==2)ClozeMode.CONTINUE else ClozeMode.WORDS
            }
            fun options(answer:String):List<String> {
                val localEndings=surah.verses.map{words(it.text).last()}.distinct().filter{it!=answer}
                val alternatives=pool.filter{it!=answer}.sortedBy{abs(it.length-answer.length)}
                val distractors=if(mode==ClozeMode.END_SOUND&&localEndings.isNotEmpty())localEndings.shuffled(random).take(1) else alternatives.take(16).shuffled(random).take(age.clozeChoices-1)
                return (listOf(answer)+distractors).shuffled(random)
            }
            val blanks=if(mode==ClozeMode.MARK) {
                val (wi,ci)=markIndices[(i+seed)%markIndices.size]
                val word=w[wi];val answer=word[ci].toString()
                listOf(Blank(wi,answer,(listOf(answer)+marks.filter{it!=answer}.shuffled(random).take(1)).shuffled(random),word.substring(0,ci),word.substring(ci+1)))
            } else {
                val count=when(age){AgeGroup.KECIL->1;AgeGroup.TUMBUH->if(i%2==0)1 else 2;AgeGroup.MANDIRI->if(mode==ClozeMode.CONTINUE)minOf(3,w.size) else 2+(i%2)}.coerceAtMost(w.size)
                val start=if(mode==ClozeMode.CONTINUE)0 else if(age==AgeGroup.TUMBUH&&w.size>count&&i%2==0)(w.size-count)/2 else w.size-count
                (start until start+count).map{j->Blank(j,w[j],options(w[j]))}
            }
            AdaptiveQuestion(i,w,blanks,mode,v.translation)
        }
    }
    fun accept(question:AdaptiveQuestion,solved:Int,answer:String):Int =
        if(question.blanks.getOrNull(solved)?.answer==answer) solved+1 else solved
}
