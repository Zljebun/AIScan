package com.aiscan.data.search

import com.aiscan.data.model.FaceResult
import com.aiscan.data.model.SearchResult
import javax.inject.Inject

class PlaceholderSearchService @Inject constructor() : SearchService {
    override val name = "Placeholder"

    override suspend fun search(face: FaceResult): SearchResult {
        return SearchResult.unknown(face.id)
    }
}
