package com.drrestore.app.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * WhatsApp notifications observed by WhatsAppListener. Stored app-private only,
 * capped at [MAX_ITEMS]. Nothing is uploaded.
 *
 * "Deleted" = the notification was dismissed (REASON_CANCEL). That is a heuristic:
 * a dismissal is not proof the message was deleted in WhatsApp.
 */
object ObservedStore {

    private const val FILE_NAME = "observed_whatsapp.json"
    private const val MAX_ITEMS = 500
    private const val DAY_MS = 24L * 60L * 60L * 1000L
    private const val DEDUPE_WINDOW_MS = 2_000L

    private class Observed(
        val key: String,
        val thread: String,
        val body: String,
        val time: Long,
        val removed: Boolean
    )

    private val items = mutableListOf<Observed>()
    private var file: File? = null
    private var loaded = false

    /** Bumped on every change so Compose screens recompose. */
    var revision by mutableIntStateOf(0)
        private set

    /** Idempotent. Safe to call from the Activity and from the listener. */
    fun init(context: Context) {
        if (loaded) return
        loaded = true
        val f = File(context.filesDir, FILE_NAME)
        file = f
        if (!f.exists()) return
        try {
            val arr = JSONArray(f.readText())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                items.add(
                    Observed(
                        key = o.getString("key"),
                        thread = o.getString("thread"),
                        body = o.getString("body"),
                        time = o.getLong("time"),
                        removed = o.getBoolean("removed")
                    )
                )
            }
        } catch (ignored: Exception) {
            // Corrupt file: start empty rather than crash. The file is rewritten on next change.
            items.clear()
        }
    }

    fun onPosted(key: String, thread: String, body: String, time: Long) {
        if (items.any { it.key == key }) return
        // WhatsApp sometimes re-posts the same message under a new key.
        if (items.any { it.thread == thread && it.body == body && abs(it.time - time) < DEDUPE_WINDOW_MS }) return
        items.add(Observed(key, thread, body, time, removed = false))
        while (items.size > MAX_ITEMS) items.removeAt(0)
        persist()
        revision++
    }

    fun onRemoved(key: String) {
        val index = items.indexOfFirst { it.key == key }
        if (index < 0) return
        items[index] = Observed(
            key = items[index].key,
            thread = items[index].thread,
            body = items[index].body,
            time = items[index].time,
            removed = true
        )
        persist()
        revision++
    }

    /** Real data when anything was observed, or when the listener is on (empty real state). */
    fun isReal(listenerOn: Boolean): Boolean = items.isNotEmpty() || listenerOn

    /** Threads for the Messages screen: real when available, labeled demo otherwise. */
    fun threadsFor(listenerOn: Boolean): List<MessageThread> {
        @Suppress("UNUSED_VARIABLE")
        val read = revision // subscribe to changes
        return if (isReal(listenerOn)) threads() else DemoData.threads
    }

    fun threadById(id: String): MessageThread? = threads().find { it.id == id }

    fun totalCount(): Int = items.size

    private fun threads(): List<MessageThread> {
        val now = System.currentTimeMillis()
        return items
            .groupBy { it.thread }
            .map { (name, list) ->
                val sorted = list.sortedBy { it.time }
                MessageThread(
                    id = "wa_" + abs(name.hashCode()),
                    sender = name,
                    initials = initials(name),
                    messages = sorted.map { o ->
                        ObservedMessage(
                            id = "wa_${o.time}_${abs(o.key.hashCode())}",
                            sender = name,
                            initials = initials(name),
                            body = o.body,
                            timeLabel = timeOf(o.time),
                            confidence = if (o.removed) Confidence.Partial else Confidence.Intact,
                            source = Source.Notification,
                            removedFromNotifications = o.removed,
                            dayLabel = if (now - o.time < DAY_MS) "TODAY" else "EARLIER"
                        )
                    }
                ) to sorted.last().time
            }
            .sortedByDescending { it.second }
            .map { it.first }
    }

    private fun initials(name: String): String =
        name.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .map { it.first().uppercaseChar() }
            .joinToString("")
            .ifEmpty { "?" }

    private fun timeOf(millis: Long): String =
        SimpleDateFormat("HH:mm", Locale.ENGLISH).format(Date(millis))

    private fun persist() {
        val f = file ?: return
        val arr = JSONArray()
        items.forEach { o ->
            arr.put(
                JSONObject()
                    .put("key", o.key)
                    .put("thread", o.thread)
                    .put("body", o.body)
                    .put("time", o.time)
                    .put("removed", o.removed)
            )
        }
        f.writeText(arr.toString())
    }
}
