package com.v2ray.ang.root

import android.content.Context
import android.content.pm.PackageManager
import com.tencent.mmkv.MMKV
import com.v2ray.ang.AppConfig
import com.v2ray.ang.util.MmkvManager
import com.v2ray.ang.util.Utils

/**
 * Settings accessor for the root run mode.
 *
 * MahsaNG's 1.8.x code base has no `SettingsManager`/`handler.MmkvManager` layer (that is a
 * v2rayNG 2.x addition), so every root helper reads the MMKV settings store here, using the same
 * idiom as `V2rayConfigUtil` and `V2RayVpnService`.
 */
object RootSettings {

    private val storage by lazy {
        MMKV.mmkvWithID(MmkvManager.ID_SETTING, MMKV.MULTI_PROCESS_MODE)
    }

    fun rootModeEnabled(): Boolean = decodeBool(AppConfig.PREF_ROOT_MODE_ENABLE)

    fun lanSharingEnabled(): Boolean = decodeBool(AppConfig.PREF_ROOT_LAN_SHARING)

    /** Mirrors `V2RayVpnService`: IPv6 is routed into the tunnel only when "prefer IPv6" is on. */
    fun ipv6Enabled(): Boolean = decodeBool(AppConfig.PREF_PREFER_IPV6)

    fun perAppProxyEnabled(): Boolean = decodeBool(AppConfig.PREF_PER_APP_PROXY)

    fun bypassApps(): Boolean = decodeBool(AppConfig.PREF_BYPASS_APPS)

    fun proxySharingEnabled(): Boolean = decodeBool(AppConfig.PREF_PROXY_SHARING)

    fun perAppPackages(): Set<String> =
        storage?.decodeStringSet(AppConfig.PREF_PER_APP_PROXY_SET)?.filterNotNull()?.toSet().orEmpty()

    /** SOCKS inbound port the in-process core listens on (same expression as `V2rayConfigUtil`). */
    fun socksPort(): Int = Utils.parseInt(
        storage?.decodeString(AppConfig.PREF_SOCKS_PORT),
        AppConfig.PORT_SOCKS.toInt()
    )

    /** MTU used by `V2RayVpnService.VPN_MTU`; duplicated because that constant is private. */
    fun tunMtu(): Int = 1500

    /** First plain IPv4 resolver from the remote-DNS setting, or [AppConfig.ROOT_LAN_DNS]. */
    fun lanDnsServer(): String {
        val dns = storage?.decodeString(AppConfig.PREF_REMOTE_DNS).orEmpty()
        return dns.split(';', ',', '\n', ' ')
            .map { it.trim() }
            .firstOrNull { it.isNotEmpty() && it.contains('.') && !it.contains(':') && Utils.isPureIpAddress(it) }
            ?: AppConfig.ROOT_LAN_DNS
    }

    /**
     * Uids of the selected packages, for iptables `owner --uid-owner` matches.
     * 1.8.x resolves packages through `VpnService.addAllowedApplication`; root rules need uids.
     */
    fun packageNamesToUids(context: Context, packages: Collection<String>): List<Int> {
        val pm = context.packageManager
        return packages.mapNotNull { pkg ->
            try {
                pm.getApplicationInfo(pkg, 0).uid
            } catch (e: PackageManager.NameNotFoundException) {
                null
            }
        }
    }

    private fun decodeBool(key: String): Boolean = storage?.decodeBool(key) == true
}
