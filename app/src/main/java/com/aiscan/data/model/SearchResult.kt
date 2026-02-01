package com.aiscan.data.model

data class SearchResult(
    val faceId: Int,
    val name: String,
    val description: String,
    val confidence: Float,
    val source: String,
    val links: List<String> = emptyList(),
    val imageUrl: String? = null
) {
    companion object {
        fun unknown(faceId: Int) = SearchResult(
            faceId = faceId,
            name = "Unknown person",
            description = "Could not identify this person. Try a clearer photo.",
            confidence = 0f,
            source = "none"
        )
    }
}
