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

    fun searchChapter(query: String, chapterFile: File, chapterId: Int): List<SearchResult> {
        val bookText = Jsoup.parse(chapterFile, "UTF-8").body().text()
        val chapterResults = repository.search(query, bookText, chapterId)

        return chapterResults
    }

    fun searchBook(query: String, chapters: List<Chapter>){

        viewModelScope.launch(Dispatchers.Default) {

            chapters.forEach { chapter ->
                // Get chapter file
                val chapterFile = File(chapter.url)

                // Get search results and add them to list
                val results = searchChapter(query, chapterFile, chapter.chapterId)
                _searchResults.value = searchResults.value + results

            }
         }

}

    fun clearSearchResults() {
        viewModelScope.launch(Dispatchers.Default) {
            _searchResults.value = emptyList()
        }
    }
}