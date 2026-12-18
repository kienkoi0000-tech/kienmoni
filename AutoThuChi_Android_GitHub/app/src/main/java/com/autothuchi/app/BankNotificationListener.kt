package com.autothuchi.app

import android.content.Context
import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.json.JSONArray
import org.json.JSONObject

class BankNotificationListener : NotificationListenerService() {

    companion object {
        const val ACTION_BANK_NOTIF = "com.autothuchi.app.ACTION_BANK_NOTIF"
        const val EXTRA_BANK = "extra_bank"
        const val EXTRA_TEXT = "extra_text"
        const val PREF_QUEUE = "autothuchi_notif_queue"
        const val KEY_ITEMS = "pending_items"

        private val BANK_PACKAGES = mapOf(
            "com.VCB" to "Vietcombank",
            "vn.com.techcombank.bb.app" to "Techcombank",
            "com.mbmobile" to "MB Bank",
            "com.vnpay.bidv" to "BIDV",
            "com.vietinbank.ipay" to "VietinBank",
            "mobile.acb.com.vn" to "ACB",
            "com.vpbank.neobank" to "VPBank",
            "com.tpb.mb.gprsandroid" to "TPBank",
            "com.mservice.momotransfer" to "MoMo"
        )
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val bankName = BANK_PACKAGES[sbn.packageName] ?: return
        val extras = sbn.notification.extras ?: return
        val title = extras.getString("android.title") ?: ""
        val bigText = extras.getCharSequence("android.bigText")?.toString()
        val text = bigText ?: extras.getCharSequence("android.text")?.toString() ?: return

        val combined = if (title.isNotBlank() && !text.contains(title, ignoreCase = true)) {
            "$title: $text"
        } else {
            text
        }

        // Chỉ bắt thông báo có chứa số tiền biến động VND / đ
        val hasMoney = Regex("""([+-]?\s*\d{1,3}(?:[.,]\d{3})+\s*(?:VND|VNĐ|đ))""", RegexOption.IGNORE_CASE)
            .containsMatchIn(combined)
        if (!hasMoney) return

        // Lưu vào hàng đợi đề phòng app đang đóng
        enqueueNotification(applicationContext, bankName, combined)

        // Gửi broadcast ngay nếu MainActivity đang mở
        val intent = Intent(ACTION_BANK_NOTIF).apply {
            setPackage(packageName)
            putExtra(EXTRA_BANK, bankName)
            putExtra(EXTRA_TEXT, combined)
        }
        sendBroadcast(intent)
    }

    private fun enqueueNotification(context: Context, bank: String, rawText: String) {
        val prefs = context.getSharedPreferences(PREF_QUEUE, Context.MODE_PRIVATE)
        val arr = try {
            JSONArray(prefs.getString(KEY_ITEMS, "[]"))
        } catch (e: Exception) {
            JSONArray()
        }
        val obj = JSONObject().apply {
            put("bank", bank)
            put("text", rawText)
        }
        arr.put(obj)
        prefs.edit().putString(KEY_ITEMS, arr.toString()).apply()
    }
}
