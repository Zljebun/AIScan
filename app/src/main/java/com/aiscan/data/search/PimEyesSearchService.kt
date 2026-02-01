package com.aiscan.data.search

import android.graphics.Bitmap
import com.aiscan.data.api.PimEyesApiClient
import com.aiscan.data.model.FaceResult
import com.aiscan.data.model.SearchResult
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import javax.inject.Inject

class PimEyesSearchService @Inject constructor(
    private val pimEyesApiClient: PimEyesApiClient,
    private val apiKey: String
) : SearchService {

    override val name = "PimEyes"

    override suspend fun search(face: FaceResult): SearchResult? {
        if (apiKey.isBlank()) return null

        val baos = ByteArrayOutputStream()
        face.croppedBitmap.compress(Bitmap.CompressFormat.JPEG, 90, baos)
        val bytes = baos.toByteArray()

        val imagePart = MultipartBody.Part.createFormData(
            "image",
            "face.jpg",
            bytes.toRequestBody("image/jpeg".toMediaType())
        )

        val response = pimEyesApiClient.searchByFace(
            image = imagePart,
            apiKey = apiKey
        )

        val results = response.results
        if (results.isNullOrEmpty()) return null

        val topResult = results.first()
        val similarity = topResult.similarity ?: 0f

        if (similarity < 0.5f) return null

        return SearchResult(
            faceId = face.id,
            name = topResult.title ?: "Match found",
            description = "Similarity: ${(similarity * 100).toInt()}%",
            confidence = similarity,
            source = "PimEyes",
            links = results.mapNotNull { it.sourceUrl },
            imageUrl = topResult.thumbnailUrl
        )
    }
}
