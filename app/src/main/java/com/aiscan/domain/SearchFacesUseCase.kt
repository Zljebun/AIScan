package com.aiscan.domain

import android.net.Uri
import com.aiscan.data.model.SearchResult
import com.aiscan.data.model.SearchStatus
import com.aiscan.data.search.FallbackSearchChain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class SearchFacesUseCase @Inject constructor(
    private val detectFaces: DetectFacesUseCase,
    private val searchChain: FallbackSearchChain
) {
    fun invoke(imageUri: Uri): Flow<SearchStatus> = flow {
        try {
            emit(SearchStatus.Detecting())

            val faces = try {
                detectFaces.invoke(imageUri)
            } catch (e: Exception) {
                emit(SearchStatus.Error("Failed to process image: ${e.localizedMessage ?: "Unknown error"}"))
                return@flow
            }

            if (faces.isEmpty()) {
                emit(SearchStatus.Error("No faces detected in this image. Try a photo with clearly visible faces."))
                return@flow
            }

            val cappedFaces = faces.take(5)
            val results = mutableListOf<SearchResult>()

            for ((index, face) in cappedFaces.withIndex()) {
                emit(SearchStatus.Searching(index + 1, cappedFaces.size, ""))

                val result = try {
                    searchChain.search(face) { serviceName ->
                        // Status callback from chain
                    }
                } catch (e: Exception) {
                    SearchResult.unknown(face.id)
                }
                results.add(result)
            }

            emit(SearchStatus.Done(results))
        } catch (e: Exception) {
            emit(SearchStatus.Error("An unexpected error occurred: ${e.localizedMessage ?: "Unknown error"}"))
        }
    }
}
