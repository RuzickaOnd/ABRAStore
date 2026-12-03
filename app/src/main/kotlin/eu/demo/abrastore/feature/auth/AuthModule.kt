package eu.demo.abrastore.feature.auth

import eu.demo.abrastore.BuildConfig
import eu.demo.abrastore.feature.auth.domain.LoginUseCase
import eu.demo.abrastore.feature.auth.ui.LoginViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val authModule = module {
    factoryOf(::LoginUseCase)
    viewModel {
        LoginViewModel(
            login = get(),
            sessionRepository = get(),
            defaultServerUrl = BuildConfig.DEFAULT_SERVER_URL,
            savedStateHandle = get(),
        )
    }
}
