
package com.example.mobile_dev_project.data.utils

import android.util.Log
import com.example.mobile_dev_project.data.Book
import com.example.mobile_dev_project.data.Chapter
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import java.io.File
import java.util.Date

/**
 *
 */
object ParseUtils {

    fun parseFile(file: File, directoryUrl: String, bookId: Int = 0): List<Chapter>{
        // Used jsoup docs to figure out how to parse a html file
        // https://jsoup.org/cookbook/input/load-document-from-file
        val doc = Jsoup.parse(file, "UTF-8")

        Log.d("ParseUtils", "Created doc: ${file.name}")

        // Get chapter headers
        val chapterHeaders = doc.select("h2")

        // For each header, we need to get the siblings after it
        val chapters: List<Chapter> = chapterHeaders.mapIndexed { index, header ->
            val chapterTitle = header.text()

            val chapterContent = getChapterContent(header)

            // Create chapter directory
            val chapterDirectory = File("$directoryUrl/chapters/")
            chapterDirectory.mkdir()

            // write to file and save it under chapters directory
            val newHtmlFile = File("$directoryUrl/chapters/", "${chapterTitle}.html")
            newHtmlFile.createNewFile()
            Log.d("ParseUtils", "Writing chapter to: ${newHtmlFile.absolutePath}")

            newHtmlFile.appendText(chapterContent)

            Log.d("ParseUtils", "Created chapter file: ${newHtmlFile.name}")

            Chapter(0, bookId, chapterTitle, index, newHtmlFile.absolutePath, "")
        }
        return chapters

    }

    fun getBookInfo(file: File, directoryUrl: String, downloadUrl: String): Book{
        // Construct cover image path
        val coverUrl = File(directoryUrl, "images/cover.jpg").absolutePath
        Log.d("CoverCheck", "directory url ${directoryUrl}")
        Log.d("CoverCheck", "Cover path: ${coverUrl}, Exists: ${File(coverUrl).exists()}")
        val doc = Jsoup.parse(file, "UTF-8")
        // Get book info element and then title + author elements
        val bookInfoElement = doc.selectFirst("#pg-machine-header")

        val titleElement = bookInfoElement?.selectFirst("p:has(strong:matchesOwn(Title))")
        val authorElement = bookInfoElement?.selectFirst("p:has(strong:matchesOwn(Author))")

        // Get text after colon or just use default text
        val title = titleElement?.text()?.removePrefix("Title: ")?.trim() ?: "Unknown Title"
        val author = authorElement?.text()?.removePrefix("Author: ")?.trim() ?: "Unknown Author"

        Log.d("ParseUtils","$title by $author")


        // Set dateCreated and lastAccessed to creation date initially
        // lastAccessed will be updated when user starts reading
        val creationDate = Date().toString()
        return Book(0, title, author, downloadUrl, coverUrl, directoryUrl, creationDate, creationDate)
    }

    /**
     * Returns the chapter content for each Element that is after the header
     * until it reaches another chapter header. It then returns the chapter
     */
    fun getChapterContent(header: Element, ): String{
        var chapterContent = ""

        header.nextElementSiblings().forEach { sibling ->

            // only return once you reach another chapter header
            if (sibling.tagName() == "h2"){
                // researched how to return within for each:
                // https://kotlinlang.org/docs/returns.html
                return@forEach
            }

            chapterContent += sibling.html()

        }
        return chapterContent
    }
}
