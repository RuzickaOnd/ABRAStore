package eu.demo.abrastore.core.network

import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/** Parses a user-entered ABRA connection URL. Returns null when it is not a valid http(s) URL. */
fun parseServerUrl(raw: String): HttpUrl? {
    val trimmed = raw.trim().trimEnd('/')
    if (trimmed.isEmpty()) return null
    val parsed = trimmed.toHttpUrlOrNull() ?: return null
    return parsed.newBuilder().query(null).fragment(null).build()
}
