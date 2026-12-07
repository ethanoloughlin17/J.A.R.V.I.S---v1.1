package com.jarvis.assistant

import org.jsoup.Jsoup
import java.net.URLEncoder

/** Keyless DuckDuckGo HTML search. Results are fetched only when the user asks. */
object FreeWebSearch {
    suspend fun search(query: String): String = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        require(query.isNotBlank()) { "Please provide a search query." }
        val encoded = URLEncoder.encode(query, "UTF-8")
        val doc = Jsoup.connect("https://html.duckduckgo.com/html/?q=$encoded")
            .userAgent("Mozilla/5.0 (Android 15; Mobile) AppleWebKit/537.36 Chrome/120 Safari/537.36")
            .timeout(12000).get()
        val results = doc.select(".result").take(6).mapNotNull { item ->
            val link = item.selectFirst("a.result__a") ?: return@mapNotNull null
            val title = link.text().trim()
            val url = link.absUrl("href").ifBlank { link.attr("href") }
            val snippet = item.selectFirst(".result__snippet")?.text()?.trim().orEmpty()
            if (title.isBlank() || url.isBlank()) null else "• $title\n  $snippet\n  $url"
        }
        if (results.isEmpty()) "No readable results were returned. The search provider may have changed its page or blocked this request." else
            "Web results for: $query\n" + results.joinToString("\n\n")
    }
}
