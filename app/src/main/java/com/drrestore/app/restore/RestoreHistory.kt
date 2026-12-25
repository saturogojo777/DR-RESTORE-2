package com.drrestore.app.restore

import android.content.Context
import com.drrestore.app.data.Confidence
import com.drrestore.app.data.RestoredEntry
import com.drrestore.app.data.Source
import com.drrestore.app.data.DemoData
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Every restore attempt (ok or failed), kept app-private as JSON, newest first,
 * capped at [MAX]. Also written as a CSV manifest next to the restored files.
 */
object RestoreHistory {

    private const val FILE_NAME = "restore_history.json"
    private const val MAX = 500

    data class Record(
        val id: String,
        val name: String,
        val restoredName: String,
        val sizeBytes: Long,
        val source: String,
        val confidence: String,
        val sha256: String?,
        val destination: String,
        val originalPath: String,
        val whenMillis: Long,
        val ok: Boolean,
        val detail: String,
        val verified: Boolean = false
    )

    private var file: File? = null
    private val lock = Any()

    fun init(context: Context) {
        if (file == null) file = File(context.filesDir, FILE_NAME)
    }

    fun append(records: List<Record>) {
        if (records.isEmpty()) return
        synchronized(lock) {
            val all = ArrayList<Record>(records.asReversed())
            all.addAll(load())
            val trimmed = all.take(MAX)
            save(trimmed)
        }
    }

    fun load(): List<Record> {
        val f = file ?: return emptyList()
        if (!f.exists()) return emptyList()
        return try {
            val arr = JSONArray(f.readText())
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Record(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    restoredName = o.getString("restoredName"),
                    sizeBytes = o.getLong("sizeBytes"),
                    source = o.getString("source"),
                    confidence = o.getString("confidence"),
                    sha256 = o.optString("sha256", "").ifEmpty { null },
                    destination = o.getString("destination"),
                    originalPath = o.getString("originalPath"),
                    whenMillis = o.getLong("whenMillis"),
                    ok = o.getBoolean("ok"),
                    detail = o.getString("detail"),
                    verified = o.optBoolean("verified", false)
                )
            }
        } catch (ignored: Exception) {
            // Corrupt history must not crash Settings. It is replaced on the next write.
            emptyList()
        }
    }

    private fun save(records: List<Record>) {
        val f = file ?: return
        val arr = JSONArray()
        records.forEach { r ->
            arr.put(
                JSONObject()
                    .put("id", r.id)
                    .put("name", r.name)
                    .put("restoredName", r.restoredName)
                    .put("sizeBytes", r.sizeBytes)
                    .put("source", r.source)
                    .put("confidence", r.confidence)
                    .put("sha256", r.sha256 ?: "")
                    .put("destination", r.destination)
                    .put("originalPath", r.originalPath)
                    .put("whenMillis", r.whenMillis)
                    .put("ok", r.ok)
                    .put("detail", r.detail)
                    .put("verified", r.verified)
            )
        }
        f.writeText(arr.toString())
    }
}

/** Real history row for the Settings screen. Demo rows are used only when there is none. */
fun RestoreHistory.Record.toEntry(): RestoredEntry = RestoredEntry(
    id = id,
    name = if (ok) restoredName else "$name (failed)",
    sizeLabel = DemoData.formatSize(sizeBytes),
    destination = destination,
    whenLabel = SimpleDateFormat("d MMM, HH:mm", Locale.ENGLISH).format(Date(whenMillis)),
    confidence = Confidence.values().firstOrNull { it.label == confidence } ?: Confidence.Partial,
    source = Source.values().firstOrNull { it.label == source } ?: Source.Trash,
    hashLabel = sha256?.let { "sha256 " + it.take(12) + "…" }
)
