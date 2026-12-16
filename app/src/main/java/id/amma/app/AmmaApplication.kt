package id.amma.app

import android.app.Application

class AmmaApplication : Application() {
    val container: AppContainer by lazy { AppContainer(applicationContext) }
}
