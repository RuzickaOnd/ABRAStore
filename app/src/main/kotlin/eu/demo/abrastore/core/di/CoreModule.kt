package eu.demo.abrastore.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import eu.demo.abrastore.BuildConfig
import eu.demo.abrastore.core.common.DefaultDispatcherProvider
import eu.demo.abrastore.core.common.DispatcherProvider
import eu.demo.abrastore.core.network.AbraInterceptor
import eu.demo.abrastore.core.network.ConnectionHolder
import eu.demo.abrastore.core.network.NetworkFactory
import eu.demo.abrastore.core.network.PingApi
import eu.demo.abrastore.core.picture.data.PictureApi
import eu.demo.abrastore.core.picture.data.StoreCardImageRepositoryImpl
import eu.demo.abrastore.core.picture.domain.StoreCardImageRepository
import eu.demo.abrastore.core.session.data.CredentialCipher
import eu.demo.abrastore.core.session.data.KeystoreCredentialCipher
import eu.demo.abrastore.core.session.data.LoginDefaultsConfig
import eu.demo.abrastore.core.session.data.SessionLocalDataSource
import eu.demo.abrastore.core.session.data.SessionRepositoryImpl
import eu.demo.abrastore.core.session.domain.SessionRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Retrofit
import kotlin.time.Clock

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session")
private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

val SESSION_DATASTORE = named("sessionDataStore")
val SETTINGS_DATASTORE = named("settingsDataStore")

val coreModule = module {
    single<DispatcherProvider> { DefaultDispatcherProvider() }
    single<Clock> { Clock.System }

    // Storage
    single(SESSION_DATASTORE) { androidContext().sessionDataStore }
    single(SETTINGS_DATASTORE) { androidContext().settingsDataStore }

    // Network
    single { NetworkFactory.json() }
    singleOf(::ConnectionHolder)
    singleOf(::AbraInterceptor)
    single { NetworkFactory.okHttpClient(get()) }
    single { NetworkFactory.retrofit(get(), get()) }
    single { get<Retrofit>().create(PingApi::class.java) }
    single { get<Retrofit>().create(PictureApi::class.java) }

    // Session
    single<CredentialCipher> { KeystoreCredentialCipher() }
    single { SessionLocalDataSource(get(SESSION_DATASTORE)) }
    // PREFILL_* are DEBUG-ONLY (from local.properties); release builds always get empty strings (D-012).
    single {
        LoginDefaultsConfig(
            defaultServerUrl = BuildConfig.DEFAULT_SERVER_URL,
            prefillUsername = BuildConfig.PREFILL_USERNAME,
            prefillPassword = BuildConfig.PREFILL_PASSWORD,
        )
    }
    singleOf(::SessionRepositoryImpl) { bind<SessionRepository>() }

    // Shared store card images
    singleOf(::StoreCardImageRepositoryImpl) { bind<StoreCardImageRepository>() }
}
