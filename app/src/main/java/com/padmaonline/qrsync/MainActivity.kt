package com.padmaonline.qrsync

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/** Tiny config screen: paste the endpoint + token from Admin → QR Sync. */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("cfg", MODE_PRIVATE)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 48, 48, 48) }
        val endpoint = EditText(this).apply { hint = "Endpoint (https://your-domain/api/qr-notify)"; setText(prefs.getString("endpoint", "")) }
        val token = EditText(this).apply { hint = "Secret token"; setText(prefs.getString("token", "")) }
        val save = Button(this).apply { text = "Save" }
        save.setOnClickListener {
            prefs.edit().putString("endpoint", endpoint.text.toString().trim())
                .putString("token", token.text.toString().trim()).apply()
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
        }
        val perm = Button(this).apply { text = "Open Notification Access settings" }
        perm.setOnClickListener { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        layout.addView(TextView(this).apply { text = "1) Admin → QR Sync পেজ থেকে endpoint ও token বসান ও Save করুন।\n2) Notification Access-এ Padma QR Sync চালু করুন।\n3) এই ফোনের battery optimization থেকে অ্যাপটি বাদ দিন।" })
        layout.addView(endpoint); layout.addView(token); layout.addView(save); layout.addView(perm)
        setContentView(layout)
    }
}
