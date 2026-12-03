package eu.demo.abrastore.core.network

import okhttp3.Credentials
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

/**
 * Rewrites the placeholder base URL used by Retrofit to the user-configured ABRA connection
 * and adds HTTP Basic authentication.
 *
 * A request may carry its own [ConnectionConfig] as an OkHttp tag (used to verify credentials
 * during login before the session exists); otherwise the active connection from [ConnectionHolder] is used.
 */
class AbraInterceptor(private val holder: ConnectionHolder) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val config = original.tag(ConnectionConfig::class.java)
            ?: holder.current.value
            ?: throw NoActiveConnectionException()

        val relativePath = original.url.encodedPath.removePrefix("/")
        val url = config.baseUrl.newBuilder()
            .addEncodedPathSegments(relativePath)
            .encodedQuery(original.url.encodedQuery)
            .build()

        val request = original.newBuilder()
            .url(url)
            .header("Authorization", Credentials.basic(config.username, config.password, Charsets.UTF_8))
            .header("Accept", "application/json")
            .build()
        return chain.proceed(request)
    }
}

/** Thrown when an authenticated call is made without an active session. */
class NoActiveConnectionException : IOException("No active ABRA connection")

/** Placeholder base URL; every request is rewritten by [AbraInterceptor]. */
const val PLACEHOLDER_BASE_URL = "http://abra.invalid/"
