package eu.demo.abrastore.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import eu.demo.abrastore.feature.auth.ui.LoginRoute
import eu.demo.abrastore.feature.easteregg.ui.EasterEggRoute
import eu.demo.abrastore.feature.home.ui.HomeRoute
import eu.demo.abrastore.feature.receipt.ui.activity.ActivitySelectionScreen
import eu.demo.abrastore.feature.receipt.ui.detail.ReceiptDetailRoute
import eu.demo.abrastore.feature.receipt.ui.list.ReceiptListRoute
import eu.demo.abrastore.feature.settings.ui.SettingsRoute
import eu.demo.abrastore.feature.storecard.ui.detail.StoreCardDetailRoute
import eu.demo.abrastore.feature.storecard.ui.scanner.ScannerRoute
import eu.demo.abrastore.feature.storecard.ui.search.StoreCardSearchRoute

// No preview: navigation host wiring only (screens have their own previews).
@Composable
fun AppNavigation(startKey: NavKey, modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(startKey)
    val back: () -> Unit = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) }

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = back,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<LoginKey> {
                LoginRoute(
                    onLoggedIn = { backStack.replaceAll(HomeKey) },
                    onShowEasterEgg = { backStack.add(EasterEggKey) },
                    onOpenSettings = { backStack.add(SettingsKey) },
                )
            }
            entry<EasterEggKey> {
                EasterEggRoute(onFinished = { if (backStack.lastOrNull() == EasterEggKey) back() })
            }
            entry<HomeKey> {
                HomeRoute(
                    onOpenActivitySelection = { backStack.add(ActivitySelectionKey) },
                    onOpenStoreInfo = { backStack.add(StoreCardSearchKey()) },
                    onOpenSettings = { backStack.add(SettingsKey) },
                    onLoggedOut = { backStack.replaceAll(LoginKey) },
                )
            }
            entry<SettingsKey> { SettingsRoute(onBack = back) }
            entry<ActivitySelectionKey> {
                ActivitySelectionScreen(onSelectReceipt = { backStack.add(ReceiptListKey) }, onBack = back)
            }
            entry<ReceiptListKey> {
                ReceiptListRoute(
                    onOpenReceipt = { backStack.add(ReceiptDetailKey(it.id, it.number)) },
                    onBack = back,
                )
            }
            entry<ReceiptDetailKey> { key ->
                ReceiptDetailRoute(receiptId = key.receiptId, receiptNumber = key.receiptNumber, onBack = back)
            }
            entry<StoreCardSearchKey> { key ->
                StoreCardSearchRoute(
                    initialQuery = key.initialQuery,
                    onOpenDetail = { backStack.add(StoreCardDetailKey(it)) },
                    onOpenScanner = { backStack.add(ScannerKey) },
                    onBack = back,
                )
            }
            entry<StoreCardDetailKey> { key ->
                StoreCardDetailRoute(storeCardId = key.storeCardId, onBack = back)
            }
            entry<ScannerKey> {
                ScannerRoute(
                    onOpenDetail = { id -> backStack.replaceLast(StoreCardDetailKey(id)) },
                    onOpenSearch = { query ->
                        backStack.removeAt(backStack.lastIndex)
                        if (backStack.lastOrNull() is StoreCardSearchKey) backStack.removeAt(backStack.lastIndex)
                        backStack.add(StoreCardSearchKey(query))
                    },
                    onBack = back,
                )
            }
        },
    )
}

/** Replaces the whole back stack with [key] (login ↔ home). */
private fun NavBackStack<NavKey>.replaceAll(key: NavKey) {
    add(key)
    while (size > 1) removeAt(0)
}

private fun NavBackStack<NavKey>.replaceLast(key: NavKey) {
    add(key)
    removeAt(lastIndex - 1)
}
