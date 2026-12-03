package eu.demo.abrastore.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalLocale
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toLocalDateTime
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.time.Instant

// No preview: non-UI helpers (formatting only).
/** Locale of the current (per-app) configuration. */
@Composable
@ReadOnlyComposable
fun currentLocale(): Locale = LocalLocale.current.platformLocale

/** Locale-aware date + time in the device time zone, e.g. "27. 11. 2026 12:21" / "Nov 27, 2026, 12:21 PM". */
fun formatDateTime(instant: Instant, locale: Locale, timeZone: TimeZone = TimeZone.currentSystemDefault()): String =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        .withLocale(locale)
        .format(instant.toLocalDateTime(timeZone).toJavaLocalDateTime())

/** Locale-aware number with up to 3 decimals (quantities). */
fun formatQuantity(value: Double, locale: Locale): String =
    NumberFormat.getNumberInstance(locale).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 3
    }.format(value)

@Composable
@ReadOnlyComposable
fun formatDateTime(instant: Instant): String = formatDateTime(instant, currentLocale())

@Composable
@ReadOnlyComposable
fun formatQuantity(value: Double): String = formatQuantity(value, currentLocale())
