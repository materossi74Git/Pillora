package com.example.notification

import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.media.RingtoneManager
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

data class CustomSoundEntry(
    val toneId: String,
    val label: String,
    val uriString: String,
    val isFromStorage: Boolean
)

data class SystemRingtoneItem(
    val title: String,
    val uri: Uri,
    val categoryLabel: String
)

object CustomSoundManager {

    private const val PREFS_NAME = "pillora_custom_sounds_prefs"
    private const val KEY_SAVED_SOUNDS = "saved_custom_sounds_json"
    private const val CUSTOM_PREFIX = "URI|"

    fun isCustomTone(soundTone: String): Boolean = soundTone.startsWith(CUSTOM_PREFIX)

    fun encodeCustomTone(uri: Uri, label: String): String {
        val cleanLabel = label.trim().ifBlank { "Suono personalizzato" }
        return "$CUSTOM_PREFIX${Uri.encode(uri.toString())}|${Uri.encode(cleanLabel)}"
    }

    fun parseCustomTone(soundTone: String): Pair<Uri, String>? {
        if (!soundTone.startsWith(CUSTOM_PREFIX)) return null
        val parts = soundTone.split("|", limit = 3)
        if (parts.size < 2) return null
        val uriStr = Uri.decode(parts[1])
        if (uriStr.isBlank()) return null
        val label = if (parts.size >= 3) Uri.decode(parts[2]).ifBlank { "Suono personalizzato" } else "Suono personalizzato"
        return try {
            Uri.parse(uriStr) to label
        } catch (_: Exception) {
            null
        }
    }

    fun getDisplayLabel(soundTone: String): String {
        return when (soundTone) {
            NotificationHelper.SOUND_PILL_SHAKE -> "Pastiglie scosse"
            NotificationHelper.SOUND_DEFAULT -> "Campanello standard"
            NotificationHelper.SOUND_ALARM -> "Sveglia medica"
            NotificationHelper.SOUND_RINGTONE -> "Suoneria continua"
            else -> parseCustomTone(soundTone)?.second ?: "Suono personalizzato"
        }
    }

    /**
     * Copies an audio file picked via SAF (OpenDocument) into app-internal storage
     * and returns a FileProvider content:// URI so SystemUI/NotificationManager can play it reliably.
     */
    fun importAudioFileFromStorage(context: Context, sourceUri: Uri): CustomSoundEntry? {
        return try {
            try {
                context.contentResolver.takePersistableUriPermission(
                    sourceUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Not all document providers support persistable permissions; copying locally handles it.
            }

            val rawName = queryDisplayName(context, sourceUri) ?: "Suono personalizzato"
            val cleanLabel = rawName.substringBeforeLast(".").ifBlank { rawName }

            val mimeType = context.contentResolver.getType(sourceUri)
            val extFromMime = mimeType?.let { MimeTypeMap.getSingleton().getExtensionFromMimeType(it) }
            val extFromName = rawName.substringAfterLast(".", "").takeIf { it.length in 2..5 }
            val ext = (extFromName ?: extFromMime ?: "mp3").lowercase()

            val dir = File(context.filesDir, "custom_sounds")
            if (!dir.exists()) dir.mkdirs()

            val destFile = File(dir, "tone_${System.currentTimeMillis()}.$ext")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            if (destFile.length() <= 0L) {
                destFile.delete()
                return null
            }

            val providerUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                destFile
            )
            grantReadPermissionToSystemUi(context, providerUri)

            val toneId = encodeCustomTone(providerUri, cleanLabel)
            val entry = CustomSoundEntry(
                toneId = toneId,
                label = cleanLabel,
                uriString = providerUri.toString(),
                isFromStorage = true
            )
            saveCustomSoundEntry(context, entry)
            entry
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Registers a system notification/ringtone URI chosen via RingtoneManager picker.
     */
    fun registerSystemRingtone(context: Context, uri: Uri): CustomSoundEntry {
        val title = try {
            RingtoneManager.getRingtone(context, uri)?.getTitle(context)
        } catch (_: Exception) {
            null
        }?.takeIf { it.isNotBlank() } ?: "Notifica telefono"

        val toneId = encodeCustomTone(uri, title)
        val entry = CustomSoundEntry(
            toneId = toneId,
            label = title,
            uriString = uri.toString(),
            isFromStorage = false
        )
        saveCustomSoundEntry(context, entry)
        return entry
    }

    fun grantReadPermissionToSystemUi(context: Context, uri: Uri) {
        if (uri.scheme == "content" && uri.authority == "${context.packageName}.fileprovider") {
            val packages = listOf("com.android.systemui", "android")
            packages.forEach { pkg ->
                try {
                    context.grantUriPermission(pkg, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) {
                }
            }
        }
    }

    fun getSavedCustomSounds(context: Context): List<CustomSoundEntry> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SAVED_SOUNDS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<CustomSoundEntry>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val toneId = obj.optString("toneId", "")
                val label = obj.optString("label", "")
                val uriString = obj.optString("uriString", "")
                val isFromStorage = obj.optBoolean("isFromStorage", false)
                if (toneId.isNotBlank() && uriString.isNotBlank()) {
                    list.add(CustomSoundEntry(toneId, label, uriString, isFromStorage))
                }
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveCustomSoundEntry(context: Context, entry: CustomSoundEntry) {
        val current = getSavedCustomSounds(context).toMutableList()
        current.removeAll { it.uriString == entry.uriString || it.toneId == entry.toneId }
        current.add(0, entry)
        persistList(context, current.take(15))
    }

    fun deleteCustomSoundEntry(context: Context, toneId: String) {
        val current = getSavedCustomSounds(context).filterNot { it.toneId == toneId }
        persistList(context, current)
    }

    private fun persistList(context: Context, list: List<CustomSoundEntry>) {
        val arr = JSONArray()
        list.forEach { item ->
            val obj = JSONObject().apply {
                put("toneId", item.toneId)
                put("label", item.label)
                put("uriString", item.uriString)
                put("isFromStorage", item.isFromStorage)
            }
            arr.put(obj)
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SAVED_SOUNDS, arr.toString())
            .apply()
    }

    /**
     * Queries device notification & alarm tones via RingtoneManager (zero permissions required)
     * as an in-app fallback / browser.
     */
    fun queryDeviceNotificationSounds(context: Context): List<SystemRingtoneItem> {
        val items = mutableListOf<SystemRingtoneItem>()
        val seenUris = mutableSetOf<String>()

        fun collectType(type: Int, categoryLabel: String) {
            try {
                val rm = RingtoneManager(context).apply { setType(type) }
                val cursor: Cursor = rm.cursor
                var index = 0
                while (cursor.moveToNext() && index < 40) {
                    val title = cursor.getString(RingtoneManager.TITLE_COLUMN_INDEX) ?: "Suono $index"
                    val uri = rm.getRingtoneUri(index)
                    if (uri != null && seenUris.add(uri.toString())) {
                        items.add(SystemRingtoneItem(title = title, uri = uri, categoryLabel = categoryLabel))
                    }
                    index++
                }
            } catch (_: Exception) {
            }
        }

        collectType(RingtoneManager.TYPE_NOTIFICATION, "Notifica")
        collectType(RingtoneManager.TYPE_ALARM, "Sveglia")
        return items
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val col = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (col >= 0) cursor.getString(col) else null
                    } else null
                }
        } catch (_: Exception) {
            null
        }
    }
}
