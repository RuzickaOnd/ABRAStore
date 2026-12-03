package eu.demo.abrastore.core.network

import okhttp3.HttpUrl

/**
 * Target ABRA Gen API connection, e.g. `http://82.202.105.112:81/DEMO`.
 * [toString] never prints the password.
 */
class ConnectionConfig(
    val baseUrl: HttpUrl,
    val username: String,
    val password: String,
) {
    override fun toString(): String = "ConnectionConfig(baseUrl=$baseUrl, username=***, password=***)"
}
