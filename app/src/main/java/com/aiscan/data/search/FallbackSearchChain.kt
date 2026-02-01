package com.aiscan.data.search

import com.aiscan.data.model.FaceResult
import com.aiscan.data.model.SearchResult
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

class FallbackSearchChain @Inject constructor(
    private val services: List<SearchService>
) {
    suspend fun search(
        face: FaceResult,
        onStatus: (String) -> Unit = {}
    ): SearchResult {
        for (service in services) {
            onStatus("Trying ${service.name}...")
            try {
                val result = withTimeout(15_000L) { service.search(face) }
                if (result != null && result.confidence > 0.5f) {
                    return result
                }
            } catch (e: Exception) {
                // Log and continue to next service
            }
        }
        return SearchResult.unknown(face.id)
    }
}
