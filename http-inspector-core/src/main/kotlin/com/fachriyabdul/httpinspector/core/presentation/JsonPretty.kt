package com.fachriyabdul.httpinspector.core.presentation

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

public object JsonPretty {
    private val json = Json {
        prettyPrint = true
        prettyPrintIndent = "    "
    }

    public fun pretty(body: String): String = try {
        val trimmed = body.trimStart()
        if (body.isBlank() || !(trimmed.startsWith("{") || trimmed.startsWith("["))) {
            body
        } else {
            json.encodeToString(JsonElement.serializer(), json.parseToJsonElement(body))
        }
    } catch (_: Throwable) {
        body
    }

    public fun looksLikeJson(contentType: String?): Boolean =
        contentType?.lowercase()?.contains("json") == true
}
