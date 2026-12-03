package eu.demo.abrastore.feature.storecard.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface StoreCardApi {
    @GET("storecards")
    suspend fun storeCards(
        @Query("where") where: String,
        @Query("select") select: String = "id,code,name,ean,mainunitcode",
        @Query("orderby") orderBy: String = "name",
        @Query("take") take: Int = 50,
    ): List<StoreCardSummaryDto>

    @GET("storecards/{id}")
    suspend fun storeCard(
        @Path("id") id: String,
        @Query("select") select: String =
            "id,code,name,shortname,ean,mainunitcode,storecardcategory_id.name,specification,note,vatrate",
    ): StoreCardDetailDto

    @GET("storecards/{id}/storeunits")
    suspend fun storeUnits(
        @Path("id") id: String,
        @Query("select") select: String = "id,code,ean,unitrate,ismain,description",
        @Query("orderby") orderBy: String = "unitrate",
    ): List<StoreUnitDto>

    @GET("storesubcards")
    suspend fun storeSubCards(
        @Query("where") where: String,
        @Query("select") select: String = "id,store_id.code,store_id.name,quantity",
        @Query("orderby") orderBy: String = "store_id.code",
    ): List<StoreSubCardDto>
}
