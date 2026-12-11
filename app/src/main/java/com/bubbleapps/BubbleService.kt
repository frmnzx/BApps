package com.bubbleapps

import android.app.*
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.*
import android.widget.LinearLayout
import android.widget.TextView

class BubbleService : Service() {
    private lateinit var wm: WindowManager
    private var bubble: TextView? = null
    private var panel: LinearLayout? = null
    private val channel = "bubble_launcher"

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(NotificationChannel(channel, "Bubble Launcher", NotificationManager.IMPORTANCE_LOW))
        }
        val notification = if (Build.VERSION.SDK_INT >= 26)
            Notification.Builder(this, channel).setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("BubbleApps aktif").setContentText("Ketuk gelembung untuk membuka peluncur.")
                .setOngoing(true).build()
        else Notification.Builder(this).setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("BubbleApps aktif").setContentText("Peluncur mengambang aktif.").build()
        startForeground(41, notification)
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        showBubble()
    }

    private fun overlayType() = if (Build.VERSION.SDK_INT >= 26)
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE

    private fun showBubble() {
        if (!android.provider.Settings.canDrawOverlays(this)) { stopSelf(); return }
        val v = TextView(this).apply {
            text = "B"; textSize = 20f; gravity = Gravity.CENTER
            setTextColor(0xffffffff.toInt()); setBackgroundColor(0xff315bd6.toInt()); elevation = 8f
        }
        val p = WindowManager.LayoutParams(56, 56, overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT).apply { gravity = Gravity.TOP or Gravity.START; x = 18; y = 240 }
        var downX = 0; var downY = 0; var startX = 0; var startY = 0; var moved = false
        v.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX=e.rawX.toInt(); downY=e.rawY.toInt()
                    startX=p.x; startY=p.y; moved=false; true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx=e.rawX.toInt()-downX; val dy=e.rawY.toInt()-downY
                    if (kotlin.math.abs(dx)>6 || kotlin.math.abs(dy)>6) moved=true
                    p.x=startX+dx; p.y=startY+dy
                    try { wm.updateViewLayout(v,p) } catch (_: Exception) {}
                    true
                }
                MotionEvent.ACTION_UP -> { if (!moved) togglePanel(); true }
                else -> true
            }
        }
        bubble=v
        try { wm.addView(v,p) } catch (_: Exception) { stopSelf() }
    }

    private fun togglePanel() {
        if (panel != null) { removePanel(); return }
        val box=LinearLayout(this).apply {
            orientation=LinearLayout.VERTICAL; setPadding(18,14,18,14)
            setBackgroundColor(0xfff5f6fa.toInt()); elevation=12f
        }
        box.addView(TextView(this).apply {
            text="BubbleApps · Peluncur"; textSize=17f
            setTextColor(0xff172033.toInt()); setPadding(4,4,4,12)
        })
        val apps=packageManager.getInstalledApplications(0)
            .filter { packageManager.getLaunchIntentForPackage(it.packageName)!=null }
            .sortedBy { packageManager.getApplicationLabel(it).toString().lowercase() }
            .take(20)
        for (app in apps) {
            box.addView(TextView(this).apply {
                text="  "+packageManager.getApplicationLabel(app); textSize=15f
                setTextColor(0xff202938.toInt()); setPadding(8,11,8,11)
                setOnClickListener {
                    packageManager.getLaunchIntentForPackage(app.packageName)?.let {
                        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(it)
                    }
                    removePanel()
                }
            })
        }
        box.addView(TextView(this).apply {
            text="Tutup"; gravity=Gravity.END; textSize=14f
            setTextColor(0xff315bd6.toInt()); setPadding(8,12,8,6)
            setOnClickListener { removePanel() }
        })
        val p=WindowManager.LayoutParams(
            (resources.displayMetrics.widthPixels*.82f).toInt(), WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(), WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity=Gravity.CENTER }
        panel=box
        try { wm.addView(box,p) } catch (_: Exception) { panel=null }
    }

    private fun removePanel() {
        try { panel?.let { wm.removeView(it) } } catch (_: Exception) {}
        panel=null
    }
    override fun onDestroy() {
        removePanel()
        try { bubble?.let { wm.removeView(it) } } catch (_: Exception) {}
        bubble=null
        BubbleState.setEnabled(this,false)
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
