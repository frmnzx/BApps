package com.bubbleapps

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

class BubbleNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        // Hook untuk fitur kartu notifikasi akan ditambahkan setelah desain perilaku notifikasi ditetapkan.
        // Tidak membaca atau menyimpan isi notifikasi pada versi kerangka ini.
        Log.d("BubbleApps", "Notification event received")
    }
}
