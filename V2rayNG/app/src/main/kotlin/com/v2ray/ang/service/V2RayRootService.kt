package com.v2ray.ang.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.annotation.RequiresApi
import com.v2ray.ang.AppConfig
import com.v2ray.ang.root.RootProxyManager
import com.v2ray.ang.util.MyContextWrapper
import com.v2ray.ang.util.Utils
import java.lang.ref.SoftReference
import java.util.concurrent.TimeUnit
import java.util.concurrent.Executors

/**
 * Foreground service for the root (system-wide) run mode. Unlike [V2RayVpnService] it does not
 * use Android's VpnService — traffic is steered by the iptables / ip-rule set that
 * [RootProxyManager] installs, and the core runs in-process and serves the tun over its SOCKS
 * inbound on loopback.
 *
 * Ported from v2rayNG 2.3.10 `CoreRootService` onto this 1.8.x service layout (MahsaNG has no
 * `CoreServiceManager`/`NotificationManager` helpers; the core lifecycle lives in
 * [V2RayServiceManager]).
 *
 * Order is deliberate: the core starts first so its SOCKS listener is up (and the foreground
 * notification is posted promptly), then the routing is installed off the main thread. On stop the
 * rules are removed *before* the core exits, otherwise traffic keeps being redirected to a dead
 * listener and the device goes offline until the next rule flush.
 */
class V2RayRootService : Service(), ServiceControl {

    private val setupExecutor by lazy { Executors.newSingleThreadExecutor() }

    @Volatile
    private var rulesInstalled = false

    override fun onCreate() {
        super.onCreate()
        V2RayServiceManager.serviceControl = SoftReference(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        V2RayServiceManager.startV2rayPoint()

        if (!rulesInstalled) {
            val app = applicationContext
            setupExecutor.execute {
                if (RootProxyManager.start(app)) {
                    rulesInstalled = true
                } else {
                    // Failed to take over routing: drop the stale rules (if any) and stop, so the
                    // device is not left with a half-installed redirect.
                    rulesInstalled = false
                    RootProxyManager.stop(app)
                    stopService()
                }
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        // Traffic-leak prevention ordering: the routing rules must be gone before the core
        // stops, otherwise packets keep being redirected to a dead listener and the device
        // loses connectivity. The flush is queued on the setup thread (so it cannot run ahead of
        // an in-flight install and leave rules behind), and we wait for it with a bounded timeout
        // instead of blocking indefinitely in onDestroy — the root script itself is capped at 25s.
        val app = applicationContext
        rulesInstalled = false
        try {
            setupExecutor.submit<Any?> { RootProxyManager.stop(app) }.get(20, TimeUnit.SECONDS)
        } catch (e: Exception) {
            Log.w(AppConfig.ANG_PACKAGE, "root teardown did not complete in time: ${e.javaClass.simpleName}")
        } finally {
            setupExecutor.shutdownNow()
        }
        V2RayServiceManager.stopV2rayPoint()
    }

    override fun getService(): Service = this

    override fun startService() {
        // do nothing
    }

    override fun stopService() {
        stopSelf()
    }

    /**
     * No VpnService exists in this mode, so there is no protect() to call. The core's own
     * uid is excluded from the mangle chain, which is what keeps its outbound direct.
     */
    override fun vpnProtect(socket: Int): Boolean = true

    override fun onBind(intent: Intent?): IBinder? = null

    @RequiresApi(Build.VERSION_CODES.N)
    override fun attachBaseContext(newBase: Context?) {
        val context = newBase?.let {
            MyContextWrapper.wrap(newBase, Utils.getLocale(newBase))
        }
        super.attachBaseContext(context)
    }
}
