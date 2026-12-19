package id.amma
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.*
import org.robolectric.annotation.*
import org.robolectric.Shadows.shadowOf
import android.os.Looper
import android.graphics.Bitmap
import android.graphics.Canvas
import java.time.Duration
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34], qualifiers="w360dp-h720dp-port-hdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RenderTest {
 private fun gallery(label:String,language:String,pages:List<Int>){
    val app=RuntimeEnvironment.getApplication() as id.amma.app.AmmaApplication
    app.changeLanguage(language)
    val loop=shadowOf(Looper.getMainLooper())
    val out=File("build/outputs/robo-screens/$label").apply{mkdirs()}
    val seen=mutableSetOf<String>()
    for(i in pages){
        val intent=android.content.Intent(app,CaptureActivity::class.java).putExtra("page",i)
        val controller=Robolectric.buildActivity(CaptureActivity::class.java,intent).setup()
        val a=controller.get()
        repeat(16){loop.idleFor(Duration.ofMillis(55));Thread.sleep(5)}
        val view=a.window.decorView
        val b=Bitmap.createBitmap(view.width,view.height,Bitmap.Config.ARGB_8888)
        view.draw(Canvas(b))
        File(out,"shot-%02d.png".format(i+1)).outputStream().use{b.compress(Bitmap.CompressFormat.PNG,100,it)}
        b.recycle()
        val hash=java.security.MessageDigest.getInstance("SHA-256").digest(File(out,"shot-%02d.png".format(i+1)).readBytes()).joinToString(""){"%02x".format(it)}
        org.junit.Assert.assertTrue("duplicate $label page $i",seen.add(hash))
        controller.pause().stop().destroy()
        println("Captured $label page $i")
    }
    org.junit.Assert.assertEquals(pages.size,out.listFiles()?.count{it.extension=="png"})
 }
 @Test fun fullId(){gallery("360-id","id",(0..19).toList())}
 @Test @Config(sdk=[34],qualifiers="w320dp-h640dp-port-hdpi") fun compactArabic(){gallery("320-ar","ar",listOf(1,5,6,7,8,9,11,13,18))}
 @Test @Config(sdk=[34],qualifiers="w412dp-h840dp-port-hdpi") fun largeEnglish(){gallery("412-en","en",listOf(1,5,7,8,10,12,14,19))}
 @Test fun mandarin(){gallery("360-zh","zh",listOf(1,5,7,8,9,13,19))}
}
