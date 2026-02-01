package com.aiscan.ui

import com.aiscan.data.model.SearchResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SharedResultsHolder @Inject constructor() {
    var results: List<SearchResult> = emptyList()
}
