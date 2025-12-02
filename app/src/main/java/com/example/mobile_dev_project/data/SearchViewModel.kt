package com.example.mobile_dev_project.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.jsoup.Jsoup
import java.io.File
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
private val repository: SearchRepository) : ViewModel() {

    private val _searchResults = MutableStateFlow<List<SearchResult>>(emptyList())
    val searchResults: StateFlow<List<SearchResult>> = _searchResults

    fun searchChapters(query: String, bookFile: File) {
        viewModelScope.launch(Dispatchers.Default) {
            val bookText = Jsoup.parse(bookFile, "UTF-8").body().text()
            val results = repository.search(query, bookText)
            _searchResults.value = results
        }
    }

    fun clearSearchResults() {
        viewModelScope.launch(Dispatchers.Default) {
            _searchResults.value = emptyList()
        }
    }
}