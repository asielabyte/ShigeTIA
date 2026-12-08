package com.asielabyte.shigetia

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

class LocalKnowledgeStore(context: Context) {
    private val preferences = context.getSharedPreferences("shigetia_memory", Context.MODE_PRIVATE)

    @Synchronized
    fun add(title: String, source: String): Int {
        val text = source.trim()
        require(text.isNotEmpty()) { "No hay texto para guardar." }
        require(text.length <= MAX_SOURCE_CHARS) { "El texto excede el límite de 200 KB." }

        val entries = readEntries()
        val chunks = splitIntoChunks(text)
        chunks.forEachIndexed { index, chunk ->
            entries.put(JSONObject().apply {
                put("title", title.ifBlank { "Nota local" })
                put("part", index + 1)
                put("text", chunk)
            })
        }
        while (entries.length() > MAX_CHUNKS) entries.remove(0)
        preferences.edit().putString(KEY_ENTRIES, entries.toString()).apply()
        return chunks.size
    }

    @Synchronized
    fun clear() {
        preferences.edit().remove(KEY_ENTRIES).apply()
    }

    @Synchronized
    fun chunkCount(): Int = readEntries().length()

    @Synchronized
    fun contextFor(question: String, maxChars: Int = 1700): String {
        val terms = question.lowercase(Locale.ROOT)
            .split(Regex("[^\\p{L}\\p{N}]+"))
            .filter { it.length > 2 && it !in STOP_WORDS }
            .distinct()
        if (terms.isEmpty()) return ""

        val entries = readEntries()
        val ranked = (0 until entries.length()).mapNotNull { index ->
            val item = entries.optJSONObject(index) ?: return@mapNotNull null
            val title = item.optString("title")
            val body = item.optString("text")
            val haystack = "$title $body".lowercase(Locale.ROOT)
            val score = terms.sumOf { term ->
                Regex(Regex.escape(term)).findAll(haystack).count()
            }
            if (score > 0) Triple(score, title, body) else null
        }.sortedByDescending { it.first }

        if (ranked.isEmpty()) return ""
        val selected = StringBuilder()
        for ((_, title, body) in ranked.take(4)) {
            val block = "[$title]\n$body\n\n"
            if (selected.length + block.length > maxChars) break
            selected.append(block)
        }
        return selected.toString().trim()
    }

    private fun readEntries(): JSONArray = runCatching {
        JSONArray(preferences.getString(KEY_ENTRIES, "[]"))
    }.getOrDefault(JSONArray())

    private fun splitIntoChunks(text: String): List<String> {
        val result = mutableListOf<String>()
        var remaining = text
        while (remaining.isNotBlank()) {
            if (remaining.length <= CHUNK_CHARS) {
                result += remaining.trim()
                break
            }
            var cut = remaining.lastIndexOf('\n', CHUNK_CHARS)
            if (cut < CHUNK_CHARS / 2) cut = remaining.lastIndexOf(' ', CHUNK_CHARS)
            if (cut < CHUNK_CHARS / 2) cut = CHUNK_CHARS
            result += remaining.substring(0, cut).trim()
            remaining = remaining.substring(cut).trimStart()
        }
        return result.filter(String::isNotEmpty)
    }

    private companion object {
        const val KEY_ENTRIES = "entries"
        const val CHUNK_CHARS = 700
        const val MAX_CHUNKS = 240
        const val MAX_SOURCE_CHARS = 200_000
        val STOP_WORDS = setOf(
            "para", "como", "este", "esta", "esto", "desde", "donde", "cuando", "sobre",
            "tiene", "tener", "puede", "puedo", "quiero", "cual", "cuales", "porque",
            "that", "this", "with", "from", "what", "when", "where", "which", "have", "your"
        )
    }
}
