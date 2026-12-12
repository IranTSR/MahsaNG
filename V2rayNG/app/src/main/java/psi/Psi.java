/*
 * STUB — reconstructed for compilation only.
 *
 * The real `psi` package is the gomobile-generated binding for Psiphon's
 * tunnel core (libpsiphon). It is closed/unpublished and is not included in
 * the MahsaNG source release, and no libpsiphon.so ships with this build.
 * Psiphon mode therefore CANNOT function in this build.
 *
 * Safe-default policy: entry points that would start traffic (start,
 * reconnectTunnel, startSendFeedback) throw instead of silently succeeding,
 * so callers tear down cleanly (PsiphonVpnService establishes the VPN TUN
 * before startTunneling and relies on an exception to call stopAll();
 * a no-op success would leave a TUN blackholing all traffic while the UI
 * reports "started"). Pure queries return empty/false defaults and
 * teardown/notification calls are no-ops.
 */
package psi;

public final class Psi {
    private Psi() {
    }

    private static Exception notIncluded() {
        return new Exception(
                "Psiphon core (psi/libpsiphon) is not included in this build; "
                        + "Psiphon mode is unavailable");
    }

    public static void start(String configJson, String embeddedServerEntries,
                             String clientPlatformAffixes, PsiphonProvider provider,
                             boolean isVpnMode, boolean useIPv6Synthesizer,
                             boolean useHasIPv6Route) throws Exception {
        throw notIncluded();
    }

    public static void stop() {
        // No core is running; nothing to stop.
    }

    public static void reconnectTunnel() {
        // Unchecked: the sole caller declares `throws Exception`, which inside
        // PsiphonTunnel resolves to its nested PsiphonTunnel.Exception type,
        // narrower than java.lang.Exception.
        throw new IllegalStateException(notIncluded().getMessage());
    }

    public static void networkChanged() {
        // No core is running; nothing to notify.
    }

    public static void startSendFeedback(String configJson, String diagnosticsJson,
                                         String uploadPath,
                                         PsiphonProviderFeedbackHandler feedbackHandler,
                                         PsiphonProviderNetwork network,
                                         PsiphonProviderNoticeHandler noticeHandler,
                                         boolean useIPv6Synthesizer,
                                         boolean useHasIPv6Route) throws Exception {
        // Throwing makes PsiphonTunnel report the failure via
        // sendFeedbackCompleted instead of waiting forever for a callback.
        throw notIncluded();
    }

    public static void stopSendFeedback() {
        // No upload is running; nothing to stop.
    }

    public static String exportExchangePayload() {
        return "";
    }

    public static boolean importExchangePayload(String payload) {
        return false;
    }

    public static void writeRuntimeProfiles(String outputDirectory,
                                            int cpuSampleDurationSeconds,
                                            int blockSampleDurationSeconds) {
        // No Go runtime; no profiles to write.
    }

    public static String upgradeDownloadFilePath(String dataRootDirectoryPath) {
        // Placeholder path under the data root; no upgrade is ever downloaded
        // by this stub, so the file will simply not exist.
        if (dataRootDirectoryPath == null || dataRootDirectoryPath.isEmpty()) {
            return "";
        }
        return dataRootDirectoryPath + "/psiphon-upgrade-download";
    }
}
