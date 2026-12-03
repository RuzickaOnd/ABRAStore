package eu.demo.abrastore.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object LoginKey : NavKey

@Serializable
data object EasterEggKey : NavKey

@Serializable
data object HomeKey : NavKey

@Serializable
data object SettingsKey : NavKey

@Serializable
data object ActivitySelectionKey : NavKey

@Serializable
data object ReceiptListKey : NavKey

@Serializable
data class ReceiptDetailKey(val receiptId: String, val receiptNumber: String) : NavKey

@Serializable
data class StoreCardSearchKey(val initialQuery: String? = null) : NavKey

@Serializable
data class StoreCardDetailKey(val storeCardId: String) : NavKey

@Serializable
data object ScannerKey : NavKey
