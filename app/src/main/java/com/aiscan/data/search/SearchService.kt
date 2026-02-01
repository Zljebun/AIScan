package com.aiscan.data.search

import com.aiscan.data.model.FaceResult
import com.aiscan.data.model.SearchResult

interface SearchService {
    val name: String
    suspend fun search(face: FaceResult): SearchResult?
}
