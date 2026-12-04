package com.v2ray.ang.root

import android.content.Context
import java.util.concurrent.Executors

/**
 * Shares the proxy with tethered / hotspot clients while the device itself runs in another mode.
 *
 * Ported from v2rayNG 2.3.10 `com.v2ray.ang.root.RootLanSharing`. The upstream version serialises
 * setup against teardown with a coroutine `Job` + `runBlocking { cancelAndJoin() }`; this code base
 * (Android fragment UI, no service scope) uses a single-thread executor instead, which gives the
 * same guarantee — the teardown task cannot run before the setup task finished — without blocking
 * the main thread in `onDestroy`.
 *
 * Ordering matters: tearing down while setup is in flight would remove rules that the setup
 * installs a moment later, leaving an orphan tun + policy routes pointing at a dead core.
 */
object RootLanSharing {

    private val executor = Executors.newSingleThreadExecutor()

    @Volatile
    private var lanSharingStarted = false

    /**
     * Optional root feature: share the proxy with tethered LAN/USB clients while the device
     * itself stays on the VpnService. Runs a dedicated hev-socks5-tunnel off the main thread so
     * the su calls don't block service startup. The cheap, usually-false preference is checked
     * first so the common path short-circuits before touching root state.
     */
    fun startClientSharing(context: Context) {
        if (!RootSettings.lanSharingEnabled() || !RootManager.cachedRoot()) return
        if (lanSharingStarted) return

        lanSharingStarted = true
        val app = context.applicationContext
        executor.execute {
            if (!RootProxyManager.startClientSharing(app)) {
                lanSharingStarted = false
            }
        }
    }

    /**
     * Remove LAN/tethering sharing rules + helper before stopping the core. Queued on the same
     * single thread, so it always runs after an in-flight setup (see class doc).
     */
    fun stopClientSharing(context: Context) {
        if (!lanSharingStarted) return
        lanSharingStarted = false
        val app = context.applicationContext
        executor.execute { RootProxyManager.stop(app) }
    }
}
