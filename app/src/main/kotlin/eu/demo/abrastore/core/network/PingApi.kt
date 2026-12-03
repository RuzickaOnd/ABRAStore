package eu.demo.abrastore.core.network

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Tag

/** Lightweight authenticated call used to verify credentials and the connection URL. */
interface PingApi {
    @GET("pmstates")
    suspend fun ping(
        @Tag config: ConnectionConfig,
        @Query("select") select: String = "id",
        @Query("take") take: Int = 1,
    ): List<IdDto>
}

@Serializable
data class IdDto(val id: String)
