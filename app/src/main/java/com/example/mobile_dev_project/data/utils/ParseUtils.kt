
package com.example.mobile_dev_project.data.utils

import android.util.Log
import org.jsoup.Jsoup
import java.io.File
import java.nio.charset.StandardCharsets


object ParseUtils {

    fun parseFile(file: File, directoryUrl: String){
        // Used jsoup docs to figure out how to parse a html file
        // https://jsoup.org/cookbook/input/load-document-from-file
        val doc = Jsoup.parse(file, "UTF-8")

        Log.d("ParseUtils", "Created doc: ${file.name}")

        // Get book info
        val bookInfoElement = doc.selectFirst("#pg-machine-header")

        val titleElement = bookInfoElement?.selectFirst("p:has(strong:matchesOwn(Title))")
        val authorElement = bookInfoElement?.selectFirst("p:has(strong:matchesOwn(Author))")

        // Get text after colon or just use default text
        val title = titleElement?.text()?.removePrefix(": ")?.trim() ?: "Unknown Title"
        val author = authorElement?.text()?.removePrefix(": ")?.trim() ?: "Unknown Author"

        Log.d("ParseUtils","$title by $author")
        // Get chapters
        var chapterHeaders = doc.select("h2")

        chapterHeaders.forEach { header ->

        }
    }
}
