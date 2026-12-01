package com.example.domain.mastery

interface EpochClock {
    fun nowMillis(): Long
    fun todayEpochDay(): Long
}

class SystemEpochClock : EpochClock {
    override fun nowMillis(): Long = System.currentTimeMillis()

    override fun todayEpochDay(): Long {
        val cal = java.util.Calendar.getInstance()
        cal.timeInMillis = nowMillis()
        val offsetMillis = cal.timeZone.getOffset(cal.timeInMillis)
        return (cal.timeInMillis + offsetMillis) / 86_400_000L
    }
}

class FakeEpochClock(
    var nowMillis: Long,
    var epochDay: Long
) : EpochClock {
    override fun nowMillis(): Long = nowMillis
    override fun todayEpochDay(): Long = epochDay

    fun advanceDays(days: Int) {
        nowMillis += days * 24L * 60L * 60L * 1000L
        epochDay += days.toLong()
    }
}
