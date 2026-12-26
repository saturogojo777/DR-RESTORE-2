package com.drrestore.app.sms

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Xml
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.drrestore.app.data.Confidence
import com.drrestore.app.data.Source
import com.drrestore.app.data.SmsRecord
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlSerializer
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** One message from a user-selected backup file. */
data class ImportedSms(
    val address: String,
    val dateMillis: Long,
    val type: Int,
    val body: String
)

/**
 * Messages from the backup the user chose. This is NOT the SMS inbox: DR-RESTORE
 * does not read the inbox, and it does not write to it either (that needs the
 * default SMS app role, which this build does not request).
 */
object SmsStore {

    var fileName: String? by mutableStateOf(null)
        private set

    var items: List<ImportedSms> by mutableStateOf(emptyList())
        private set

    val hasImport: Boolean
        get() = fileName != null

    private var storeFile: File? = null

    /** Loads the last imported backup so Home and Analysis still show it after a restart. */
    fun init(context: Context) {
        if (storeFile != null) return
        val f = File(context.filesDir, "sms_import.json")
        storeFile = f
        if (!f.exists()) return
        runCatching {
            val obj = JSONObject(f.readText())
            val arr = obj.getJSONArray("items")
            val loaded = (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                ImportedSms(o.getString("address"), o.getLong("dateMillis"), o.getInt("type"), o.getString("body"))
            }
            fileName = obj.getString("fileName")
            items = loaded
        }
    }

    fun setImport(context: Context, name: String, imported: List<ImportedSms>) {
        init(context)
        fileName = name
        items = imported
        val arr = JSONArray()
        imported.forEach { sms ->
            arr.put(
                JSONObject()
                    .put("address", sms.address)
                    .put("dateMillis", sms.dateMillis)
                    .put("type", sms.type)
                    .put("body", sms.body)
            )
        }
        storeFile?.writeText(JSONObject().put("fileName", name).put("items", arr).toString())
    }

    fun records(): List<SmsRecord> = items.mapIndexed { index, sms ->
        SmsRecord(
            id = "sms_$index",
            sender = if (sms.type == 2) "To ${sms.address}" else sms.address,
            dateLabel = formatDate(sms.dateMillis),
            body = sms.body,
            confidence = Confidence.Intact,
            source = Source.Backup
        )
    }
}

/** Reads and writes the SMS Backup & Restore XML layout: <smses><sms .../></smses>. */
object SmsBackup {

    private const val MAX_BYTES = 25L * 1024L * 1024L
    private const val MAX_MESSAGES = 50_000

    class ParseResult(val items: List<ImportedSms>, val skipped: Int)

    fun displayName(context: Context, uri: Uri): String {
        context.contentResolver
            .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) {
                        val name = cursor.getString(index)
                        if (!name.isNullOrBlank()) return name
                    }
                }
            }
        return uri.lastPathSegment ?: "backup.xml"
    }

    /** Throws IOException for unreadable, oversized or non-SMS files. */
    fun parse(context: Context, uri: Uri): ParseResult {
        val stream = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Can't open the selected file")
        val bytes = ByteArrayOutputStream()
        stream.use { input ->
            val buffer = ByteArray(16 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                if (bytes.size() + read > MAX_BYTES) {
                    throw IOException("File is larger than 25 MB")
                }
                bytes.write(buffer, 0, read)
            }
        }

        val parser = Xml.newPullParser()
        parser.setInput(ByteArrayInputStream(bytes.toByteArray()), "UTF-8")

        val items = ArrayList<ImportedSms>()
        var skipped = 0
        var sawRoot = false
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "smses" -> sawRoot = true
                    "sms" -> {
                        val body = parser.getAttributeValue(null, "body")
                        val address = parser.getAttributeValue(null, "address")
                        val date = parser.getAttributeValue(null, "date")?.toLongOrNull()
                        val type = parser.getAttributeValue(null, "type")?.toIntOrNull() ?: 1
                        when {
                            body == null || date == null -> skipped++
                            items.size >= MAX_MESSAGES -> skipped++
                            else -> items.add(
                                ImportedSms(
                                    address = address ?: "unknown",
                                    dateMillis = date,
                                    type = type,
                                    body = body
                                )
                            )
                        }
                    }
                }
            }
            event = parser.next()
        }
        if (!sawRoot) {
            throw IOException("Not an SMS XML backup (no <smses> root)")
        }
        return ParseResult(items, skipped)
    }

    /** Writes the messages you imported. It never reads the SMS inbox. */
    fun export(out: OutputStream, messages: List<ImportedSms>) {
        val serializer: XmlSerializer = Xml.newSerializer()
        serializer.setOutput(out, "UTF-8")
        serializer.startDocument("UTF-8", true)
        serializer.startTag(null, "smses")
        serializer.attribute(null, "count", messages.size.toString())
        serializer.attribute(null, "exported_by", "DR-RESTORE")
        messages.forEach { sms ->
            serializer.startTag(null, "sms")
            serializer.attribute(null, "address", sms.address)
            serializer.attribute(null, "date", sms.dateMillis.toString())
            serializer.attribute(null, "type", sms.type.toString())
            serializer.attribute(null, "readable_date", formatDate(sms.dateMillis))
            serializer.attribute(null, "body", sms.body)
            serializer.endTag(null, "sms")
        }
        serializer.endTag(null, "smses")
        serializer.endDocument()
        serializer.flush()
    }
}

fun formatDate(millis: Long): String =
    SimpleDateFormat("d MMM yyyy, HH:mm", Locale.ENGLISH).format(Date(millis))
