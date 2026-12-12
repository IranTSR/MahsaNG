package com.v2ray.ang.gfwknocker;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Reconstructed stub for the closed-source MahsaNG wget_module.
 *
 * The original "auto routed" fetch presumably tried several routes
 * (direct, then via the local proxy) to retrieve remote text. That routing
 * logic is not in the published source; this reconstruction performs a
 * plain direct HTTP(S) GET with timeouts and a size cap, returning ""
 * on any failure — the sole caller (GFW_help_Activity) already handles
 * null/empty as "fail to fetch". Must be called off the UI thread
 * (the caller does).
 */
public final class wget_module {

    private static final int TIMEOUT_MS = 10_000;
    private static final int MAX_BYTES = 1_000_000;

    private wget_module() {
    }

    public static String auto_routed_fetch_remote_text(String url) {
        if (url == null || url.isEmpty()) {
            return "";
        }
        HttpURLConnection conn = null;
        try {
            URL u = new URL(url);
            String protocol = u.getProtocol();
            if (!"http".equals(protocol) && !"https".equals(protocol)) {
                return "";
            }
            conn = (HttpURLConnection) u.openConnection();
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestProperty("User-Agent", "MahsaNG");
            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
                return "";
            }
            try (InputStream in = conn.getInputStream();
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buf = new byte[8192];
                int total = 0;
                int n;
                while ((n = in.read(buf)) != -1) {
                    total += n;
                    if (total > MAX_BYTES) {
                        return "";
                    }
                    out.write(buf, 0, n);
                }
                return new String(out.toByteArray(), StandardCharsets.UTF_8);
            }
        } catch (Exception e) {
            return "";
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }
}
