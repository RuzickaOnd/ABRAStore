package eu.demo.abrastore.core.common

/** Domain-level error model shared by all features. */
sealed interface DataError {
    /** No connection, DNS failure, connection refused. */
    data object Network : DataError

    /** The server did not answer in time. */
    data object Timeout : DataError

    /** HTTP 401 / 403 — wrong credentials or missing rights. */
    data object Unauthorized : DataError

    /** HTTP 404 — the resource (or API connection) does not exist. */
    data object NotFound : DataError

    /** The server URL is not a valid http(s) URL. */
    data object InvalidServerUrl : DataError

    /** Plain HTTP is blocked by the network security config for this host. */
    data object CleartextNotPermitted : DataError

    /** The response could not be parsed. */
    data object Serialization : DataError

    /** Any other HTTP error; [message] is the server-provided description when available. */
    data class Server(val code: Int, val message: String?) : DataError

    data object Unknown : DataError
}
