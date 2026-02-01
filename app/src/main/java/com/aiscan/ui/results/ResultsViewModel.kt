package com.aiscan.ui.results

import androidx.lifecycle.ViewModel
import com.aiscan.data.model.SearchResult
import com.aiscan.ui.SharedResultsHolder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class ResultsViewModel @Inject constructor(
    private val sharedResults: SharedResultsHolder
) : ViewModel() {

    private val _results = MutableStateFlow<List<SearchResult>>(emptyList())
    val results: StateFlow<List<SearchResult>> = _results

    init {
        _results.value = sharedResults.results
    }
}
