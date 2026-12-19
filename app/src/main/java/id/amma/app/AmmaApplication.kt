package id.amma.app

import android.app.Application
import id.amma.core.locale.AppLocale

class AmmaApplication : Application() {
    private var current: AppContainer? = null
    val container: AppContainer
        get() = current ?: AppContainer(applicationContext).also { current = it }

    override fun onCreate() {
        super.onCreate()
        AppLocale.initialize(this)
    }

    fun changeLanguage(code: String): Boolean {
        if (!AppLocale.save(this, code)) return false
        current?.shutdown()
        current = null
        AppLocale.initialize(this)
        return true
    }
}
