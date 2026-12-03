package eu.demo.abrastore.feature.storecard

import eu.demo.abrastore.feature.storecard.data.StoreCardRepositoryImpl
import eu.demo.abrastore.feature.storecard.data.remote.StoreCardApi
import eu.demo.abrastore.feature.storecard.domain.FindStoreCardByBarcodeUseCase
import eu.demo.abrastore.feature.storecard.domain.GetStoreCardDetailUseCase
import eu.demo.abrastore.feature.storecard.domain.SearchStoreCardsUseCase
import eu.demo.abrastore.feature.storecard.domain.StoreCardRepository
import eu.demo.abrastore.feature.storecard.ui.detail.StoreCardDetailViewModel
import eu.demo.abrastore.feature.storecard.ui.scanner.ScannerViewModel
import eu.demo.abrastore.feature.storecard.ui.search.StoreCardSearchViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import retrofit2.Retrofit

val storeCardModule = module {
    single { get<Retrofit>().create(StoreCardApi::class.java) }
    singleOf(::StoreCardRepositoryImpl) { bind<StoreCardRepository>() }
    factoryOf(::SearchStoreCardsUseCase)
    factoryOf(::FindStoreCardByBarcodeUseCase)
    factoryOf(::GetStoreCardDetailUseCase)
    viewModel { (initialQuery: String?) ->
        StoreCardSearchViewModel(
            initialQuery = initialQuery,
            search = get(),
            findByBarcode = get(),
            savedStateHandle = get(),
        )
    }
    viewModel { (storeCardId: String) -> StoreCardDetailViewModel(storeCardId = storeCardId, getDetail = get()) }
    viewModelOf(::ScannerViewModel)
}
