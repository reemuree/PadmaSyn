package com.padmaonline.qrsync

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

/**
 * Forwards payment-app notifications (TallyKhata etc.) to the Padma Pay
 * server, which parses amount + sender mask and auto-confirms claims.
 * The server ignores anything it cannot parse, so we forward everything
 * that looks money-related.
 */
class NotifListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val extras = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString() ?: ""
        val text = extras.getCharSequence("android.text")?.toString()
            ?: extras.getCharSequence("android.bigText")?.toString() ?: ""
        if (title.isBlank() && text.isBlank()) return
        val hay = title + text
        if (!hay.contains("টাকা") && !hay.contains("QR")) return

        val prefs = getSharedPreferences("cfg", MODE_PRIVATE)
        val endpoint = prefs.getString("endpoint", "") ?: ""
        val token = prefs.getString("token", "") ?: ""
        if (endpoint.isBlank() || token.isBlank()) return

        thread {
            try {
                val body = JSONObject()
                    .put("title", title).put("text", text)
                    .put("package", sbn.packageName).toString()
                val conn = URL(endpoint).openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.setRequestProperty("X-Sync-Token", token)
                conn.doOutput = true
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                conn.responseCode // fire and forget
                conn.disconnect()
            } catch (e: Exception) { /* server down / no net — next notification still tries */ }
        }
    }
}
