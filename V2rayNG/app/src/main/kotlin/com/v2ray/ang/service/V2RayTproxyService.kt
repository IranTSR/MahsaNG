package com.v2ray.ang.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import com.v2ray.ang.AppConfig
import com.v2ray.ang.util.MyContextWrapper
import com.v2ray.ang.util.Utils
import kotlinx.coroutines.runBlocking
import java.lang.ref.SoftReference

/**
 * TPROXY (root) service mode: the core runs as in proxy-only mode (no VpnService/TUN),
 * and [RootTproxy] captures all of the phone's traffic into the core's loopback
 * SOCKS inbound through iptables TPROXY + the root helper.
 */
class V2RayTproxyService : Service(), ServiceControl {
    override fun onCreate() {
        super.onCreate()
        V2RayServiceManager.serviceControl = SoftReference(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        V2RayServiceManager.startV2rayPoint()
        return START_STICKY
    }

    override fun onDestroy() {
        // Capture down first so traffic goes direct even if core shutdown hangs.
        runCatching { runBlocking { RootTproxy.stop(this@V2RayTproxyService) } }
        runCatching { V2RayServiceManager.stopV2rayPoint() }
        super.onDestroy()
    }

    override fun getService(): Service {
        return this
    }

    /** Called by the core through the setup callback once it is starting; capture only after that. */
    override fun startService() {
        try {
            runBlocking { RootTproxy.start(this@V2RayTproxyService) }
        } catch (e: Exception) {
            Log.e(AppConfig.ANG_PACKAGE, "TPROXY start failed", e)
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(
                    this,
                    "TPROXY failed: ${e.message}\n" +
                        "On HyperOS/MIUI also enable Autostart for this app and set " +
                        "battery usage to unrestricted, then retry.",
                    Toast.LENGTH_LONG
                ).show()
            }
            // Rollback already happened inside RootTproxy.start; stop the core too.
            runCatching { V2RayServiceManager.stopV2rayPoint() }
            stopSelf()
        }
    }

    override fun stopService() {
        runCatching { runBlocking { RootTproxy.stop(this@V2RayTproxyService) } }
        stopSelf()
    }

    override fun vpnProtect(socket: Int): Boolean {
        return true
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    @RequiresApi(Build.VERSION_CODES.N)
    override fun attachBaseContext(newBase: Context?) {
        val context = newBase?.let {
            MyContextWrapper.wrap(newBase, Utils.getLocale(newBase))
        }
        super.attachBaseContext(context)
    }
}
