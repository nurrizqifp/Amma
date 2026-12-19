package id.amma.domain
import id.amma.data.local.parseSurahsJson
import id.amma.domain.model.AgeGroup
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class AdaptiveLearningTest {
    private val assets=listOf(File("src/main/assets"),File("app/src/main/assets")).first{it.exists()}
    private val book=parseSurahsJson(File(assets,"book.json").readText())
    @Test fun eachOf564VersesHasCorrectAgeSpecificChoicesAndExactSourceReconstruction(){
        for(age in AgeGroup.entries)for(surah in book){
            val qs=AdaptiveCloze.build(book,surah.index,age)
            assertEquals(surah.totalVerses,qs.size)
            for(q in qs){
                assertTrue(q.blanks.isNotEmpty())
                assertTrue(q.blanks.size<=if(age==AgeGroup.KECIL)1 else if(age==AgeGroup.TUMBUH)2 else 3)
                for((i,b) in q.blanks.withIndex()){
                    assertEquals(age.clozeChoices,b.options.distinct().size)
                    assertTrue(b.answer in b.options)
                    assertEquals(q.words[b.wordIndex],b.prefix+b.answer+b.suffix)
                    assertEquals(i,AdaptiveCloze.accept(q,i,"invalid"))
                    assertEquals(i+1,AdaptiveCloze.accept(q,i,b.answer))
                }
                assertEquals(q.blanks.size,AdaptiveCloze.accept(q,q.blanks.size,q.blanks.last().answer))
            }
        }
    }
    @Test fun allLettersMarksAndAgePlansArePresent(){
        assertEquals(28,WritingCurriculum.letters.size)
        assertEquals(5,WritingCurriculum.harakat.size)
        (WritingCurriculum.letters.values+WritingCurriculum.harakat.values).forEach{strokes->
            assertTrue(strokes.isNotEmpty());strokes.forEach{path->assertTrue(path.isNotEmpty());path.forEach{assertTrue(it.x in 0f..1f&&it.y in 0f..1f)}}
        }
        for(surah in book)for(age in AgeGroup.entries){
            val plan=WritingCurriculum.plan(surah,age)
            assertEquals(2,plan.size);assertTrue(plan.all{it.strokes.isNotEmpty()})
            if(age!=AgeGroup.KECIL)assertTrue(plan.any{it.word})
        }
    }
    @Test fun strokeDirectionAndRestart(){
        val p=LetterPattern("ب",WritingCurriculum.letters.getValue('ب').first())
        assertNull(TraceValidator.begin(p,0,p.points.last(),.06f).previous)
        var a=TraceValidator.begin(p,0,p.points.first(),.06f)
        for((start,end) in p.points.zipWithNext())for(i in 1..20){
            val t=i/20f;a=TraceValidator.step(p,a,TracePoint(start.x+(end.x-start.x)*t,start.y+(end.y-start.y)*t),.06f)
        }
        assertEquals(p.points.size,a.next)
    }
    @Test fun artHistoryKeepsUndoRedoAtomic(){
        val history=DrawingHistory<Int>();history.commit(listOf(1,2,3));history.commit(listOf(1,2,3,4,5))
        history.undo();assertEquals(listOf(1,2,3),history.current)
        history.redo();assertEquals(5,history.current.size);history.commit(emptyList());history.undo();assertEquals(5,history.current.size)
    }
    @Test fun everyAuthoredMultiPointStrokeCanBeTraced() {
        for((letter,paths) in WritingCurriculum.letters){
            for(path in paths.filter{it.size>1}){
                val pattern=LetterPattern(letter.toString(),path)
                var a=TraceValidator.begin(pattern,0,path.first(),.06f)
                for((start,end) in path.zipWithNext())for(i in 1..32){
                    val t=i/32f;a=TraceValidator.step(pattern,a,TracePoint(start.x+(end.x-start.x)*t,start.y+(end.y-start.y)*t),.06f)
                }
                assertEquals("$letter $path",path.size,a.next)
            }
        }
    }
}
