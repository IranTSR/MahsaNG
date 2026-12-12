package com.v2ray.ang.gfwknocker

import android.content.Context
import android.content.SharedPreferences
import androidx.preference.PreferenceManager
import com.v2ray.ang.AngApplication

/**
 * Reconstructed stubs for closed-source MahsaNG classes that are referenced
 * by the published source but not included in it. Behaviour is intentionally
 * minimal/safe; see per-class notes.
 */

/**
 * Key/value preference storage. Backed by the default SharedPreferences when
 * a context is available (explicitly, or via AngApplication.application for
 * the no-arg constructor); otherwise falls back to a process-wide in-memory
 * map so reads/writes still round-trip within the process.
 */
class my_preference_storage(context: Context? = null) {

    private val prefs: SharedPreferences? = (context ?: appContextOrNull())?.let {
        PreferenceManager.getDefaultSharedPreferences(it)
    }

    fun get_value(key: String, default: String): String {
        return prefs?.getString(key, default) ?: memory[key] ?: default
    }

    fun put_value(key: String, value: String) {
        if (prefs != null) {
            prefs.edit().putString(key, value).apply()
        } else {
            memory[key] = value
        }
    }

    companion object {
        private val memory = mutableMapOf<String, String>()

        private fun appContextOrNull(): Context? = try {
            AngApplication.application
        } catch (e: UninitializedPropertyAccessException) {
            null
        }
    }
}

/**
 * Stub of the closed-source remote-config reader. The original fetched a
 * per-ISP JSON config (offline DNS / DoH endpoint) from [url]/[filename];
 * that logic is not in the published source, so this returns safe empty
 * defaults. Callers already handle empty values (e.g. BackServ falls back
 * to "cloudflare" for an empty DoH URL).
 */
class config_pkg_reader(
    @Suppress("unused") private val url: String,
    @Suppress("unused") private val filename: String,
    @Suppress("unused") private val ctx: Context
) {
    fun fetch_json_config(@Suppress("unused") useCache: Boolean) {
        // Stub: no remote config is fetched.
    }

    fun get_offline_DNS(@Suppress("unused") isp: String): MutableMap<String, Any> = mutableMapOf()

    fun get_doh_url(@Suppress("unused") isp: String): String = ""

    fun get_doh_ip(@Suppress("unused") isp: String): String = ""

    fun get_doh_CF_flag(@Suppress("unused") isp: String): Boolean = false
}

/** Stub: imported by PsiphonVpnService but otherwise unused in published source. */
object GFW_sutil

/** Stub: imported by PsiphonVpnService but otherwise unused in published source. */
object GFW_txt_crypt
