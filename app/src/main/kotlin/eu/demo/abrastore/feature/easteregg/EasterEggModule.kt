package eu.demo.abrastore.feature.easteregg

import eu.demo.abrastore.feature.easteregg.ui.EasterEggViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val easterEggModule = module {
    viewModelOf(::EasterEggViewModel)
}
