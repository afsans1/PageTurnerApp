
package com.example.mobile_dev_project.data.utils

import android.util.Log
import com.example.mobile_dev_project.data.Book
import com.example.mobile_dev_project.data.Chapter
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.io.File
import java.util.Date

/**
 *
 */
object ParseUtils {

    fun parseFileForBook(file: File, directoryUrl: String): Book{
        // Used jsoup docs to figure out how to parse a html file
        // https://jsoup.org/cookbook/input/load-document-from-file
        val doc = Jsoup.parse(file, "UTF-8")

        Log.d("ParseUtils", "Created doc: ${file.name}")

        return getBookInfo(doc, directoryUrl)
    }

    fun parseFileForChapters(file: File, directoryUrl: String): MutableList<Chapter>{
        val doc = Jsoup.parse(file, "UTF-8")
        // Get chapter headers
        val chapterHeaders = doc.select(".chapter")
        val newChapters: MutableList<Chapter> = mutableListOf()

        // For each header, we need to get the siblings after it
        chapterHeaders.forEach { header ->
            val chapterTitle = header.text()

            // get chapter content and add new Chapter object to list
            val newChapter = getChapterContent(chapterTitle, header)
            newChapters.add(newChapter)
        }
    }

    fun getBookInfo(doc: Document, directoryUrl: String): Book{
        // Get book info element and then title + author elements
        val bookInfoElement = doc.selectFirst("#pg-machine-header")

        val titleElement = bookInfoElement?.selectFirst("p:has(strong:matchesOwn(Title))")
        val authorElement = bookInfoElement?.selectFirst("p:has(strong:matchesOwn(Author))")

        // Get text after colon or just use default text
        val title = titleElement?.text()?.removePrefix("Title: ")?.trim() ?: "Unknown Title"
        val author = authorElement?.text()?.removePrefix("Author: ")?.trim() ?: "Unknown Author"

        Log.d("ParseUtils","$title by $author")

        return Book(0, title, author, directoryUrl, Date().toString())
    }

    /**
     * Returns the chapter content for each Element that is after the header
     * until it reaches another chapter header. It then returns the chapter
     */
    fun getChapterContent(title: String, header: Element, ): Chapter{
        var chapterContent = ""

        header.nextElementSiblings().forEach { sibling ->

            // only return once you reach another chapter header
            if (sibling.id() == "chapter"){
                // researched how to return within for each:
                // https://kotlinlang.org/docs/returns.html
                return@forEach
            }

            chapterContent += sibling.html()


        }
        return Chapter(0, 0, title, chapterContent)
    }
}
