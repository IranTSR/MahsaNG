package com.v2ray.ang.gfwknocker;

import java.util.Locale;

/**
 * Reconstructed stub for the closed-source MahsaNG GFW_client_ip helper.
 * Only the two static helpers used by GFW_psiphonSettings_Activity are
 * provided; both are pure functions of an ISO 3166-1 alpha-2 country code
 * and return "" for anything else (e.g. "Auto"), which the caller already
 * handles by falling back to the raw code.
 */
public final class GFW_client_ip {

    private GFW_client_ip() {
    }

    /** Regional-indicator flag emoji for a 2-letter country code, else "". */
    public static String countryCodeToFlag(String countryCode) {
        String code = normalize(countryCode);
        if (code == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < code.length(); i++) {
            sb.appendCodePoint(0x1F1E6 + (code.charAt(i) - 'A'));
        }
        return sb.toString();
    }

    /** English country name for a 2-letter country code, else "". */
    public static String countryCodeToName(String countryCode) {
        String code = normalize(countryCode);
        if (code == null) {
            return "";
        }
        String name = new Locale("", code).getDisplayCountry(Locale.ENGLISH);
        if (name == null || name.isEmpty() || name.equalsIgnoreCase(code)) {
            return "";
        }
        return name;
    }

    private static String normalize(String countryCode) {
        if (countryCode == null) {
            return null;
        }
        String code = countryCode.trim().toUpperCase(Locale.US);
        if (code.length() != 2) {
            return null;
        }
        for (int i = 0; i < code.length(); i++) {
            char c = code.charAt(i);
            if (c < 'A' || c > 'Z') {
                return null;
            }
        }
        return code;
    }
}
