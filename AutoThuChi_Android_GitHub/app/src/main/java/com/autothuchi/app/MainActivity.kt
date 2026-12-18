package com.autothuchi.app

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private var pageLoaded = false

    private val bankReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == BankNotificationListener.ACTION_BANK_NOTIF) {
                flushPendingNotifications()
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.allowFileAccess = true
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    pageLoaded = true
                    flushPendingNotifications()
                }
            }
            loadUrl("file:///android_asset/index.html")
        }
        setContentView(webView)

        if (!isNotificationServiceEnabled()) {
            promptNotificationAccess()
        }
    }

    override fun onResume() {
        super.onResume()
        val filter = IntentFilter(BankNotificationListener.ACTION_BANK_NOTIF)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(bankReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(bankReceiver, filter)
        }
        if (pageLoaded) {
            flushPendingNotifications()
        }
    }

    override fun onPause() {
        super.onPause()
        try {
            unregisterReceiver(bankReceiver)
        } catch (_: Exception) {}
    }

    private fun flushPendingNotifications() {
        val prefs = getSharedPreferences(BankNotificationListener.PREF_QUEUE, Context.MODE_PRIVATE)
        val raw = prefs.getString(BankNotificationListener.KEY_ITEMS, "[]") ?: "[]"
        val arr = try { JSONArray(raw) } catch (_: Exception) { JSONArray() }
        if (arr.length() == 0) return

        // Xóa hàng đợi sau khi đã lấy ra để tránh trùng lặp
        prefs.edit().putString(BankNotificationListener.KEY_ITEMS, "[]").apply()

        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            val bank = JSONObject.quote(item.optString("bank", "AUTO"))
            val text = JSONObject.quote(item.optString("text", ""))
            webView.post {
                webView.evaluateJavascript("window.onNativeBankNotification($bank, $text);", null)
            }
        }
    }

    private fun isNotificationServiceEnabled(): Boolean {
        val cn = ComponentName(this, BankNotificationListener::class.java)
        val flat = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
        return flat != null && flat.contains(cn.flattenToString())
    }

    private fun promptNotificationAccess() {
        AlertDialog.Builder(this)
            .setTitle("Cấp quyền đọc thông báo ngân hàng")
            .setMessage("Để AutoThuChi tự động bắt biến động số dư từ VCB, Techcombank, MB, BIDV, MoMo..., vui lòng bật quyền Truy cập thông báo cho AutoThuChi.")
            .setPositiveButton("Mở Cài đặt") { _, _ ->
                try {
                    startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                } catch (e: Exception) {
                    Toast.makeText(this, "Vui lòng vào Cài đặt > Quyền truy cập thông báo", Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Để sau", null)
            .show()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
