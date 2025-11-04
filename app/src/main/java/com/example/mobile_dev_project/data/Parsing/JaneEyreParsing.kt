package com.example.mobile_dev_project.data.Parsing;

import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.select.Elements


//used this https://manserpatrice.medium.com/parse-html-with-jsoup-in-kotlin-69ab7fe4cb28
public class JaneEyreParsing {
    val url = "https://www.gutenberg.org/cache/epub/1342/pg1342-images.html#Chapter_I"
    val doc = Jsoup.connect(url).get()
    var chapters: Elements = doc.select(".chapter")
    val chapterList = mutableListOf<Chapter>()


    fun populateHtml(chapter: Element) {
        //Gets the title of the chapter if there is one
        val title = chapter.select("h2, h3").first()?.text() ?: "Untitled Chapter"
        //https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.text/-string-builder/
        val contentBuilder = StringBuilder()

        chapter.children().forEach { content ->
            //populating the string builder which each html element on a new line
            contentBuilder.append(content.text()).append("\n")
        }

        //removing any extra spaces
        val chapterContent = contentBuilder.toString().trim()
        chapterList.add(Chapter(title, chapterContent))
    }


    fun seperateChapters(){
        chapters.forEach { chapter ->
            populateHtml(chapter)
        }
    }
}
