package eu.demo.abrastore.core.picture.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PictureApi {
    @GET("storecards/{id}")
    suspend fun storeCardMainPicture(
        @Path("id") storeCardId: String,
        @Query("select") select: String = "id,picture_id",
    ): StoreCardPictureRefDto

    @GET("storecards/{id}/pictures")
    suspend fun storeCardPictures(
        @Path("id") storeCardId: String,
        @Query("select") select: String = "id,posindex,picture_id",
        @Query("orderby") orderBy: String = "posindex",
    ): List<StoreCardPictureRowDto>

    @GET("pictures/{id}")
    suspend fun picture(
        @Path("id") pictureId: String,
        @Query("select") select: String = "id,picturedata",
    ): PictureDto
}

@Serializable
data class StoreCardPictureRefDto(
    val id: String,
    @SerialName("picture_id") val pictureId: String? = null,
)

@Serializable
data class StoreCardPictureRowDto(
    val id: String,
    @SerialName("posindex") val posIndex: Int = 0,
    @SerialName("picture_id") val pictureId: String? = null,
)

/** `picturedata` is the clean Base64 image (unlike `blobdata`, which has a Delphi class-name prefix). */
@Serializable
data class PictureDto(
    val id: String,
    @SerialName("picturedata") val pictureData: String? = null,
)
