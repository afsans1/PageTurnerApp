package com.example.mobile_dev_project.data

import android.util.Log
import javax.inject.Inject

class SearchRepository @Inject constructor() {

    fun search(query: String, text: String, chapterId: Int): List<SearchResult> {
        val searchResults = mutableListOf<SearchResult>()

        var currentIndex = 0
        var startIndex = 0
        var endIndex = 0
        while (currentIndex < text.length){
            // find match, start, and end index using indexOf
            val matchIndex = text.indexOf(query, currentIndex, ignoreCase = true)

            if (matchIndex == -1){
                break
            }

            startIndex = maxOf(0, matchIndex - 60)
            endIndex = minOf(text.length, matchIndex + 140)

            // get snippet and add to search results
            val snippet = text.substring(minOf(startIndex, text.length), minOf(endIndex, text.length))

            searchResults.add(SearchResult(snippet, matchIndex, chapterId))

            Log.d("SearchRepository", "Add search result for query $query with chapter id $chapterId and match index $matchIndex")

            currentIndex = matchIndex + query.length

        }

        return searchResults
    }
}