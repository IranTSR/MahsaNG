/*
 * STUB — reconstructed for compilation only. The real `psi` package is the
 * closed/unpublished gomobile binding for Psiphon's tunnel core; Psiphon
 * mode will not function in this build. See Psi.java.
 *
 * Signatures match exactly what ca.psiphon.PsiphonTunnel's
 * PsiphonProviderShim implements. (The gomobile original also extends
 * go.Seq.Proxy; that is omitted as compilation does not require it.)
 */
package psi;

public interface PsiphonProvider {
    void notice(String noticeJSON);

    String bindToDevice(long fileDescriptor) throws Exception;

    /** @return 1 if connectivity is available, 0 otherwise (gomobile bool). */
    long hasNetworkConnectivity();

    String getDNSServersAsString();

    String iPv6Synthesize(String IPv4Addr);

    /** @return 1 if an IPv6 route exists, 0 otherwise (gomobile bool). */
    long hasIPv6Route();

    String getNetworkID();
}
