package com.aiscan.data.model

sealed class SearchStatus {
    data object Idle : SearchStatus()
    data class Detecting(val message: String = "Detecting faces...") : SearchStatus()
    data class Searching(val faceIndex: Int, val totalFaces: Int, val service: String) : SearchStatus()
    data class Done(val results: List<SearchResult>) : SearchStatus()
    data class Error(val message: String) : SearchStatus()
}
