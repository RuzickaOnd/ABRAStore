package eu.demo.abrastore.core.network

import eu.demo.abrastore.core.common.AppResult
import eu.demo.abrastore.core.common.DataError
import eu.demo.abrastore.core.util.AppLogger
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownServiceException
import kotlin.coroutines.cancellation.CancellationException

/**
 * Error boundary of the data layer: runs [block] and maps every exception to [DataError].
 * [CancellationException] is always rethrown.
 */
suspend fun <T> safeApiCall(json: Json, block: suspend () -> T): AppResult<T> = try {
    AppResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    AppLogger.w("SafeApiCall", "API call failed: ${e::class.simpleName}")
    AppResult.Failure(e.toDataError(json))
}

internal fun Exception.toDataError(json: Json): DataError = when (this) {
    is HttpException -> when (code()) {
        401, 403 -> DataError.Unauthorized
        404 -> DataError.NotFound
        else -> DataError.Server(code(), parseServerMessage(json))
    }
    is NoActiveConnectionException -> DataError.Unauthorized
    is UnknownServiceException ->
        if (message.orEmpty().contains("CLEARTEXT", ignoreCase = true)) DataError.CleartextNotPermitted else DataError.Network
    is SocketTimeoutException -> DataError.Timeout
    is IOException -> DataError.Network
    is SerializationException -> DataError.Serialization
    is IllegalArgumentException -> DataError.Serialization
    else -> DataError.Unknown
}

private fun HttpException.parseServerMessage(json: Json): String? = runCatching {
    response()?.errorBody()?.string()?.let { body ->
        json.decodeFromString<AbraErrorDto>(body).description
    }
}.getOrNull()?.takeIf { it.isNotBlank() }

/** ABRA Gen API error body: `{"title": "...", "description": "...", ...}` */
@Serializable
internal data class AbraErrorDto(
    val title: String? = null,
    val description: String? = null,
)
