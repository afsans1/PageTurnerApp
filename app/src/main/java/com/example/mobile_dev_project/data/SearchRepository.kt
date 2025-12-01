package com.example.mobile_dev_project.data

import javax.inject.Inject

class SearchRepository @Inject constructor() {

    fun search(query: String, text: String): List<SearchResult> {
        val searchResults = mutableListOf<SearchResult>()

        var startIndex = 0
        var endIndex = 0
        while (startIndex < text.length){
            // find match, start, and end index using indexOf
            val matchIndex = text.indexOf(query, startIndex, ignoreCase = true)

            if (matchIndex == -1){
                break
            }

            startIndex = matchIndex - 60
            endIndex = matchIndex + 140

            // get snippet and add to search results
            val snippet = text.substring(minOf(startIndex, text.length), minOf(endIndex, text.length))

            searchResults.add(SearchResult(snippet, matchIndex))
        }

        return searchResults
    }
}