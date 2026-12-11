package com.bubbleapps

import android.app.Activity
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import android.view.ViewGroup

class MainActivity : Activity() {
    private fun dp(n:Int)=(n*resources.displayMetrics.density).toInt()
    private lateinit var page: LinearLayout
    override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); render() }
    override fun onResume() { super.onResume(); if (::page.isInitialized) updateStatus() }

    private fun render() {
        page=LinearLayout(this).apply {
            orientation=LinearLayout.VERTICAL; setPadding(dp(20),dp(24),dp(20),dp(20))
            setBackgroundColor(0xfff4f6fb.toInt())
        }
        page.addView(label("BubbleApps",28f,true))
        page.addView(label("Peluncur aplikasi mengambang yang ringan.",14f))
        page.addView(label(status(),14f).apply { tag="status" })
        button("Tambahkan Bubble Launcher ke panel notifikasi") { addTile() }
        button("Izin tampil di atas aplikasi lain") {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName")))
        }
        button("Aktifkan akses notifikasi") {
            startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
        }
        page.addView(label("WIRELESS ADB",12f,true).apply { setPadding(0,dp(20),0,dp(4)) })
        page.addView(label("1. Aktifkan Opsi Developer dari Tentang ponsel dengan mengetuk Nomor bentukan 7 kali.\\n2. Buka Opsi Developer > Wireless debugging.\\n3. Pilih Pair device with pairing code.\\n4. Lakukan pairing dari komputer/alat ADB tepercaya. Kode pairing hanya sementara; jangan bagikan.",13f))
        val address=EditText(this).apply {
            hint="Alamat IP:port (contoh 192.168.1.8:37123)"; singleLine=true
            setText(BubbleState.savedAddress(this@MainActivity))
        }
        page.addView(address,LinearLayout.LayoutParams(-1,dp(52)))
        button("Simpan alamat IP:port") {
            val value=address.text.toString().trim()
            if (!validAddress(value)) toast("Format IP:port tidak valid.")
            else { BubbleState.saveAddress(this,value); toast("Alamat perangkat disimpan.") }
        }
        button("Buka Opsi Developer") { startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)) }
        page.addView(label("CATATAN",12f,true).apply { setPadding(0,dp(18),0,dp(4)) })
        page.addView(label("Tile perlu ditambahkan satu kali ke Quick Settings. Gelembung memerlukan izin overlay. Notification Listener pada versi ini belum menampilkan atau menyimpan isi notifikasi.",12f))
        setContentView(ScrollView(this).apply { addView(page) })
    }
    private fun label(s:String,size:Float,bold:Boolean=false)=TextView(this).apply {
        text=s; textSize=size; setTextColor(0xff1b2433.toInt())
        if(bold) setTypeface(null,android.graphics.Typeface.BOLD)
        setPadding(0,dp(7),0,dp(7))
    }
    private fun button(s:String,action:()->Unit) {
        page.addView(Button(this).apply { text=s; setOnClickListener { action() } },
            LinearLayout.LayoutParams(-1,dp(50)).apply { topMargin=dp(5) })
    }
    private fun status() =
        (if(Settings.canDrawOverlays(this)) "Izin overlay: aktif" else "Izin overlay: belum aktif")+
        "\\n"+(if(BubbleState.enabled(this)) "Bubble Launcher: aktif" else "Bubble Launcher: nonaktif")
    private fun updateStatus() { page.findViewWithTag<TextView>("status")?.text=status() }
    private fun validAddress(s:String):Boolean {
        val p=s.split(":"); if(p.size!=2) return false
        val port=p[1].toIntOrNull() ?: return false
        if(port !in 1..65535) return false
        val host=p[0]
        return host.matches(Regex("[0-9]{1,3}(\\\\.[0-9]{1,3}){3}")) ||
            host.matches(Regex("[0-9a-fA-F:]+"))
    }
    private fun addTile() {
        if(Build.VERSION.SDK_INT>=33) {
            getSystemService(StatusBarManager::class.java).requestAddTileService(
                ComponentName(this,BubbleTileService::class.java),"Bubble Launcher",
                android.graphics.drawable.Icon.createWithResource(this,android.R.drawable.ic_menu_view),
                mainExecutor
            ) { result ->
                toast(when(result) {
                    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED -> "Tile ditambahkan."
                    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> "Tile sudah ada."
                    else -> "Tambahkan lewat Edit tombol Quick Settings."
                })
            }
        } else toast("Tarik panel notifikasi dua kali > Edit tombol > tambahkan Bubble Launcher.")
    }
    private fun toast(s:String)=Toast.makeText(this,s,Toast.LENGTH_LONG).show()
}
