package dev.mstheesha.afk

import java.io.File

/** Process-local CPU and resident RAM usage read from `/proc/self`. */
data class AppStats(
    val cpuPercent: Float,
    val rssMB: Long,
)

object ResourceMonitor {
    private var lastTicks = -1L
    private var lastWallMs = -1L

    fun sample(): AppStats = AppStats(
        cpuPercent = processCpuPercent(),
        rssMB = rssKB() / 1024,
    )

    // utime+stime delta of /proc/self/stat between samples (100 ticks/sec).
    private fun processCpuPercent(): Float {
        val ticks = try {
            val afterComm = File("/proc/self/stat").readText().substringAfterLast(')')
            val f = afterComm.trim().split(Regex("\\s+"))
            (f.getOrNull(11)?.toLongOrNull() ?: 0L) + (f.getOrNull(12)?.toLongOrNull() ?: 0L)
        } catch (_: Exception) {
            return 0f
        }
        val now = System.currentTimeMillis()
        val pT = lastTicks
        val pW = lastWallMs
        lastTicks = ticks
        lastWallMs = now
        if (pT < 0 || now <= pW) return 0f
        return ((ticks - pT).toFloat() / 100f) / ((now - pW) / 1000f) * 100f
    }

    // VmRSS = real RAM this process occupies right now.
    private fun rssKB(): Long = try {
        File("/proc/self/status").readLines()
            .firstOrNull { it.startsWith("VmRSS:") }
            ?.split(Regex("\\s+"))
            ?.getOrNull(1)
            ?.toLongOrNull()
            ?: 0L
    } catch (_: Exception) {
        0L
    }
}