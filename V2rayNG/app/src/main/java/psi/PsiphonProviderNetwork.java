/*
 * STUB — reconstructed for compilation only. The real `psi` package is the
 * closed/unpublished gomobile binding for Psiphon's tunnel core; Psiphon
 * mode will not function in this build. See Psi.java.
 *
 * Signatures match exactly what ca.psiphon.PsiphonTunnel's anonymous
 * implementation in startSendFeedback provides.
 */
package psi;

public interface PsiphonProviderNetwork {
    /** @return 1 if connectivity is available, 0 otherwise (gomobile bool). */
    long hasNetworkConnectivity();

    String getNetworkID();

    String iPv6Synthesize(String IPv4Addr);

    /** @return 1 if an IPv6 route exists, 0 otherwise (gomobile bool). */
    long hasIPv6Route();
}
