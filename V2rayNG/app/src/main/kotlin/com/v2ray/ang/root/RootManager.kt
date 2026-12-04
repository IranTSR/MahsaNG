package com.v2ray.ang.root

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.v2ray.ang.AppConfig

/**
 * Detects whether the device grants root (`su`) access.
 *
 * Probing spawns `su` and blocks, so UI code uses [refresh] (callback on the main looper) and
 * only the cached answer is read synchronously. MahsaNG's 1.8.x UI is fragment based and has no
 * coroutine scope for these screens, hence the handler/callback shape here (v2rayNG 2.x uses a
 * suspending `refresh()`).
 */
object RootManager {

    @Volatile
    private var cached: Boolean? = null

    /** Last known result without probing. Defaults to false when never probed. */
    fun cachedRoot(): Boolean = cached ?: false

    /**
     * Returns whether root is available, probing once if unknown.
     * Blocks while `su` is spawned; call off the main thread.
     */
    fun isRootAvailable(forceRefresh: Boolean = false): Boolean {
        if (!forceRefresh) cached?.let { return it }
        val result = probe()
        cached = result
        return result
    }

    /** Probes root on a worker thread and delivers the result on the main thread. */
    fun refresh(onResult: ((Boolean) -> Unit)? = null) {
        Thread {
            val result = probe()
            cached = result
            if (onResult != null) {
                Handler(Looper.getMainLooper()).post { onResult(result) }
            }
        }.start()
    }

    private fun probe(): Boolean {
        return try {
            val result = RootProcessRunner.run(listOf("su", "-c", "id -u"), 10000, 1024)
            if (result.code == -1) {
                Log.w(AppConfig.ANG_PACKAGE, "RootManager: su probe timed out")
                return false
            }
            val isRoot = result.code == 0 &&
                result.output.lineSequence().filter { it.isNotBlank() }.lastOrNull()?.trim() == "0"
            Log.i(AppConfig.ANG_PACKAGE, "RootManager: root available = $isRoot")
            isRoot
        } catch (e: Exception) {
            if (e is InterruptedException) Thread.currentThread().interrupt()
            Log.w(AppConfig.ANG_PACKAGE, "RootManager: root probe failed", e)
            false
        }
    }
}
