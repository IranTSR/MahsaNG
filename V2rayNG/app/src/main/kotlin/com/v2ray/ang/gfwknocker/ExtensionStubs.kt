package com.v2ray.ang.extension

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInfo
import android.os.Build

/**
 * Reconstructed extension helpers. Call sites import these from
 * com.v2ray.ang.extension (ServerActivity/AngConfigManager/WireguardFmt/
 * Utils import removeWhiteSpace; PluginManager imports
 * listenForPackageChanges), but they are missing from extension/_Ext.kt.
 * They live in this file only because _Ext.kt is outside the assigned
 * file set for this reconstruction; move them into _Ext.kt when convenient.
 */

/** Removes all spaces, matching Utils.removeWhiteSpace(String?) semantics. */
fun String.removeWhiteSpace(): String = replace(" ", "")

/**
 * Registers a receiver for package add/remove/replace broadcasts and
 * invokes [onPackageChanged] on each. Returns the receiver so the caller
 * can keep/unregister it (PluginManager stores it as its cache guard).
 */
fun Context.listenForPackageChanges(onPackageChanged: () -> Unit): BroadcastReceiver {
    val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            onPackageChanged()
        }
    }
    val filter = IntentFilter().apply {
        addAction(Intent.ACTION_PACKAGE_ADDED)
        addAction(Intent.ACTION_PACKAGE_REMOVED)
        addAction(Intent.ACTION_PACKAGE_REPLACED)
        addDataScheme("package")
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
    } else {
        registerReceiver(receiver, filter)
    }
    return receiver
}

/** Convenience used by ResolvedPlugin: PackageInfo for [packageName]. */
fun Context.getPackageInfo(packageName: String): PackageInfo =
    packageManager.getPackageInfo(packageName, 0)
