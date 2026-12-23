package com.example.service

import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.example.MainActivity
import com.example.data.calc.PanchangCalculator
import com.example.data.calc.VedicExtrasCalculator
import com.example.data.model.CityLocation
import java.time.LocalDate

/**
 * Android Quick Settings pull-down tile showing live Choghadiya / Shubh status
 * and launching Surya Panchang on tap. Zero extra runtime permissions required.
 */
class PanchangQuickTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        refreshTile()
    }

    override fun onClick() {
        super.onClick()
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startActivityAndCollapse(
                android.app.PendingIntent.getActivity(
                    this, 10, intent,
                    android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
                )
            )
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }

    private fun refreshTile() {
        val tile = qsTile ?: return
        val p = PanchangCalculator.calculate(LocalDate.now(), CityLocation.DEFAULT)
        val active = VedicExtrasCalculator.findActiveChoghadiya(p.dayChoghadiya + p.nightChoghadiya)
        tile.label = active?.title ?: p.tithiName
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = active?.let {
                "${if (it.favorable) "Shubh" else "Caution"} • ${it.remainingMinutes}m"
            } ?: p.nakshatraName
        }
        tile.state = if (active?.favorable != false) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }
}
