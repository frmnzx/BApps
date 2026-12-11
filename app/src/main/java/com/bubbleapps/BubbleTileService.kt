package com.bubbleapps

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.content.Intent
import android.os.Build

class BubbleTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        refreshTile()
    }

    override fun onClick() {
        super.onClick()
        val enabled = BubbleState.isEnabled(this)
        if (!enabled && !android.provider.Settings.canDrawOverlays(this)) {
            val intent = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivityAndCollapse(intent)
            return
        }
        if (enabled) {
            stopService(Intent(this, BubbleService::class.java))
            BubbleState.setEnabled(this, false)
        } else {
            val intent = Intent(this, BubbleService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
            BubbleState.setEnabled(this, true)
        }
        refreshTile()
    }

    private fun refreshTile() {
        qsTile?.apply {
            state = if (BubbleState.isEnabled(this@BubbleTileService)) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            label = "Bubble Launcher"
            updateTile()
        }
    }
}
