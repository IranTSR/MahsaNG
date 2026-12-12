package com.v2ray.ang.dto

enum class EConfigType(val value: Int, val protocolScheme: String) {
    VMESS(1, "vmess://"),
    CUSTOM(2, ""),
    SHADOWSOCKS(3, "ss://"),
    SOCKS(4, "socks://"),
    VLESS(5, "vless://"),
    TROJAN(6, "trojan://"),
    WIREGUARD(7, "wireguard://"),
    // Reconstructed: values continue the existing sequence so persisted
    // configType ints (1-7) keep their meaning.
    HTTP(8, "http://"),
    HYSTERIA2(9, "hy2://"),
    MVLESS(10, "mvless://");

    companion object {
        fun fromInt(value: Int) = values().firstOrNull { it.value == value }
    }
}
