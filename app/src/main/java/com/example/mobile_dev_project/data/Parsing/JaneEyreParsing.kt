package com.example.mobile_dev_project.data.Parsing;

import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.select.Elements

//used this https://manserpatrice.medium.com/parse-html-with-jsoup-in-kotlin-69ab7fe4cb28
public class JaneEyreParsing {
    val url = "https://www.gutenberg.org/cache/epub/1342/pg1342-images.html#Chapter_I"
    val doc = Jsoup.connect(url).get()
    var chapters: Elements = doc.select(".chapter")
    var body: Elements = doc.select("body")
//    var chapParagraphs: Elements = doc.select(".chapter > p")

    fun populateHtml(chapter: Element?){
        var chapContent: Elements = doc.select("$chapter > *")
        chapContent.forEach { content ->
            body.append(content.html())
        }
    }

    fun seperateChapters(){
        chapters.forEach { chapter ->
            populateHtml(chapter)
        }
    }
}
