package com.aiscan.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface PimEyesApiClient {
    @Multipart
    @POST("v1/search")
    suspend fun searchByFace(
        @Part image: MultipartBody.Part,
        @Query("api_key") apiKey: String
    ): PimEyesResponse
}

@JsonClass(generateAdapter = true)
data class PimEyesResponse(
    val results: List<PimEyesResult>? = null
)

@JsonClass(generateAdapter = true)
data class PimEyesResult(
    @Json(name = "thumbnail_url") val thumbnailUrl: String? = null,
    @Json(name = "source_url") val sourceUrl: String? = null,
    val title: String? = null,
    val similarity: Float? = null
)
