package pl.bingohood.app.clock

interface DeviceClockContract {

    fun elapsedRealtime() : Long
    fun bootCount() : Int
}