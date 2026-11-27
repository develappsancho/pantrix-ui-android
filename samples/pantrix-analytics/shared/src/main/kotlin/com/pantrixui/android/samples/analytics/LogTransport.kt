package com.pantrixui.android.samples.analytics

import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/**
 * The sample's [Transport], with no product behind it: it hands each batch to [onSent] as the JSON a product's servers
 * would receive, and answers false while [online] says the network is gone, as a request would fail.
 *
 * @param online whether the network is there: read off the UI thread, as each send is made.
 * @param onSent what is told each batch that got there, as JSON.
 */
class LogTransport(
    private val online: () -> Boolean,
    private val onSent: (String) -> Unit
) : Transport {
    override suspend fun send(batch: List<ProductEvent>): Boolean {
        if (!online()) return false
        onSent(jsonOf(batch))
        return true
    }
}

/** [batch] as one JSON object a product's servers take: the events in the order they happened. */
fun jsonOf(batch: List<ProductEvent>): String = buildJsonObject {
    putJsonArray("events") {
        batch.forEach { event ->
            addJsonObject {
                put("name", event.name)
                put("at", event.at.toString())
                putJsonObject("properties") { event.properties.forEach { (key, value) -> put(key, value) } }
            }
        }
    }
}.toString()
