package com.drrestore.app.notify

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.drrestore.app.data.ObservedStore

/**
 * Notification listener limited to WhatsApp (and WhatsApp Business).
 * Every other package is ignored before anything is read.
 *
 * It only sees notifications that WhatsApp posts after the user enables
 * Notification access. Earlier messages are never available.
 */
class WhatsAppListener : NotificationListenerService() {

    override fun onCreate() {
        super.onCreate()
        ObservedStore.init(applicationContext)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val notification = sbn ?: return
        if (notification.packageName !in WHATSAPP_PACKAGES) return

        val built = notification.notification ?: return
        // Group summaries repeat the chat list; the per-chat notifications carry the text.
        if ((built.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

        val extras = built.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        if (title.isEmpty() || text.isEmpty()) return
        if (text.startsWith("Checking for new messages")) return

        ObservedStore.init(applicationContext)
        ObservedStore.onPosted(notification.key, title, text, notification.postTime)
    }

    override fun onNotificationRemoved(
        sbn: StatusBarNotification?,
        rankingMap: NotificationListenerService.RankingMap?,
        reason: Int
    ) {
        val notification = sbn ?: return
        if (notification.packageName !in WHATSAPP_PACKAGES) return
        // Only a user dismissal counts as "removed". Reading a chat also removes
        // notifications, and that must not be shown as a deletion.
        if (reason != NotificationListenerService.REASON_CANCEL) return

        ObservedStore.init(applicationContext)
        ObservedStore.onRemoved(notification.key)
    }

    companion object {
        private val WHATSAPP_PACKAGES = setOf("com.whatsapp", "com.whatsapp.w4b")
    }
}
