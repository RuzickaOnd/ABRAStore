package eu.demo.abrastore.feature.receipt.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ReceiptApi {
    @GET("receiptcards")
    suspend fun receipts(
        @Query("where") where: String,
        @Query("select") select: String = "id,displayname,createdat\$date,firm_id.name",
        @Query("orderby") orderBy: String = "createdat\$date desc",
        @Query("take") take: Int = 200,
    ): List<ReceiptCardDto>

    @GET("receiptcards/{id}/rows")
    suspend fun rows(
        @Path("id") receiptId: String,
        @Query("select") select: String =
            "id,posindex,quantity,qunit,store_id.code,store_id.name,storecard_id,storecard_id.code,storecard_id.name",
        @Query("orderby") orderBy: String = "posindex",
        @Query("take") take: Int = 1,
    ): List<ReceiptRowDto>
}
