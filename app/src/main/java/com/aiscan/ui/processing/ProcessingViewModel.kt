package com.aiscan.ui.processing

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aiscan.data.model.SearchStatus
import com.aiscan.domain.SearchFacesUseCase
import com.aiscan.ui.SharedResultsHolder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProcessingViewModel @Inject constructor(
    private val searchFacesUseCase: SearchFacesUseCase,
    private val sharedResults: SharedResultsHolder
) : ViewModel() {

    private val _status = MutableStateFlow<SearchStatus>(SearchStatus.Idle)
    val status: StateFlow<SearchStatus> = _status

    fun startProcessing(imageUri: String) {
        val uri = Uri.parse(imageUri)
        viewModelScope.launch {
            searchFacesUseCase.invoke(uri).collect { status ->
                _status.value = status
                if (status is SearchStatus.Done) {
                    sharedResults.results = status.results
                }
            }
        }
    }
}
