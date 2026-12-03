package eu.demo.abrastore

import android.app.Application
import android.os.StrictMode
import eu.demo.abrastore.core.di.coreModule
import eu.demo.abrastore.feature.auth.authModule
import eu.demo.abrastore.feature.easteregg.easterEggModule
import eu.demo.abrastore.feature.home.homeModule
import eu.demo.abrastore.feature.receipt.receiptModule
import eu.demo.abrastore.feature.settings.settingsModule
import eu.demo.abrastore.feature.storecard.storeCardModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) enableStrictMode()

        startKoin {
            androidContext(this@App)
            modules(
                coreModule,
                appModule,
                authModule,
                easterEggModule,
                homeModule,
                receiptModule,
                storeCardModule,
                settingsModule,
            )
        }
    }

    private fun enableStrictMode() {
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build(),
        )
        StrictMode.setVmPolicy(
            StrictMode.VmPolicy.Builder().detectAll().penaltyLog().build(),
        )
    }
}

private val appModule = module {
    viewModelOf(::AppViewModel)
}
