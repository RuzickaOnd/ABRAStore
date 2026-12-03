package eu.demo.abrastore.feature.receipt

import eu.demo.abrastore.feature.receipt.data.ReceiptRepositoryImpl
import eu.demo.abrastore.feature.receipt.data.remote.ReceiptApi
import eu.demo.abrastore.feature.receipt.domain.ReceiptRepository
import eu.demo.abrastore.feature.receipt.ui.detail.ReceiptDetailViewModel
import eu.demo.abrastore.feature.receipt.ui.list.ReceiptListViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import retrofit2.Retrofit

val receiptModule = module {
    single { get<Retrofit>().create(ReceiptApi::class.java) }
    singleOf(::ReceiptRepositoryImpl) { bind<ReceiptRepository>() }
    viewModelOf(::ReceiptListViewModel)
    viewModel { (receiptId: String, receiptNumber: String) ->
        ReceiptDetailViewModel(
            receiptId = receiptId,
            receiptNumber = receiptNumber,
            receiptRepository = get(),
            imageRepository = get(),
        )
    }
}
