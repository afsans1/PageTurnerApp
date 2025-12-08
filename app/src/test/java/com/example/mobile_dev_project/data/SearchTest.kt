package com.example.mobile_dev_project.data

import org.junit.Assert.*
import org.junit.Test

internal class SearchTest {
    private val searchRepository = SearchRepository()

    @Test
    fun searchResult_returnSnippet() {
        val chapterText = "This is a sample chapter. It contains multiple words, and it includes the word TestQuery."
        val chapterId = 1
        val query = "TestQuery"

        val results = searchRepository.search(query, chapterText, chapterId)

        // Assert that at least one result was found
        assertTrue(results.isNotEmpty())

        // Assert that all snippets contain the query
        results.forEach { result ->
            assertTrue(
                result.snippet.contains(query, ignoreCase = true)
            )
        }
    }

    @Test
    fun searchQuery_resultsEmpty() {
        val chapterText = "This is a sample chapter without the search term."
        val chapterId = 1
        val query = "bad query"

        val results = searchRepository.search(query, chapterText, chapterId)

        assertTrue(results.isEmpty())
    }
}