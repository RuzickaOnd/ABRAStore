package eu.demo.abrastore.core.ui

import android.content.res.Resources
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource

/** Text produced by ViewModels without touching Context; resolved in the UI. */
@Immutable
sealed interface UiText {
    data class Dynamic(val value: String) : UiText

    data class StringRes(@param:androidx.annotation.StringRes val id: Int, val args: List<Any> = emptyList()) : UiText

    data class Plural(@param:PluralsRes val id: Int, val count: Int, val args: List<Any> = emptyList()) : UiText
}

// No preview: non-UI helper (string resolution only).
@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Dynamic -> value
    is UiText.StringRes -> stringResource(id, *args.toTypedArray())
    is UiText.Plural -> pluralStringResource(id, count, *args.toTypedArray())
}

fun UiText.asString(resources: Resources): String = when (this) {
    is UiText.Dynamic -> value
    is UiText.StringRes -> resources.getString(id, *args.toTypedArray())
    is UiText.Plural -> resources.getQuantityString(id, count, *args.toTypedArray())
}

fun uiText(@StringRes id: Int, vararg args: Any): UiText = UiText.StringRes(id, args.toList())
