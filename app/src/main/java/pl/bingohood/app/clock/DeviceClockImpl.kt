package pl.bingohood.app.clock

import android.content.Context
import android.os.SystemClock
import android.provider.Settings

class DeviceClockImpl(private val context: Context) : DeviceClockContract {

    override fun elapsedRealtime(): Long {
        return SystemClock.elapsedRealtime()
    }

    override fun bootCount(): Int {
        return Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, -1)
    }
}