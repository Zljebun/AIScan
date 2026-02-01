package com.aiscan.data.search

import android.graphics.Bitmap
import com.aiscan.data.api.SerpApiClient
import com.aiscan.data.model.FaceResult
import com.aiscan.data.model.SearchResult
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import javax.inject.Inject

class SerpApiSearchService @Inject constructor(
    private val serpApiClient: SerpApiClient,
    private val okHttpClient: OkHttpClient,
    private val apiKey: String
) : SearchService {

    override val name = "SerpAPI"

    override suspend fun search(face: FaceResult): SearchResult? {
        if (apiKey.isBlank()) return null

        // Upload cropped face to temp image host to get a URL
        val imageUrl = uploadImage(face.croppedBitmap) ?: return null

        val response = serpApiClient.reverseImageSearch(
            imageUrl = imageUrl,
            apiKey = apiKey
        )

        // Try knowledge graph first
        val kg = response.knowledgeGraph
        if (kg?.title != null) {
            return SearchResult(
                faceId = face.id,
                name = kg.title,
                description = kg.description ?: "",
                confidence = 0.8f,
                source = "SerpAPI (Google)",
                links = listOfNotNull(kg.source?.link)
            )
        }

        // Try image results
        val topResults = response.imageResults?.take(3)
        if (!topResults.isNullOrEmpty()) {
            val bestResult = topResults.first()
            return SearchResult(
                faceId = face.id,
                name = bestResult.title ?: "Possible match",
                description = topResults.joinToString("\n") { "${it.title}: ${it.link}" },
                confidence = 0.6f,
                source = "SerpAPI (Google)",
                links = topResults.mapNotNull { it.link }
            )
        }

        return null
    }

    private suspend fun uploadImage(bitmap: Bitmap): String? {
        return try {
            val baos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, baos)
            val bytes = baos.toByteArray()

            val body = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                    "image",
                    "face.jpg",
                    bytes.toRequestBody("image/jpeg".toMediaType())
                )
                .build()

            val request = Request.Builder()
                .url("https://tmpfiles.org/api/v1/upload")
                .post(body)
                .build()

            val response = okHttpClient.newCall(request).execute()
            val responseBody = response.body?.string()
            // tmpfiles.org returns JSON with url field
            val urlMatch = Regex("\"url\":\"(.*?)\"").find(responseBody ?: "")
            urlMatch?.groupValues?.get(1)?.replace("tmpfiles.org/", "tmpfiles.org/dl/")
        } catch (e: Exception) {
            null
        }
    }
}
