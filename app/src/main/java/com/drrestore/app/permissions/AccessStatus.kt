package com.drrestore.app.permissions

import com.drrestore.app.BuildConfig
import android.Manifest
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.ContextCompat

/**
 * What DR-RESTORE can actually read right now.
 *  FULL  = All files access (Android 11+) or legacy read (Android 10-)
 *  MEDIA = photos and videos only (Android 13+ granular media permissions)
 *  NONE  = nothing granted; the user can still pick items or folders
 */
enum class AccessLevel { FULL, MEDIA, NONE }

/** Point-in-time snapshot. Re-read on every ON_RESUME; never cached across launches. */
data class AccessSnapshot(
    val allFiles: Boolean,
    val mediaRead: Boolean,
    val notificationListener: Boolean
) {
    val level: AccessLevel
        get() = when {
            allFiles -> AccessLevel.FULL
            mediaRead -> AccessLevel.MEDIA
            else -> AccessLevel.NONE
        }
}

object AccessStatus {

    /** False in the Play edition: All-files access is not requested there (see build.gradle.kts). */
    val allFilesSupported: Boolean get() = !BuildConfig.PLAY_STORE

    fun read(context: Context): AccessSnapshot = AccessSnapshot(
        allFiles = hasAllFiles(context),
        mediaRead = hasMediaRead(context),
        notificationListener = hasNotificationListener(context)
    )

    /** Android 11+: real "All files access" flag. Below 11: legacy READ_EXTERNAL_STORAGE. */
    fun hasAllFiles(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            isGranted(context, Manifest.permission.READ_EXTERNAL_STORAGE)
        }

    fun hasMediaRead(context: Context): Boolean =
        mediaPermissions().all { isGranted(context, it) }

    /** Runtime permissions to request for the media (photos/videos) path. */
    fun mediaPermissions(): Array<String> =
        if (Build.VERSION.SDK_INT >= 33) {
            arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        } else {
            // Android 10 and below: read + write (restores are saved to Download).
            arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        }

    /**
     * True only when this app's own NotificationListenerService is enabled in
     * system Settings. The listener itself ships in Phase 4; until then this is
     * always false, which the UI reports honestly.
     */
    fun hasNotificationListener(context: Context): Boolean {
        // Settings.Secure.ENABLED_NOTIFICATION_LISTENERS is a hidden API constant,
        // so the public key name is used directly.
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ).orEmpty()
        return enabled
            .split(":")
            .mapNotNull { ComponentName.unflattenFromString(it) }
            .any { it.packageName == context.packageName }
    }

    /** Settings page for "All files access" of this app (Android 11+). */
    fun allFilesIntent(context: Context): Intent =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Intent("android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION").apply {
                data = Uri.parse("package:${context.packageName}")
            }
        } else {
            appDetailsIntent(context)
        }

    fun appDetailsIntent(context: Context): Intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }

    fun notificationListenerIntent(): Intent =
        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)

    /**
     * Starts a Settings screen. Falls back to this app's details page when the
     * special page is missing on the device. Returns false if nothing opened.
     */
    fun open(context: Context, intent: Intent): Boolean {
        return try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (ignored: ActivityNotFoundException) {
            try {
                context.startActivity(
                    appDetailsIntent(context).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
                true
            } catch (ignored: ActivityNotFoundException) {
                false
            }
        }
    }

    private fun isGranted(context: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) ==
            PackageManager.PERMISSION_GRANTED
}
