# Render Compose Build 8 (Robolectric)
Gunakan salinan proyek, bukan checkout produksi. Salin CaptureActivity.kt ke app/src/debug/java/id/amma/, AndroidManifest.xml ke app/src/debug/, dan RenderTest.kt ke app/src/test/java/id/amma/. Jangan memasukkan CaptureActivity ke release.
Tambahkan ke akhir app/build.gradle pada salinan:
```groovy
android.testOptions.unitTests.includeAndroidResources = true
dependencies { testImplementation 'org.robolectric:robolectric:4.14.1' }
tasks.withType(Test).configureEach {
    maxHeapSize = "2200m"
    testLogging.showStandardStreams = true
}
```
Jalankan dari root (JDK 17, SDK 35):
```powershell
.\gradlew.bat testDebugUnitTest --tests id.amma.RenderTest
```
Robolectric perlu dependency development yang sudah tersedia di Gradle cache/Maven; app produksi tetap offline. Render API 34, 320×640dp (Arab RTL), 360×720dp (Indonesia dan Mandarin), 412×840dp (Inggris), 44 PNG target ke app/build/outputs/robo-screens. Uji render ini bukan uji sensor, audio perangkat fisik, atau semua event gestur.
