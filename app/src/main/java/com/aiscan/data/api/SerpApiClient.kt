package com.aiscan.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

interface SerpApiClient {
    @GET("search.json")
    suspend fun reverseImageSearch(
        @Query("engine") engine: String = "google_reverse_image",
        @Query("image_url") imageUrl: String,
        @Query("api_key") apiKey: String
    ): SerpApiResponse
}

@JsonClass(generateAdapter = true)
data class SerpApiResponse(
    @Json(name = "knowledge_graph") val knowledgeGraph: KnowledgeGraph? = null,
    @Json(name = "inline_images") val inlineImages: List<InlineImage>? = null,
    @Json(name = "image_results") val imageResults: List<ImageResult>? = null
)

@JsonClass(generateAdapter = true)
data class KnowledgeGraph(
    val title: String? = null,
    val description: String? = null,
    val source: Source? = null
)

@JsonClass(generateAdapter = true)
data class Source(
    val name: String? = null,
    val link: String? = null
)

@JsonClass(generateAdapter = true)
data class InlineImage(
    val source: String? = null,
    val link: String? = null,
    val title: String? = null
)

@JsonClass(generateAdapter = true)
data class ImageResult(
    val title: String? = null,
    val link: String? = null,
    val source: String? = null
)
