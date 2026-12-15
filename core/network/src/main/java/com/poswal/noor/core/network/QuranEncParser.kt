package com.poswal.noor.core.network

import com.poswal.noor.core.model.AyahText
import com.poswal.noor.core.model.Translation
import java.io.IOException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

/** Reads only the fields the app needs; extra fields are ignored. Text is passed on unchanged. */
object QuranEncParser {
    fun translations(json: String): List<Translation> = read(json) { root ->
        root.jsonObject.getValue("translations").jsonArray.map { element ->
            val item = element.jsonObject
            Translation(
                key = item.required("key"),
                language = item.required("language_iso_code"),
                title = item.required("title"),
                version = item.required("version"),
                rightToLeft = item.optional("direction") == "rtl"
            )
        }
    }

    fun surah(json: String): List<AyahText> = read(json) { root ->
        root.jsonObject.getValue("result").jsonArray.map { element ->
            val item = element.jsonObject
            AyahText(
                ayah = item.required("aya").toInt(),
                arabic = item.required("arabic_text"),
                translation = item.required("translation"),
                footnotes = item.optional("footnotes")
            )
        }
    }

    /** Keys are surah numbers. */
    fun surahNames(json: String): Map<Int, String> = read(json) { root ->
        root.jsonObject.entries.mapNotNull { (key, value) ->
            val number = key.toIntOrNull()
            val name = (value as? JsonPrimitive)?.content
            if (number == null || name.isNullOrBlank()) null else number to name
        }.toMap()
    }

    private fun JsonObject.optional(name: String): String {
        val value = this[name]
        return if (value is JsonPrimitive && value != JsonNull) value.content else ""
    }

    private fun JsonObject.required(name: String): String {
        val value = this[name]
        if (value !is JsonPrimitive || value == JsonNull) throw IOException("Missing field $name")
        return value.content
    }

    /** Every parse problem becomes an [IOException], so callers handle one failure type. */
    private fun <T> read(json: String, block: (JsonElement) -> T): T = try {
        block(Json.parseToJsonElement(json))
    } catch (error: IllegalArgumentException) {
        throw IOException("Unexpected response", error)
    } catch (error: NoSuchElementException) {
        throw IOException("Unexpected response", error)
    }
}
